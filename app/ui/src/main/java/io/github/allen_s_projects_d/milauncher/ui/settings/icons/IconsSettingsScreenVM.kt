package io.github.allen_s_projects_d.milauncher.ui.settings.icons

import android.content.ComponentName
import android.content.Context
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import io.github.allen_s_projects_d.milauncher.icons.IconPack
import io.github.allen_s_projects_d.milauncher.icons.IconPackManager
import io.github.allen_s_projects_d.milauncher.icons.IconService
import io.github.allen_s_projects_d.milauncher.icons.LauncherIcon
import io.github.allen_s_projects_d.milauncher.permissions.PermissionGroup
import io.github.allen_s_projects_d.milauncher.permissions.PermissionsManager
import io.github.allen_s_projects_d.milauncher.preferences.IconShape
import io.github.allen_s_projects_d.milauncher.preferences.GridLabelWeight
import io.github.allen_s_projects_d.milauncher.preferences.ui.BadgeSettings
import io.github.allen_s_projects_d.milauncher.preferences.ui.IconSettings
import io.github.allen_s_projects_d.milauncher.preferences.ui.UiSettings
import io.github.allen_s_projects_d.milauncher.search.Application
import io.github.allen_s_projects_d.milauncher.services.favorites.FavoritesService
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.shareIn
import org.koin.core.component.KoinComponent
import org.koin.core.component.get

