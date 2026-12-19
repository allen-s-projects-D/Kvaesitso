package io.github.allen_s_projects_d.milauncher.ui.settings

import android.content.Intent
import android.os.Bundle
import androidx.activity.compose.LocalActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.HorizontalSharedAxisNavigationTransitions
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.repeatOnLifecycle
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.ui.NavDisplay
import io.github.allen_s_projects_d.milauncher.ui.base.BaseActivity
import io.github.allen_s_projects_d.milauncher.ui.base.ProvideCompositionLocals
import io.github.allen_s_projects_d.milauncher.ui.locals.LocalBackStack
import io.github.allen_s_projects_d.milauncher.ui.locals.LocalDarkTheme
import io.github.allen_s_projects_d.milauncher.ui.locals.LocalWallpaperColors
import io.github.allen_s_projects_d.milauncher.ui.overlays.OverlayHost
import io.github.allen_s_projects_d.milauncher.ui.settings.about.AboutSettingsRoute
import io.github.allen_s_projects_d.milauncher.ui.settings.about.AboutSettingsScreen
import io.github.allen_s_projects_d.milauncher.ui.settings.appearance.AppearanceSettingsRoute
import io.github.allen_s_projects_d.milauncher.ui.settings.appearance.AppearanceSettingsScreen
import io.github.allen_s_projects_d.milauncher.ui.settings.appearance.ExportThemeSettingsRoute
import io.github.allen_s_projects_d.milauncher.ui.settings.appearance.ExportThemeSettingsScreen
import io.github.allen_s_projects_d.milauncher.ui.settings.appearance.ImportThemeSettingsRoute
import io.github.allen_s_projects_d.milauncher.ui.settings.appearance.ImportThemeSettingsScreen
import io.github.allen_s_projects_d.milauncher.ui.settings.apps.AppSearchSettingsRoute
import io.github.allen_s_projects_d.milauncher.ui.settings.apps.AppSearchSettingsScreen
import io.github.allen_s_projects_d.milauncher.ui.settings.appshortcuts.AppShortcutsSettingsRoute
import io.github.allen_s_projects_d.milauncher.ui.settings.appshortcuts.AppShortcutsSettingsScreen
import io.github.allen_s_projects_d.milauncher.ui.settings.backup.BackupSettingsRoute
import io.github.allen_s_projects_d.milauncher.ui.settings.backup.BackupSettingsScreen
import io.github.allen_s_projects_d.milauncher.ui.settings.breezyweather.BreezyWeatherSettingsRoute
import io.github.allen_s_projects_d.milauncher.ui.settings.breezyweather.BreezyWeatherSettingsScreen
import io.github.allen_s_projects_d.milauncher.ui.settings.buildinfo.BuildInfoSettingsRoute
import io.github.allen_s_projects_d.milauncher.ui.settings.buildinfo.BuildInfoSettingsScreen
import io.github.allen_s_projects_d.milauncher.ui.settings.calendarsearch.CalendarProviderSettingsRoute
import io.github.allen_s_projects_d.milauncher.ui.settings.calendarsearch.CalendarProviderSettingsScreen
import io.github.allen_s_projects_d.milauncher.ui.settings.calendarsearch.CalendarSearchSettingsRoute
import io.github.allen_s_projects_d.milauncher.ui.settings.calendarsearch.CalendarSearchSettingsScreen
import io.github.allen_s_projects_d.milauncher.ui.settings.colorscheme.ColorSchemeSettingsRoute
import io.github.allen_s_projects_d.milauncher.ui.settings.colorscheme.ColorSchemeSettingsScreen
import io.github.allen_s_projects_d.milauncher.ui.settings.colorscheme.ColorSchemesSettingsRoute
import io.github.allen_s_projects_d.milauncher.ui.settings.colorscheme.ColorSchemesSettingsScreen
import io.github.allen_s_projects_d.milauncher.ui.settings.contacts.ContactsSettingsRoute
import io.github.allen_s_projects_d.milauncher.ui.settings.contacts.ContactsSettingsScreen
import io.github.allen_s_projects_d.milauncher.ui.settings.crashreporter.CrashReportRoute
import io.github.allen_s_projects_d.milauncher.ui.settings.crashreporter.CrashReportScreen
import io.github.allen_s_projects_d.milauncher.ui.settings.crashreporter.CrashReporterRoute
import io.github.allen_s_projects_d.milauncher.ui.settings.crashreporter.CrashReporterScreen
import io.github.allen_s_projects_d.milauncher.ui.settings.debug.DebugSettingsRoute
import io.github.allen_s_projects_d.milauncher.ui.settings.debug.DebugSettingsScreen
import io.github.allen_s_projects_d.milauncher.ui.settings.debug.StringNormalizerTestRoute
import io.github.allen_s_projects_d.milauncher.ui.settings.debug.StringNormalizerTestScreen
import io.github.allen_s_projects_d.milauncher.ui.settings.easteregg.EasterEggSettingsRoute
import io.github.allen_s_projects_d.milauncher.ui.settings.easteregg.EasterEggSettingsScreen
import io.github.allen_s_projects_d.milauncher.ui.settings.favorites.FavoritesSettingsRoute
import io.github.allen_s_projects_d.milauncher.ui.settings.favorites.FavoritesSettingsScreen
import io.github.allen_s_projects_d.milauncher.ui.settings.feed.FeedIntegrationSettingsRoute
import io.github.allen_s_projects_d.milauncher.ui.settings.feed.FeedIntegrationSettingsScreen
import io.github.allen_s_projects_d.milauncher.ui.settings.filesearch.FileSearchSettingsRoute
import io.github.allen_s_projects_d.milauncher.ui.settings.filesearch.FileSearchSettingsScreen
import io.github.allen_s_projects_d.milauncher.ui.settings.filterbar.FilterBarSettingsRoute
import io.github.allen_s_projects_d.milauncher.ui.settings.filterbar.FilterBarSettingsScreen
import io.github.allen_s_projects_d.milauncher.ui.settings.gestures.GestureSettingsScreen
import io.github.allen_s_projects_d.milauncher.ui.settings.gestures.GesturesSettingsRoute
import io.github.allen_s_projects_d.milauncher.ui.settings.hiddenitems.HiddenItemsSettingsRoute
import io.github.allen_s_projects_d.milauncher.ui.settings.hiddenitems.HiddenItemsSettingsScreen
import io.github.allen_s_projects_d.milauncher.ui.settings.homescreen.HomescreenSettingsRoute
import io.github.allen_s_projects_d.milauncher.ui.settings.homescreen.HomescreenSettingsScreen
import io.github.allen_s_projects_d.milauncher.ui.settings.icons.IconsSettingsRoute
import io.github.allen_s_projects_d.milauncher.ui.settings.icons.IconsSettingsScreen
import io.github.allen_s_projects_d.milauncher.ui.settings.integrations.IntegrationsSettingsRoute
import io.github.allen_s_projects_d.milauncher.ui.settings.integrations.IntegrationsSettingsScreen
import io.github.allen_s_projects_d.milauncher.ui.settings.license.LicenseRoute
import io.github.allen_s_projects_d.milauncher.ui.settings.license.LicenseScreen
import io.github.allen_s_projects_d.milauncher.ui.settings.locale.CalendarSettingsRoute
import io.github.allen_s_projects_d.milauncher.ui.settings.locale.CalendarSettingsScreen
import io.github.allen_s_projects_d.milauncher.ui.settings.locale.CurrencySettingsRoute
import io.github.allen_s_projects_d.milauncher.ui.settings.locale.CurrencySettingsScreen
import io.github.allen_s_projects_d.milauncher.ui.settings.locale.LocaleSettingsRoute
import io.github.allen_s_projects_d.milauncher.ui.settings.locale.LocaleSettingsScreen
import io.github.allen_s_projects_d.milauncher.ui.settings.locale.MeasurementSystemSettingsRoute
import io.github.allen_s_projects_d.milauncher.ui.settings.locale.MeasurementSystemSettingsScreen
import io.github.allen_s_projects_d.milauncher.ui.settings.locations.LocationsSettingsRoute
import io.github.allen_s_projects_d.milauncher.ui.settings.locations.LocationsSettingsScreen
import io.github.allen_s_projects_d.milauncher.ui.settings.log.LogRoute
import io.github.allen_s_projects_d.milauncher.ui.settings.log.LogScreen
import io.github.allen_s_projects_d.milauncher.ui.settings.main.MainRoute
import io.github.allen_s_projects_d.milauncher.ui.settings.main.MainSettingsScreen
import io.github.allen_s_projects_d.milauncher.ui.settings.media.MediaIntegrationSettingsRoute
import io.github.allen_s_projects_d.milauncher.ui.settings.media.MediaIntegrationSettingsScreen
import io.github.allen_s_projects_d.milauncher.ui.settings.nextcloud.NextcloudSettingsRoute
import io.github.allen_s_projects_d.milauncher.ui.settings.nextcloud.NextcloudSettingsScreen
import io.github.allen_s_projects_d.milauncher.ui.settings.osm.OsmSettingsRoute
import io.github.allen_s_projects_d.milauncher.ui.settings.osm.OsmSettingsScreen
import io.github.allen_s_projects_d.milauncher.ui.settings.owncloud.OwncloudSettingsRoute
import io.github.allen_s_projects_d.milauncher.ui.settings.owncloud.OwncloudSettingsScreen
import io.github.allen_s_projects_d.milauncher.ui.settings.plugins.PluginSettingsRoute
import io.github.allen_s_projects_d.milauncher.ui.settings.plugins.PluginSettingsScreen
import io.github.allen_s_projects_d.milauncher.ui.settings.plugins.PluginsSettingsRoute
import io.github.allen_s_projects_d.milauncher.ui.settings.plugins.PluginsSettingsScreen
import io.github.allen_s_projects_d.milauncher.ui.settings.privacy.PrivacySettingsRoute
import io.github.allen_s_projects_d.milauncher.ui.settings.privacy.PrivacySettingsScreen
import io.github.allen_s_projects_d.milauncher.ui.settings.search.SearchSettingsRoute
import io.github.allen_s_projects_d.milauncher.ui.settings.search.SearchSettingsScreen
import io.github.allen_s_projects_d.milauncher.ui.settings.searchactions.SearchActionsSettingsRoute
import io.github.allen_s_projects_d.milauncher.ui.settings.searchactions.SearchActionsSettingsScreen
import io.github.allen_s_projects_d.milauncher.ui.settings.shapes.ShapeSchemeSettingsRoute
import io.github.allen_s_projects_d.milauncher.ui.settings.shapes.ShapeSchemeSettingsScreen
import io.github.allen_s_projects_d.milauncher.ui.settings.shapes.ShapeSchemesSettingsRoute
import io.github.allen_s_projects_d.milauncher.ui.settings.shapes.ShapeSchemesSettingsScreen
import io.github.allen_s_projects_d.milauncher.ui.settings.smartspacer.SmartspacerSettingsRoute
import io.github.allen_s_projects_d.milauncher.ui.settings.smartspacer.SmartspacerSettingsScreen
import io.github.allen_s_projects_d.milauncher.ui.settings.tags.TagsSettingsRoute
import io.github.allen_s_projects_d.milauncher.ui.settings.tags.TagsSettingsScreen
import io.github.allen_s_projects_d.milauncher.ui.settings.tasks.TasksIntegrationSettingsRoute
import io.github.allen_s_projects_d.milauncher.ui.settings.tasks.TasksIntegrationSettingsScreen
import io.github.allen_s_projects_d.milauncher.ui.settings.transparencies.TransparencySchemeSettingsRoute
import io.github.allen_s_projects_d.milauncher.ui.settings.transparencies.TransparencySchemeSettingsScreen
import io.github.allen_s_projects_d.milauncher.ui.settings.transparencies.TransparencySchemesSettingsRoute
import io.github.allen_s_projects_d.milauncher.ui.settings.transparencies.TransparencySchemesSettingsScreen
import io.github.allen_s_projects_d.milauncher.ui.settings.typography.TypographiesSettingsRoute
import io.github.allen_s_projects_d.milauncher.ui.settings.typography.TypographiesSettingsScreen
import io.github.allen_s_projects_d.milauncher.ui.settings.typography.TypographySettingsRoute
import io.github.allen_s_projects_d.milauncher.ui.settings.typography.TypographySettingsScreen
import io.github.allen_s_projects_d.milauncher.ui.settings.unitconverter.UnitConverterHelpSettingsRoute
import io.github.allen_s_projects_d.milauncher.ui.settings.unitconverter.UnitConverterHelpSettingsScreen
import io.github.allen_s_projects_d.milauncher.ui.settings.unitconverter.UnitConverterSettingsRoute
import io.github.allen_s_projects_d.milauncher.ui.settings.unitconverter.UnitConverterSettingsScreen
import io.github.allen_s_projects_d.milauncher.ui.settings.weather.WeatherIntegrationSettingsRoute
import io.github.allen_s_projects_d.milauncher.ui.settings.weather.WeatherIntegrationSettingsScreen
import io.github.allen_s_projects_d.milauncher.ui.settings.wikipedia.WikipediaSettingsRoute
import io.github.allen_s_projects_d.milauncher.ui.settings.wikipedia.WikipediaSettingsScreen
import io.github.allen_s_projects_d.milauncher.ui.theme.LauncherTheme
import io.github.allen_s_projects_d.milauncher.ui.theme.wallpaperColorsAsState

