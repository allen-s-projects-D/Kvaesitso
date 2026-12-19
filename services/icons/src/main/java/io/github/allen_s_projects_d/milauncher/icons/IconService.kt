package io.github.allen_s_projects_d.milauncher.icons

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.graphics.Color
import android.util.Log
import android.util.LruCache
import io.github.allen_s_projects_d.milauncher.data.customattrs.AdaptifiedLegacyIcon
import io.github.allen_s_projects_d.milauncher.data.customattrs.CustomAttributesRepository
import io.github.allen_s_projects_d.milauncher.data.customattrs.CustomIcon
import io.github.allen_s_projects_d.milauncher.data.customattrs.CustomIconPackIcon
import io.github.allen_s_projects_d.milauncher.data.customattrs.CustomTextIcon
import io.github.allen_s_projects_d.milauncher.data.customattrs.CustomThemedIcon
import io.github.allen_s_projects_d.milauncher.data.customattrs.DefaultPlaceholderIcon
import io.github.allen_s_projects_d.milauncher.data.customattrs.ForceThemedIcon
import io.github.allen_s_projects_d.milauncher.data.customattrs.LegacyCustomIconPackIcon
import io.github.allen_s_projects_d.milauncher.data.customattrs.UnmodifiedSystemDefaultIcon
import io.github.allen_s_projects_d.milauncher.events.PackageInvalidationEvent
import io.github.allen_s_projects_d.milauncher.events.PackagesInvalidationEvent
import io.github.allen_s_projects_d.milauncher.events.SystemEventBus
import io.github.allen_s_projects_d.milauncher.icons.providers.CalendarIconProvider
import io.github.allen_s_projects_d.milauncher.icons.providers.CompatIconProvider
import io.github.allen_s_projects_d.milauncher.icons.providers.CustomIconPackIconProvider
import io.github.allen_s_projects_d.milauncher.icons.providers.CustomTextIconProvider
import io.github.allen_s_projects_d.milauncher.icons.providers.CustomThemedIconProvider
import io.github.allen_s_projects_d.milauncher.icons.providers.DynamicClockIconProvider
import io.github.allen_s_projects_d.milauncher.icons.providers.IconPackIconProvider
import io.github.allen_s_projects_d.milauncher.icons.providers.IconProvider
import io.github.allen_s_projects_d.milauncher.icons.providers.LegacyCustomIconPackIconProvider
import io.github.allen_s_projects_d.milauncher.icons.providers.PlaceholderIconProvider
import io.github.allen_s_projects_d.milauncher.icons.providers.SystemIconProvider
import io.github.allen_s_projects_d.milauncher.icons.providers.ThemedPlaceholderIconProvider
import io.github.allen_s_projects_d.milauncher.icons.providers.getFirstIcon
import io.github.allen_s_projects_d.milauncher.icons.transformations.ForceThemedIconTransformation
import io.github.allen_s_projects_d.milauncher.icons.transformations.LauncherIconTransformation
import io.github.allen_s_projects_d.milauncher.icons.transformations.LegacyToAdaptiveTransformation
import io.github.allen_s_projects_d.milauncher.icons.transformations.transform
import io.github.allen_s_projects_d.milauncher.ktx.isAtLeastApiLevel
import io.github.allen_s_projects_d.milauncher.preferences.ui.IconSettings
import io.github.allen_s_projects_d.milauncher.search.Application
import io.github.allen_s_projects_d.milauncher.search.SavableSearchable
import io.github.allen_s_projects_d.milauncher.search.Tag
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.filter
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.flow.shareIn
import kotlinx.coroutines.launch
import kotlin.time.Duration.Companion.milliseconds
import kotlin.time.Duration.Companion.seconds

