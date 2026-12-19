package io.github.allen_s_projects_d.milauncher.ui.settings.privacy

import android.content.Intent
import android.net.Uri
import android.provider.Settings
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.navigation3.runtime.NavKey
import io.github.allen_s_projects_d.milauncher.ui.R
import io.github.allen_s_projects_d.milauncher.ui.component.preferences.Preference
import io.github.allen_s_projects_d.milauncher.ui.component.preferences.PreferenceCategory
import io.github.allen_s_projects_d.milauncher.ui.component.preferences.PreferenceScreen
import io.github.allen_s_projects_d.milauncher.ui.locals.LocalBackStack
import io.github.allen_s_projects_d.milauncher.ui.settings.backup.BackupSettingsRoute
import io.github.allen_s_projects_d.milauncher.ui.settings.debug.DebugSettingsRoute
import io.github.allen_s_projects_d.milauncher.ui.settings.integrations.IntegrationsSettingsRoute
import io.github.allen_s_projects_d.milauncher.ui.settings.plugins.PluginsSettingsRoute
import io.github.allen_s_projects_d.milauncher.ui.settings.search.SearchSettingsRoute
import kotlinx.serialization.Serializable

@Serializable
data object PrivacySettingsRoute : NavKey

@Composable
fun PrivacySettingsScreen() {
    val context = LocalContext.current
    val backStack = LocalBackStack.current

    PreferenceScreen(title = stringResource(R.string.privacy_settings_title)) {
        item {
            PreferenceCategory {
                Preference(
                    icon = R.drawable.lock_24px,
                    title = stringResource(R.string.privacy_settings_android_title),
                    summary = stringResource(R.string.privacy_settings_android_summary),
                    onClick = {
                        val intent = Intent(
                            Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
                            Uri.fromParts("package", context.packageName, null),
                        )
                        context.startActivity(intent)
                    },
                )
                Preference(
                    icon = R.drawable.search_24px,
                    title = stringResource(R.string.privacy_settings_search_title),
                    summary = stringResource(R.string.privacy_settings_search_summary),
                    onClick = { backStack.add(SearchSettingsRoute) },
                )
                Preference(
                    icon = R.drawable.power_24px,
                    title = stringResource(R.string.privacy_settings_integrations_title),
                    summary = stringResource(R.string.privacy_settings_integrations_summary),
                    onClick = { backStack.add(IntegrationsSettingsRoute) },
                )
                Preference(
                    icon = R.drawable.extension_24px,
                    title = stringResource(R.string.privacy_settings_plugins_title),
                    summary = stringResource(R.string.privacy_settings_plugins_summary),
                    onClick = { backStack.add(PluginsSettingsRoute) },
                )
            }
        }
        item {
            PreferenceCategory {
                Preference(
                    icon = R.drawable.settings_backup_restore_24px,
                    title = stringResource(R.string.privacy_settings_backup_title),
                    summary = stringResource(R.string.privacy_settings_backup_summary),
                    onClick = { backStack.add(BackupSettingsRoute) },
                )
                Preference(
                    icon = R.drawable.bug_report_24px,
                    title = stringResource(R.string.privacy_settings_diagnostics_title),
                    summary = stringResource(R.string.privacy_settings_diagnostics_summary),
                    onClick = { backStack.add(DebugSettingsRoute) },
                )
            }
        }
        item {
            PreferenceCategory {
                Preference(
                    icon = R.drawable.info_24px,
                    title = stringResource(R.string.privacy_settings_policy_title),
                    summary = stringResource(R.string.privacy_settings_policy_summary),
                    onClick = {
                        context.startActivity(
                            Intent(
                                Intent.ACTION_VIEW,
                                Uri.parse("https://github.com/allen-s-projects-D/Kvaesitso/blob/main/docs/privacy-policy.md"),
                            ),
                        )
                    },
                )
            }
        }
    }
}