class IconsSettingsScreenVM(
    private val uiSettings: UiSettings,
    private val iconSettings: IconSettings,
    private val badgeSettings: BadgeSettings,
    private val iconService: IconService,
    private val favoritesService: FavoritesService,
    private val permissionsManager: PermissionsManager,
    private val iconPackManager: IconPackManager,
) : ViewModel() {

    val grid = uiSettings.gridSettings

    fun setColumnCount(columnCount: Int) {
        uiSettings.setGridColumnCount(columnCount)
    }

    fun setIconSize(iconSize: Int) {
        uiSettings.setGridIconSize(iconSize)
    }

    fun setShowLabels(showLabels: Boolean) {
        uiSettings.setGridShowLabels(showLabels)
    }

    fun setShowList(showList: Boolean) {
        uiSettings.setGridShowList(showList)
    }

    fun setShowListIcons(showIcons: Boolean) {
        uiSettings.setGridShowListIcons(showIcons)
    }

    fun setHorizontalSpacing(spacing: Int) {
        uiSettings.setGridHorizontalSpacing(spacing)
    }

    fun setVerticalSpacing(spacing: Int) {
        uiSettings.setGridVerticalSpacing(spacing)
    }

    fun setLabelTextSize(size: Int) {
        uiSettings.setGridLabelTextSize(size)
    }

    fun setLabelMaxLines(lines: Int) {
        uiSettings.setGridLabelMaxLines(lines)
    }

    fun setLabelWeight(weight: GridLabelWeight) {
        uiSettings.setGridLabelWeight(weight)
    }

    fun resetGridSettings() {
        uiSettings.resetGridSettings()
    }

    val iconShape = uiSettings.iconShape
    fun setIconShape(iconShape: IconShape) {
        uiSettings.setIconShape(iconShape)
    }

    val icons = iconSettings
    fun setAdaptifyLegacyIcons(adaptify: Boolean) {
        iconSettings.setAdaptifyLegacyIcons(adaptify)
    }

    fun setThemedIcons(themedIcons: Boolean) {
        iconSettings.setThemedIcons(themedIcons)
    }

    fun setForceThemedIcons(forceThemedIcons: Boolean) {
        iconSettings.setForceThemedIcons(forceThemedIcons)
    }

    val installedIconPacks: Flow<List<IconPack>> = iconService.getInstalledIconPacks().map {
        listOf(
            IconPack(
                name = "System",
                packageName = "",
                version = "",
                themed = true,
            )
        ) + it
    }

    fun setIconPack(iconPack: String?) {
        iconSettings.setIconPack(iconPack?.takeIf { it.isNotBlank() })
    }

    val hasNotificationsPermission = permissionsManager.hasPermission(PermissionGroup.Notifications)

    val notificationBadges = badgeSettings.notifications
    fun setNotifications(notifications: Boolean) {
        badgeSettings.setNotifications(notifications)
    }

    fun requestNotificationsPermission(context: AppCompatActivity) {
        permissionsManager.requestPermission(context, PermissionGroup.Notifications)
    }

    val cloudFileBadges = badgeSettings.cloudFiles
    fun setCloudFiles(cloudFiles: Boolean) {
        badgeSettings.setCloudFiles(cloudFiles)
    }

    val shortcutBadges = badgeSettings.shortcuts
    fun setShortcuts(shortcuts: Boolean) {
        badgeSettings.setShortcuts(shortcuts)
    }

    val suspendedAppBadges = badgeSettings.suspendedApps
    fun setSuspendedApps(suspendedApps: Boolean) {
        badgeSettings.setSuspendedApps(suspendedApps)
    }

    val pluginBadges = badgeSettings.plugins
    fun setPluginBadges(plugins: Boolean) {
        badgeSettings.setPlugins(plugins)
    }

    private val previewItems = grid.flatMapLatest { grid ->
        favoritesService.getFavorites(
            includeTypes = listOf("app"),
            limit = grid.columnCount,
        )
    }.shareIn(viewModelScope, started = SharingStarted.WhileSubscribed(), 1)

    fun getPreviewIcons(size: Int): Flow<List<LauncherIcon>> {
        return previewItems.flatMapLatest { apps ->
            combine(apps.map {
                iconService.getIcon(it, size).filterNotNull()
            }) {
                it.toList()
            }
        }
    }

    fun getIconPackPreviewIcons(
        context: Context,
        iconPack: IconPack,
        count: Int,
        size: Int,
        themed: Boolean
    ): Flow<List<LauncherIcon>> {
        return previewItems.map { items ->
            val apps = items.filterIsInstance<Application>()
            val icons = mutableListOf<LauncherIcon>()

            val usedApps = mutableSetOf<ComponentName>()

            for (app in apps) {
                val icon = if (iconPack.packageName == "") {
                    app.loadIcon(context, size, themed)
                } else {
                    iconPackManager.getIcon(
                        packageName = app.componentName.packageName,
                        activityName = app.componentName.className,
                        iconPack = iconPack.packageName,
                        allowThemed = themed,
                    )
                }
                if (icon != null) {
                    icons += icon
                    usedApps += app.componentName
                }
            }

            for (fallback in fallbackIconPackIcons) {
                if (icons.size >= count) break

                if (fallback in usedApps) continue

                val icon = iconPackManager.getIcon(
                    packageName = fallback.packageName,
                    activityName = fallback.className,
                    iconPack = iconPack.packageName,
                    allowThemed = themed,
                )
                if (icon != null) {
                    icons += icon
                    usedApps += fallback
                }
            }

            return@map icons
        }
    }

    companion object : KoinComponent {
        val Factory = viewModelFactory {
            initializer {
                IconsSettingsScreenVM(
                    uiSettings = get(),
                    iconService = get(),
                    permissionsManager = get(),
                    favoritesService = get(),
                    badgeSettings = get(),
                    iconSettings = get(),
                    iconPackManager = get(),
                )
            }
        }

        // Some very common activities that are likely included in most icon packs
        private val fallbackIconPackIcons = mutableListOf(
            ComponentName("com.android.vending", "com.android.vending.AssetBrowserActivity"),
            ComponentName("com.google.android.camera", "com.android.camera.Camera"),
            ComponentName("com.android.settings", "com.android.settings.Settings"),
            ComponentName("com.google.android.deskclock", "com.android.deskclock.DeskClock"),
            ComponentName("com.android.chrome", "com.android.chrome.Main"),
            ComponentName("com.google.android.calendar", "com.android.calendar.AllInOneActivity"),
            ComponentName("com.android.dialer", "com.android.dialer.main.impl.MainActivity"),
            ComponentName(
                "com.google.android.googlequicksearchbox",
                "com.google.android.googlequicksearchbox.SearchActivity"
            ),
        )
    }
}