class SettingsActivity : BaseActivity() {

    private var initialRoute by mutableStateOf<NavKey?>(null)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        WindowCompat.enableEdgeToEdge(window)

        val newRoute = getStartRoute(intent)
        initialRoute = newRoute

        val entryProvider = entryProvider {
            entry<MainRoute> {
                MainSettingsScreen()
            }
            entry<AppearanceSettingsRoute> {
                AppearanceSettingsScreen()
            }
            entry<ExportThemeSettingsRoute> {
                ExportThemeSettingsScreen()
            }
            entry<ImportThemeSettingsRoute> {
                ImportThemeSettingsScreen(it.fromUri)
            }
            entry<HomescreenSettingsRoute> {
                HomescreenSettingsScreen()
            }
            entry<IconsSettingsRoute> {
                IconsSettingsScreen()
            }
            entry<ColorSchemesSettingsRoute> {
                ColorSchemesSettingsScreen()
            }
            entry<ColorSchemeSettingsRoute> {
                ColorSchemeSettingsScreen(it.id)
            }
            entry<ShapeSchemesSettingsRoute> {
                ShapeSchemesSettingsScreen()
            }
            entry<ShapeSchemeSettingsRoute> {
                ShapeSchemeSettingsScreen(it.id)
            }

            entry<TransparencySchemesSettingsRoute> {
                TransparencySchemesSettingsScreen()
            }
            entry<TransparencySchemeSettingsRoute> {
                TransparencySchemeSettingsScreen(it.id)
            }
            entry<TypographiesSettingsRoute> {
                TypographiesSettingsScreen()
            }
            entry<TypographySettingsRoute> {
                TypographySettingsScreen(it.id)
            }
            entry<SearchSettingsRoute> {
                SearchSettingsScreen()
            }
            entry<GesturesSettingsRoute> {
                GestureSettingsScreen()
            }
            entry<UnitConverterSettingsRoute> {
                UnitConverterSettingsScreen()
            }
            entry<UnitConverterHelpSettingsRoute> {
                UnitConverterHelpSettingsScreen()
            }
            entry<WikipediaSettingsRoute> {
                WikipediaSettingsScreen()
            }
            entry<LocationsSettingsRoute> {
                LocationsSettingsScreen()
            }
            entry<OsmSettingsRoute> {
                OsmSettingsScreen()
            }
            entry<FileSearchSettingsRoute> {
                FileSearchSettingsScreen()
            }
            entry<CalendarSearchSettingsRoute> {
                CalendarSearchSettingsScreen()
            }
            entry<CalendarProviderSettingsRoute> {
                CalendarProviderSettingsScreen(it.providerId)
            }
            entry<SearchActionsSettingsRoute> {
                SearchActionsSettingsScreen()
            }
            entry<HiddenItemsSettingsRoute> {
                HiddenItemsSettingsScreen()
            }
            entry<TagsSettingsRoute> {
                TagsSettingsScreen()
            }
            entry<FilterBarSettingsRoute> {
                FilterBarSettingsScreen()
            }
            entry<WeatherIntegrationSettingsRoute> {
                WeatherIntegrationSettingsScreen()
            }
            entry<MediaIntegrationSettingsRoute> {
                MediaIntegrationSettingsScreen()
            }
            entry<FavoritesSettingsRoute> {
                FavoritesSettingsScreen()
            }
            entry<AppShortcutsSettingsRoute> {
                AppShortcutsSettingsScreen()
            }
            entry<ContactsSettingsRoute> {
                ContactsSettingsScreen()
            }
            entry<IntegrationsSettingsRoute> {
                IntegrationsSettingsScreen()
            }
            entry<NextcloudSettingsRoute> {
                NextcloudSettingsScreen()
            }
            entry<OwncloudSettingsRoute> {
                OwncloudSettingsScreen()
            }
            entry<TasksIntegrationSettingsRoute> {
                TasksIntegrationSettingsScreen()
            }
            entry<BreezyWeatherSettingsRoute> {
                BreezyWeatherSettingsScreen()
            }
            entry<PluginsSettingsRoute> {
                PluginsSettingsScreen()
            }
            entry<PrivacySettingsRoute> {
                PrivacySettingsScreen()
            }
            entry<PluginSettingsRoute> {
                PluginSettingsScreen(it.pluginId)
            }
            entry<AboutSettingsRoute> {
                AboutSettingsScreen()
            }
            entry<BuildInfoSettingsRoute> {
                BuildInfoSettingsScreen()
            }
            entry<EasterEggSettingsRoute> {
                EasterEggSettingsScreen()
            }
            entry<DebugSettingsRoute> {
                DebugSettingsScreen()
            }
            entry<StringNormalizerTestRoute> {
                StringNormalizerTestScreen()
            }
            entry<LocaleSettingsRoute> {
                LocaleSettingsScreen()
            }
            entry<CalendarSettingsRoute> {
                CalendarSettingsScreen()
            }
            entry<CurrencySettingsRoute> {
                CurrencySettingsScreen()
            }
            entry<MeasurementSystemSettingsRoute> {
                MeasurementSystemSettingsScreen()
            }
            entry<BackupSettingsRoute> {
                BackupSettingsScreen()
            }
            entry<CrashReporterRoute> {
                CrashReporterScreen()
            }
            entry<LogRoute> {
                LogScreen()
            }
            entry<CrashReportRoute> {
                CrashReportScreen(it.fileName)
            }
            entry<LicenseRoute> {
                LicenseScreen(it.libraryName)
            }
            entry<AppSearchSettingsRoute> {
                AppSearchSettingsScreen()
            }
            entry<SmartspacerSettingsRoute> {
                SmartspacerSettingsScreen()
            }
            entry<FeedIntegrationSettingsRoute> {
                FeedIntegrationSettingsScreen()
            }
        }


