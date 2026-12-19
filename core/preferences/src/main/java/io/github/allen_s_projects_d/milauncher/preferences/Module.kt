package io.github.allen_s_projects_d.milauncher.preferences

import io.github.allen_s_projects_d.milauncher.backup.Backupable
import io.github.allen_s_projects_d.milauncher.preferences.feed.FeedSettings
import io.github.allen_s_projects_d.milauncher.preferences.search.ContactSearchSettings
import io.github.allen_s_projects_d.milauncher.preferences.media.MediaSettings
import io.github.allen_s_projects_d.milauncher.preferences.search.CalculatorSearchSettings
import io.github.allen_s_projects_d.milauncher.preferences.search.CalendarSearchSettings
import io.github.allen_s_projects_d.milauncher.preferences.search.FavoritesSettings
import io.github.allen_s_projects_d.milauncher.preferences.search.FileSearchSettings
import io.github.allen_s_projects_d.milauncher.preferences.search.LocationSearchSettings
import io.github.allen_s_projects_d.milauncher.preferences.search.RankingSettings
import io.github.allen_s_projects_d.milauncher.preferences.search.SearchFilterSettings
import io.github.allen_s_projects_d.milauncher.preferences.search.ShortcutSearchSettings
import io.github.allen_s_projects_d.milauncher.preferences.search.UnitConverterSettings
import io.github.allen_s_projects_d.milauncher.preferences.search.WebsiteSearchSettings
import io.github.allen_s_projects_d.milauncher.preferences.search.WikipediaSearchSettings
import io.github.allen_s_projects_d.milauncher.preferences.ui.BadgeSettings
import io.github.allen_s_projects_d.milauncher.preferences.ui.ClockWidgetSettings
import io.github.allen_s_projects_d.milauncher.preferences.ui.GestureSettings
import io.github.allen_s_projects_d.milauncher.preferences.ui.IconSettings
import io.github.allen_s_projects_d.milauncher.preferences.ui.LocaleSettings
import io.github.allen_s_projects_d.milauncher.preferences.ui.SearchUiSettings
import io.github.allen_s_projects_d.milauncher.preferences.ui.UiSettings
import io.github.allen_s_projects_d.milauncher.preferences.ui.UiState
import io.github.allen_s_projects_d.milauncher.preferences.weather.WeatherSettings
import org.koin.android.ext.koin.androidContext
import org.koin.core.qualifier.named
import org.koin.dsl.module

val preferencesModule = module {
    single { LauncherDataStore(androidContext()) }
    factory<Backupable>(named<LauncherDataStore>()) { get<LauncherDataStore>() }
    factory { MediaSettings(get()) }
    factory { ContactSearchSettings(get()) }
    factory { FileSearchSettings(get()) }
    factory { UnitConverterSettings(get()) }
    factory { BadgeSettings(get()) }
    factory { UiSettings(get()) }
    factory { ShortcutSearchSettings(get()) }
    factory { FavoritesSettings(get()) }
    factory { WikipediaSearchSettings(get()) }
    factory { IconSettings(get()) }
    factory { RankingSettings(get()) }
    factory { CalendarSearchSettings(get()) }
    factory { WebsiteSearchSettings(get()) }
    factory { UiState(get()) }
    factory { SearchUiSettings(get()) }
    factory { WeatherSettings(get()) }
    factory { GestureSettings(get()) }
    factory { CalculatorSearchSettings(get()) }
    factory { ClockWidgetSettings(get()) }
    factory { LocationSearchSettings(get()) }
    factory { SearchFilterSettings(get()) }
    factory { LocaleSettings(get()) }
    factory { FeedSettings(get()) }
}