class IconService internal constructor(
    val context: Context,
    private val iconPackManager: IconPackManager,
    private val settings: IconSettings,
    private val systemEventBus: SystemEventBus,
    private val customAttributesRepository: CustomAttributesRepository,
) {

    private val appReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context?, intent: Intent?) {
            requestIconPackListUpdate()
        }
    }

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)

    private val cache = LruCache<String, LauncherIcon>(200)

    private val iconProviders: MutableStateFlow<List<IconProvider>> = MutableStateFlow(listOf())

    /**
     * Signal that installed icon packs have been updated. Force a reload of all icons.
     */
    private val iconPacksUpdated = MutableSharedFlow<Unit>(1)

    private val transformations: MutableStateFlow<List<LauncherIconTransformation>> =
        MutableStateFlow(
            listOf()
        )

    init {
        requestIconPackListUpdate()
        context.registerReceiver(appReceiver, IntentFilter().apply {
            addAction(Intent.ACTION_PACKAGE_REPLACED)
            addAction(Intent.ACTION_PACKAGE_ADDED)
            addAction(Intent.ACTION_PACKAGE_REMOVED)
            addAction(Intent.ACTION_MY_PACKAGE_REPLACED)
            addAction(Intent.ACTION_PACKAGE_CHANGED)
            addDataScheme("package")
        })

        iconPacksUpdated.tryEmit(Unit)

        scope.launch {
            settings.distinctUntilChanged().collectLatest { settings ->
                iconPacksUpdated.collectLatest {
                    val fallbackProvider = if (settings.themedIcons) {
                        ThemedPlaceholderIconProvider(context)
                    } else {
                        PlaceholderIconProvider(context)
                    }
                    val providers = mutableListOf<IconProvider>()

                    if (!settings.iconPack.isNullOrBlank()) {
                        val pack = iconPackManager.getIconPack(settings.iconPack!!)
                        if (pack != null) {
                            providers.add(
                                IconPackIconProvider(
                                    context,
                                    pack,
                                    iconPackManager,
                                    settings.themedIcons,
                                )
                            )
                        } else {
                            Log.w("miLauncher", "Icon pack ${settings.iconPack} not found")
                        }
                    }
                    providers.add(DynamicClockIconProvider(context, settings.themedIcons))
                    providers.add(CalendarIconProvider(context, settings.themedIcons))
                    if (!isAtLeastApiLevel(33)) {
                        providers.add(CompatIconProvider(context, settings.themedIcons))
                    }
                    providers.add(SystemIconProvider(context, settings.themedIcons))
                    providers.add(fallbackProvider)
                    cache.evictAll()

                    val transformations = mutableListOf<LauncherIconTransformation>()

                    if (settings.adaptify) transformations.add(LegacyToAdaptiveTransformation())
                    if (settings.themedIcons && settings.forceThemed) transformations.add(
                        ForceThemedIconTransformation()
                    )

                    iconProviders.value = providers
                    this@IconService.transformations.value = transformations
                }
            }
        }

        scope.launch {
            systemEventBus.events
                .filter { it is PackageInvalidationEvent || it is PackagesInvalidationEvent }
                .collect {
                    val packages = when (it) {
                        is PackageInvalidationEvent -> listOf(it.packageName)
                        is PackagesInvalidationEvent -> it.packageNames
                        else -> emptyList()
                    }

                    val keys = cache.snapshot().keys

                    for (k in keys) {
                        if (packages.any { pkg -> k.contains(pkg) }) {
                            cache.remove(k)
                        }
                    }
                }
        }
    }

    fun getCustomIcon(searchable: SavableSearchable): Flow<CustomIcon?> {
        return customAttributesRepository.getCustomIcon(searchable)
    }


    /**
     * Get the icon for the given [searchable] with the given [size].
     * @param size The size of the icon in pixels
     * @return A [Flow] of the icon. The flow will emit `null` if the icon cannot be loaded.
     */
    fun getIcon(searchable: SavableSearchable, size: Int): Flow<LauncherIcon?> {
        if (searchable is Application && searchable.isPrivate) {
            return transformations.map {
                searchable.getPlaceholderIcon(context).transform(it)
            }
        }

        val customIcon = getCustomIcon(searchable)

        return combine(customIcon, iconProviders, transformations) { ci, pr, tr ->
            resolveIcon(searchable, pr, tr, size, ci)
        }
    }

    fun resolveCustomIcon(
        searchable: SavableSearchable,
        size: Int,
        customIcon: CustomIcon?
    ): Flow<LauncherIcon?> {
        return combine(iconProviders, transformations) { providers, transformations ->
            resolveIcon(searchable, providers, transformations, size, customIcon)
        }
    }

    private suspend fun resolveIcon(
        searchable: SavableSearchable,
        providers: List<IconProvider>,
        transformations: List<LauncherIconTransformation>,
        size: Int,
        customIcon: CustomIcon?,
        forceCacheUpdate: Boolean = false,
    ): LauncherIcon? {
        val cacheKey = searchable.iconKey + customIcon.hashCode() + providers.hashCode() + transformations.hashCode()

        var icon: LauncherIcon? = if (forceCacheUpdate) null else cache.get(cacheKey)
        if (icon != null) {
            return icon
        }

        val provs = if (customIcon != null) getProviders(customIcon) + providers else providers
        val transforms = getTransformations(customIcon) ?: transformations

        icon = provs.getFirstIcon(searchable, size)

        if (icon != null) {
            icon = icon.transform(transforms)

            cache.put(
                cacheKey,
                icon
            )
        }
        return icon
    }

    private fun getProviders(customIcon: CustomIcon?): List<IconProvider> {
        if (customIcon is UnmodifiedSystemDefaultIcon) {
            return listOf(
                SystemIconProvider(context, false)
            )
        }
        if (customIcon is CustomIconPackIcon) {
            return listOf(
                CustomIconPackIconProvider(
                    customIcon,
                    iconPackManager
                )
            )
        }
        if (customIcon is LegacyCustomIconPackIcon) {
            return listOf(
                LegacyCustomIconPackIconProvider(
                    customIcon,
                    iconPackManager
                )
            )
        }
        if (customIcon is CustomThemedIcon) {
            return listOf(
                CustomThemedIconProvider(
                    customIcon,
                    iconPackManager
                )
            )
        }
        if (customIcon is DefaultPlaceholderIcon) {
            return iconProviders.value.lastOrNull()?.let { listOf(it) } ?: emptyList()
        }
        if (customIcon is CustomTextIcon) {
            return listOf(CustomTextIconProvider(customIcon))
        }
        return emptyList()
    }

    private fun getTransformations(customIcon: CustomIcon?): List<LauncherIconTransformation>? {
        customIcon ?: return null
        if (customIcon is AdaptifiedLegacyIcon) {
            return listOf(
                LegacyToAdaptiveTransformation(
                    foregroundScale = customIcon.fgScale,
                    backgroundColor = customIcon.bgColor
                )
            )
        }
        if (customIcon is ForceThemedIcon) {
            return listOf(
                ForceThemedIconTransformation()
            )
        }
        if (customIcon is UnmodifiedSystemDefaultIcon) {
            return emptyList()
        }
        return null
    }


    fun requestIconPackListUpdate() {
        scope.launch {
            iconPackManager.updateIconPacks().also {
                if (it) iconPacksUpdated.tryEmit(Unit)
            }
        }
    }

    fun reinstallAllIconPacks() {
        scope.launch {
            iconPackManager.updateIconPacks(forceReinstall = true)
            iconPacksUpdated.tryEmit(Unit)
        }
    }

    fun getInstalledIconPacks(): Flow<List<IconPack>> {
        return iconPackManager.getInstalledIconPacks()
    }

    suspend fun getCustomIconSuggestions(
        searchable: SavableSearchable,
        size: Int
    ): List<CustomIconWithPreview> {
        val suggestions = mutableListOf<CustomIconWithPreview>()

        val rawIcon = iconProviders.first().getFirstIcon(searchable, size) ?: return emptyList()

        val defaultTransformations = transformations.first()

        val transformationOptions = mutableListOf<CustomIcon>()

        if (searchable is Application) {
            transformationOptions.add(UnmodifiedSystemDefaultIcon)
        }

        if (rawIcon is StaticLauncherIcon && rawIcon.backgroundLayer is TransparentLayer) {
            // Legacy icons that simply fill the entire canvas
            transformationOptions.add(
                AdaptifiedLegacyIcon(
                    fgScale = 1f,
                    bgColor = 1
                )
            )
            // 48x48 with 5px padding used to be the default icon size for icons generated by
            // the Android Studio asset generator. Upscale these icons to remove that padding.

            transformationOptions.add(
                AdaptifiedLegacyIcon(
                    fgScale = 48f / 38f,
                    bgColor = 1
                )
            )

            // Android 7.1 round icons (48x48 circle with 1px padding)
            transformationOptions.add(
                AdaptifiedLegacyIcon(
                    fgScale = 48f / 44f,
                    bgColor = 1
                )
            )
            transformationOptions.add(
                AdaptifiedLegacyIcon(
                    fgScale = 0.7f,
                    bgColor = 0
                )
            )
            transformationOptions.add(
                AdaptifiedLegacyIcon(
                    fgScale = 0.7f,
                    bgColor = Color.WHITE,
                )
            )
        }

        val providerOptions = mutableListOf<CustomIcon>()

        if (searchable is Application) {
            val iconPackIcons = iconPackManager.getAllIconPackIcons(
                searchable.componentName
            )

            providerOptions.addAll(
                iconPackIcons.map {
                    val ent = it.toDatabaseEntity()
                    CustomIconPackIcon(
                        iconPackPackage = it.iconPack,
                        type = ent.type,
                        drawable = ent.drawable,
                        extras = ent.extras,
                        allowThemed = it.themed,
                    )
                }
            )
            transformationOptions.add(
                ForceThemedIcon
            )
        }

        if (searchable !is Tag) {
            providerOptions.add(DefaultPlaceholderIcon)
        }

        suggestions.addAll(
            transformationOptions.map {
                val transformations = getTransformations(it) ?: defaultTransformations
                val providers = getProviders(it)

                val icon = providers.getFirstIcon(searchable, size) ?: rawIcon

                CustomIconWithPreview(
                    preview = icon.transform(transformations),
                    customIcon = it,
                )

            }
        )

        suggestions.addAll(
            providerOptions.mapNotNull {
                val providers = getProviders(it)

                val icon = providers.getFirstIcon(searchable, size) ?: return@mapNotNull null

                CustomIconWithPreview(
                    preview = icon.transform(defaultTransformations),
                    customIcon = it,
                )

            }
        )

        return suggestions

    }

    suspend fun getUncustomizedDefaultIcon(
        searchable: SavableSearchable,
        size: Int
    ): CustomIconWithPreview? {
        val icon = iconProviders.first().getFirstIcon(searchable, size)
            ?.transform(transformations.first()) ?: return null
        return CustomIconWithPreview(
            customIcon = null,
            preview = icon
        )
    }

    suspend fun searchCustomIcons(query: String, iconPack: IconPack?): List<CustomIconWithPreview> {
        val transformations = this.transformations.first()
        val iconPackIcons = iconPackManager.searchIconPackIcon(query, iconPack).flatMap {
            val themedIcon = if (it.themed) {
                iconPackManager.getIcon(it.iconPack, it, true)
                    ?.transform(transformations)
            } else null
            val unthemedIcon = iconPackManager.getIcon(it.iconPack, it, false)
                ?.transform(transformations)

            buildList {
                val ent = it.toDatabaseEntity()
                if (unthemedIcon != null) {
                    add(
                        CustomIconWithPreview(
                            customIcon = CustomIconPackIcon(
                                iconPackPackage = it.iconPack,
                                type = ent.type,
                                drawable = ent.drawable,
                                extras = ent.extras,
                                allowThemed = false,
                            ),
                            preview = unthemedIcon
                        )
                    )
                }
                if (themedIcon != null) {
                    add(
                        CustomIconWithPreview(
                            customIcon = CustomIconPackIcon(
                                iconPackPackage = it.iconPack,
                                type = ent.type,
                                drawable = ent.drawable,
                                extras = ent.extras,
                                allowThemed = true,
                            ),
                            preview = themedIcon
                        )
                    )
                }
            }
        }

        return iconPackIcons
    }

    fun setCustomIcon(searchable: SavableSearchable, icon: CustomIcon?) {
        customAttributesRepository.setCustomIcon(searchable, icon)
    }

}

data class CustomIconWithPreview(
    val preview: LauncherIcon,
    val customIcon: CustomIcon?,
)