        setContent {
            val backStack = rememberNavBackStack(MainRoute)

            LaunchedEffect(initialRoute) {
                if (initialRoute != null) {
                    backStack.clear()
                    backStack.add(initialRoute!!)
                }
            }

            val wallpaperColors by wallpaperColorsAsState()
            CompositionLocalProvider(
                LocalWallpaperColors provides wallpaperColors,
                LocalBackStack provides backStack,
            ) {
                ProvideCompositionLocals {
                    LauncherTheme {
                        val isDarkTheme = LocalDarkTheme.current
                        val lifecycleOwner = LocalLifecycleOwner.current
                        val activity = LocalActivity.current
                        val view = LocalView.current
                        LaunchedEffect(isDarkTheme) {
                            lifecycleOwner.repeatOnLifecycle(Lifecycle.State.RESUMED) {
                                val insetsController =
                                    WindowInsetsControllerCompat(activity!!.window, view)
                                insetsController.isAppearanceLightStatusBars = !isDarkTheme
                                insetsController.isAppearanceLightNavigationBars = !isDarkTheme
                            }
                        }

                        OverlayHost(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(MaterialTheme.colorScheme.surfaceContainer)
                        ) {
                            val density = LocalDensity.current
                            val scrim = HorizontalSharedAxisNavigationTransitions.scrimColor
                            NavDisplay(
                                backStack = backStack,
                                onBack = { backStack.removeLastOrNull() },
                                entryProvider = entryProvider,
                                transitionSpec = {
                                    HorizontalSharedAxisNavigationTransitions.forwardTransform()
                                },
                                popTransitionSpec = {
                                    HorizontalSharedAxisNavigationTransitions.backwardTransform()
                                },
                                predictivePopTransformSpec = {
                                    HorizontalSharedAxisNavigationTransitions.predictiveBackTransform(
                                        it,
                                        density,
                                        scrim
                                    )
                                },
                            )
                        }
                    }
                }
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        val newRoute = getStartRoute(intent)
        initialRoute = newRoute
    }

    private fun getStartRoute(intent: Intent): NavKey? {
        val routeName = if (intent.data?.host == "kvaesitso.mm20.de") {
            intent.data?.getQueryParameter("route") ?: return null
        } else {
            intent.getStringExtra(EXTRA_ROUTE) ?: return null
        }
        return when (routeName) {
            ROUTE_WEATHER_INTEGRATION -> WeatherIntegrationSettingsRoute
            ROUTE_MEDIA_INTEGRATION -> MediaIntegrationSettingsRoute
            ROUTE_SEARCH_ACTIONS -> SearchActionsSettingsRoute
            ROUTE_HIDDEN_ITEMS -> HiddenItemsSettingsRoute
            ROUTE_CRASH_REPORT if (intent.hasExtra(EXTRA_CRASH_REPORT_PATH)) -> {
                CrashReportRoute(intent.getStringExtra(EXTRA_CRASH_REPORT_PATH)!!)
            }

            else -> null
        }
    }

    companion object {
        const val EXTRA_ROUTE = "io.github.allen_s_projects_d.milauncher.settings.ROUTE"
        const val ROUTE_WEATHER_INTEGRATION = "settings/integrations/weather"
        const val ROUTE_MEDIA_INTEGRATION = "settings/integrations/media"
        const val ROUTE_SEARCH_ACTIONS = "settings/search/searchactions"
        const val ROUTE_HIDDEN_ITEMS = "settings/search/hiddenitems"
        const val ROUTE_CRASH_REPORT = "settings/debug/crashreport"
        const val EXTRA_CRASH_REPORT_PATH = "crash_report_path"
    }
}
