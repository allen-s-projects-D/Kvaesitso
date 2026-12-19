package io.github.allen_s_projects_d.milauncher.ui.settings.appshortcuts

import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import io.github.allen_s_projects_d.milauncher.applications.AppRepository
import io.github.allen_s_projects_d.milauncher.badges.Badge
import io.github.allen_s_projects_d.milauncher.badges.BadgeService
import io.github.allen_s_projects_d.milauncher.icons.IconService
import io.github.allen_s_projects_d.milauncher.icons.LauncherIcon
import io.github.allen_s_projects_d.milauncher.permissions.PermissionGroup
import io.github.allen_s_projects_d.milauncher.permissions.PermissionsManager
import io.github.allen_s_projects_d.milauncher.preferences.search.ShortcutSearchSettings
import io.github.allen_s_projects_d.milauncher.search.SavableSearchable
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import org.koin.core.component.KoinComponent
import org.koin.core.component.inject

class AppShortcutSettingsScreenVM : ViewModel(), KoinComponent {
    private val appRepository by inject<AppRepository>()
    private val settings by inject<ShortcutSearchSettings>()
    private val permissionsManager by inject<PermissionsManager>()
    private val iconService by inject<IconService>()
    private val badgeService by inject<BadgeService>()

    val blocklist =
        settings.blocklist.stateIn(viewModelScope, SharingStarted.WhileSubscribed(), emptySet())

    val apps = appRepository.findMany().map { it.sorted() }.flowOn(Dispatchers.Default)

    val isShortcutSearchEnabled = settings.enabled

    val hasAppShortcutPermission = permissionsManager.hasPermission(PermissionGroup.AppShortcuts)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(), null)

    fun setShortcutSearchEnabled(enabled: Boolean) {
        settings.setEnabled(enabled)
    }

    fun setAppBlocklisted(appId: String, blocked: Boolean) {
        val blocklist = blocklist.value.toMutableSet()
        if (blocked) {
            blocklist.add(appId)
        } else {
            blocklist.remove(appId)
        }
        settings.setBlocklist(blocklist)
    }

    fun requestAppShortcutsPermission(activity: AppCompatActivity) {
        permissionsManager.requestPermission(activity, PermissionGroup.AppShortcuts)
    }

    fun getIcon(app: SavableSearchable, size: Int): Flow<LauncherIcon?> {
        return iconService.getIcon(app, size)
    }

    fun getBadge(app: SavableSearchable): Flow<Badge?> {
        return badgeService.getBadge(app)
    }
}