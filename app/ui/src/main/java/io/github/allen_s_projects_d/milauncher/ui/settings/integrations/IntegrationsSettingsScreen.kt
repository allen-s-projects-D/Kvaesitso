package io.github.allen_s_projects_d.milauncher.ui.settings.integrations

import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation3.runtime.NavKey
import io.github.allen_s_projects_d.milauncher.FeatureFlags
import io.github.allen_s_projects_d.milauncher.ktx.isAtLeastApiLevel
import io.github.allen_s_projects_d.milauncher.ui.R
import io.github.allen_s_projects_d.milauncher.ui.component.preferences.Preference
import io.github.allen_s_projects_d.milauncher.ui.component.preferences.PreferenceCategory
import io.github.allen_s_projects_d.milauncher.ui.component.preferences.PreferenceScreen
import io.github.allen_s_projects_d.milauncher.ui.locals.LocalBackStack
import io.github.allen_s_projects_d.milauncher.ui.settings.breezyweather.BreezyWeatherSettingsRoute
import io.github.allen_s_projects_d.milauncher.ui.settings.feed.FeedIntegrationSettingsRoute
import io.github.allen_s_projects_d.milauncher.ui.settings.media.MediaIntegrationSettingsRoute
import io.github.allen_s_projects_d.milauncher.ui.settings.nextcloud.NextcloudSettingsRoute
import io.github.allen_s_projects_d.milauncher.ui.settings.owncloud.OwncloudSettingsRoute
import io.github.allen_s_projects_d.milauncher.ui.settings.smartspacer.SmartspacerSettingsRoute
import io.github.allen_s_projects_d.milauncher.ui.settings.tasks.TasksIntegrationSettingsRoute
import io.github.allen_s_projects_d.milauncher.ui.settings.weather.WeatherIntegrationSettingsRoute
import io.github.allen_s_projects_d.milauncher.ui.settings.wikipedia.WikipediaSettingsRoute
import kotlinx.serialization.Serializable

@Serializable
data object IntegrationsSettingsRoute : NavKey

@Composable
fun IntegrationsSettingsScreen() {
    val viewModel: IntegrationsSettingsScreenVM = viewModel()
    val backStack = LocalBackStack.current

    PreferenceScreen(title = stringResource(R.string.preference_screen_integrations)) {
        item {
            PreferenceCategory {
                Preference(
                    title = stringResource(R.string.preference_weather_integration),
                    icon = R.drawable.light_mode_24px,
                    onClick = {
                        backStack.add(WeatherIntegrationSettingsRoute)
                    }
                )
                Preference(
                    title = stringResource(R.string.preference_media_integration),
                    icon = R.drawable.play_circle_24px,
                    onClick = {
                        backStack.add(MediaIntegrationSettingsRoute)
                    }
                )
                if (FeatureFlags.feed) {
                    Preference(
                        title = stringResource(R.string.preference_feed_integration),
                        icon = R.drawable.news_24px,
                        onClick = {
                            backStack.add(FeedIntegrationSettingsRoute)
                        }
                    )
                }
            }
        }
        item {
            PreferenceCategory {
                Preference(
                    title = stringResource(R.string.preference_nextcloud),
                    icon = R.drawable.nextcloud,
                    onClick = {
                        backStack.add(NextcloudSettingsRoute)
                    }
                )
                Preference(
                    title = stringResource(R.string.preference_owncloud),
                    icon = R.drawable.owncloud,
                    onClick = {
                        backStack.add(OwncloudSettingsRoute)
                    }
                )
                Preference(
                    title = stringResource(R.string.preference_search_wikipedia),
                    icon = R.drawable.wikipedia,
                    onClick = {
                        backStack.add(WikipediaSettingsRoute)
                    }
                )
            }
        }
        item {
            PreferenceCategory {
                Preference(
                    title = stringResource(R.string.preference_tasks_integration),
                    icon = R.drawable.check_24px_sharp,
                    onClick = {
                        backStack.add(TasksIntegrationSettingsRoute)
                    }
                )
                Preference(
                    title = stringResource(R.string.preference_breezyweather_integration),
                    icon = R.drawable.breezy_weather,
                    onClick = {
                        backStack.add(BreezyWeatherSettingsRoute)
                    }
                )
                if (isAtLeastApiLevel(29)) {
                    if (FeatureFlags.smartspacerIntegration) {
                        Preference(
                            title = stringResource(R.string.preference_smartspacer_integration),
                            icon = R.drawable.smartspacer,
                            onClick = {
                                backStack.add(SmartspacerSettingsRoute)
                            }
                        )
                    }
                }
            }
        }
    }
}