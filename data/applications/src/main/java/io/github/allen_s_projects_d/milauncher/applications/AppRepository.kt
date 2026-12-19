package io.github.allen_s_projects_d.milauncher.applications

import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.pm.LauncherActivityInfo
import android.content.pm.LauncherApps
import android.os.Process
import android.os.UserHandle
import io.github.allen_s_projects_d.milauncher.events.PackageInvalidationEvent
import io.github.allen_s_projects_d.milauncher.events.PackagesInvalidationEvent
import io.github.allen_s_projects_d.milauncher.events.SystemEventBus
import io.github.allen_s_projects_d.milauncher.profiles.Profile
import io.github.allen_s_projects_d.milauncher.profiles.ProfileManager
import io.github.allen_s_projects_d.milauncher.search.Application
import io.github.allen_s_projects_d.milauncher.search.ResultScore
import io.github.allen_s_projects_d.milauncher.search.SearchableRepository
import io.github.allen_s_projects_d.milauncher.search.StringNormalizer
import kotlinx.collections.immutable.ImmutableList
import kotlinx.collections.immutable.toImmutableList
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.runningFold
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext

interface AppRepository : SearchableRepository<Application> {
    fun findOne(
        packageName: String,
        user: UserHandle,
    ): Flow<Application?>

    fun findMany(): Flow<ImmutableList<Application>>
}

internal class AppRepositoryImpl(
    private val context: Context,
    private val profileManager: ProfileManager,
    private val systemEventBus: SystemEventBus,
    private val stringNormalizer: StringNormalizer,
) : AppRepository {
    private val scope = CoroutineScope(Dispatchers.Default + SupervisorJob())

    private val launcherApps =
        context.getSystemService(Context.LAUNCHER_APPS_SERVICE) as LauncherApps

    private val installedApps = MutableStateFlow<List<LauncherApp>>(emptyList())

    private val profiles = profileManager.unlockedProfiles

    private val mutex = Mutex()

    init {
        scope.launch {
            systemEventBus.events
                .collect { event ->
                    when (event) {
                        is PackagesInvalidationEvent -> {
                            mutex.withLock {
                                val apps = installedApps.value.toMutableList()
                                for (packageName in event.packageNames) {
                                    apps.removeAll { packageName == it.componentName.packageName && it.user == event.user }
                                    apps.addAll(getApplications(packageName, event.user))
                                }
                                installedApps.value = apps
                            }
                        }

                        is PackageInvalidationEvent -> {
                            mutex.withLock {
                                val apps = installedApps.value.toMutableList()
                                apps.removeAll { event.packageName == it.componentName.packageName && it.user == event.user }
                                apps.addAll(getApplications(event.packageName, event.user))
                                installedApps.value = apps
                            }
                        }

                        else -> {}
                    }
                }
        }

        scope.launch {
            profiles.runningFold<List<Profile>, Pair<List<Profile>?, List<Profile>?>>(null to null) { acc, value ->
                acc.second to value
            }.collectLatest { (prev, curr) ->
                if (curr == null) return@collectLatest
                if (prev == null) {
                    curr.forEach { addProfile(it) }
                } else {
                    val added = curr - prev
                    val removed = prev - curr
                    added.forEach { addProfile(it) }
                    removed.forEach { removeProfile(it) }
                }
            }
        }
    }

    private suspend fun addProfile(profile: Profile) {
        mutex.withLock {
            val apps = installedApps.value.toMutableList()
            apps.addAll(getApplications(null, profile.userHandle))
            installedApps.value = apps
        }
    }

    private fun removeProfile(profile: Profile) {
        scope.launch {
            mutex.withLock {
                val apps = installedApps.value.toMutableList()
                apps.removeAll { it.user == profile.userHandle }
                installedApps.value = apps
            }
        }
    }

    private fun getApplications(packageName: String?, userHandle: UserHandle): List<LauncherApp> {
        if (packageName == context.packageName) return emptyList()

        return try {
            launcherApps.getActivityList(packageName, userHandle)
                .mapNotNull { getApplication(it) }
        } catch (e: SecurityException) {
            emptyList()
        }
    }


    private fun getApplication(
        launcherActivityInfo: LauncherActivityInfo
    ): LauncherApp? {
        if (launcherActivityInfo.applicationInfo.packageName == context.packageName && !context.packageName.endsWith(
                ".debug"
            )
        ) return null
        return LauncherApp(context, launcherActivityInfo)
    }

    override fun findOne(
        packageName: String,
        user: UserHandle,
    ): Flow<Application?> {
        return installedApps.map {
            it.firstOrNull {
                it.componentName.packageName == packageName && it.user == user
            }
        }
    }

    override fun findMany(): Flow<ImmutableList<Application>> {
        return installedApps.map { it.toImmutableList() }
    }

    override fun search(query: String, allowNetwork: Boolean): Flow<ImmutableList<LauncherApp>> {
        val normalizedQuery = stringNormalizer.normalize(query)

        return installedApps.map { apps ->
            withContext(Dispatchers.Default) {
                val normalizerId = stringNormalizer.id
                val appResults = mutableListOf<LauncherApp>()
                if (query.isEmpty()) {
                    appResults.addAll(apps)
                } else {
                    appResults.addAll(apps.mapNotNull { app ->
                        val cachedLabel = app.cachedNormalizerResult
                        val normalizedLabel = if (cachedLabel?.first == normalizerId) {
                            cachedLabel.second
                        } else {
                            stringNormalizer.normalize(app.label).also {
                                app.cachedNormalizerResult = normalizerId to it
                            }
                        }
                        val cachedComponents = app.cachedComponentNormalizerResult
                        val normalizedComponents = if (cachedComponents?.first == normalizerId) {
                            cachedComponents.second
                        } else {
                            listOf(
                                stringNormalizer.normalize(app.componentName.packageName),
                                stringNormalizer.normalize(app.componentName.flattenToString()),
                            ).also {
                                app.cachedComponentNormalizerResult = normalizerId to it
                            }
                        }
                        val score = ResultScore.from(
                            query = normalizedQuery,
                            primaryFields = listOf(normalizedLabel),
                            secondaryFields = normalizedComponents,
                        )
                        if (score.score < 0.8f) return@mapNotNull null
                        app.copy(
                            score = score
                        )
                    })

                    val componentName = ComponentName.unflattenFromString(query)
                    getActivityByComponentName(componentName)?.let { appResults.add(it) }
                }
                appResults.sort()
                appResults.toImmutableList()
            }
        }
    }

    private fun getActivityByComponentName(componentName: ComponentName?): LauncherApp? {
        componentName ?: return null
        val intent = Intent().setComponent(componentName)
        val lai = launcherApps.resolveActivity(intent, Process.myUserHandle())
        return lai?.let {
            LauncherApp(context, lai)
        }
    }
}