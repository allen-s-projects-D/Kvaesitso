package io.github.allen_s_projects_d.milauncher.ui.settings.about

import android.content.Intent
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.core.net.toUri
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation3.runtime.NavKey
import io.github.allen_s_projects_d.milauncher.licenses.OpenSourceLicenses
import io.github.allen_s_projects_d.milauncher.ui.R
import io.github.allen_s_projects_d.milauncher.ui.component.preferences.Preference
import io.github.allen_s_projects_d.milauncher.ui.component.preferences.PreferenceCategory
import io.github.allen_s_projects_d.milauncher.ui.component.preferences.PreferenceScreen
import io.github.allen_s_projects_d.milauncher.ui.locals.LocalBackStack
import io.github.allen_s_projects_d.milauncher.ui.settings.buildinfo.BuildInfoSettingsRoute
import io.github.allen_s_projects_d.milauncher.ui.settings.easteregg.EasterEggSettingsRoute
import io.github.allen_s_projects_d.milauncher.ui.settings.license.LicenseRoute
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.Serializable

@Serializable
data object AboutSettingsRoute : NavKey

@Composable
fun AboutSettingsScreen() {
    val viewModel: AboutSettingsScreenVM = viewModel()
    val backStack = LocalBackStack.current
    val context = LocalContext.current

    PreferenceScreen(title = stringResource(R.string.preference_screen_about)) {
        item {
            PreferenceCategory {
                var appVersion by remember { mutableStateOf<String?>(null) }
                LaunchedEffect(Unit) {
                    appVersion = withContext(Dispatchers.IO) {
                        context.packageManager.getPackageInfo(context.packageName, 0).versionName
                    }
                }
                var easterEggCounter by remember { mutableStateOf(0) }
                Preference(
                    title = stringResource(R.string.preference_version),
                    summary = appVersion,
                    onClick = {
                        easterEggCounter++
                        if (easterEggCounter >= 9) {
                            backStack.add(EasterEggSettingsRoute)
                            easterEggCounter = 0
                        }
                    },
                )
                Preference(
                    title = stringResource(R.string.preference_screen_buildinfo),
                    summary = stringResource(R.string.preference_screen_buildinfo_summary),
                    onClick = { backStack.add(BuildInfoSettingsRoute) },
                )
            }
        }
        item {
            PreferenceCategory(title = stringResource(R.string.preference_category_links)) {
                Preference(
                    icon = R.drawable.github,
                    title = "Source code",
                    summary = "github.com/allen-s-projects-D/Kvaesitso",
                    onClick = {
                        context.startActivity(
                            Intent(Intent.ACTION_VIEW, "https://github.com/allen-s-projects-D/Kvaesitso".toUri())
                        )
                    },
                )
                Preference(
                    icon = R.drawable.info_24px,
                    title = stringResource(R.string.privacy_policy_title),
                    summary = "docs/privacy-policy.md",
                    onClick = {
                        context.startActivity(
                            Intent(
                                Intent.ACTION_VIEW,
                                "https://github.com/allen-s-projects-D/Kvaesitso/blob/main/docs/privacy-policy.md".toUri()
                            )
                        )
                    },
                )
            }
        }
        item {
            PreferenceCategory(title = stringResource(R.string.preference_category_license)) {
                Preference(
                    icon = R.drawable.info_24px,
                    title = stringResource(R.string.preference_about_license),
                    summary = stringResource(R.string.preference_about_license_summary),
                    onClick = { backStack.add(LicenseRoute()) },
                )
            }
        }
        item {
            PreferenceCategory(title = stringResource(R.string.preference_category_licenses)) {
                for (library in OpenSourceLicenses.sortedBy { it.name.lowercase() }) {
                    Preference(
                        title = library.name,
                        summary = library.description,
                        onClick = { backStack.add(LicenseRoute(libraryName = library.name)) },
                    )
                }
            }
        }
    }
}
