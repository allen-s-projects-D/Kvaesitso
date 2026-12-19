package io.github.allen_s_projects_d.milauncher

import android.app.Application
import coil.ImageLoader
import coil.ImageLoaderFactory
import coil.decode.SvgDecoder
import io.github.allen_s_projects_d.milauncher.accounts.accountsModule
import io.github.allen_s_projects_d.milauncher.applications.applicationsModule
import io.github.allen_s_projects_d.milauncher.appshortcuts.appShortcutsModule
import io.github.allen_s_projects_d.milauncher.applock.appLockModule
import io.github.allen_s_projects_d.milauncher.backup.backupModule
import io.github.allen_s_projects_d.milauncher.badges.badgesModule
import io.github.allen_s_projects_d.milauncher.calculator.calculatorModule
import io.github.allen_s_projects_d.milauncher.calendar.calendarModule
import io.github.allen_s_projects_d.milauncher.contacts.contactsModule
import io.github.allen_s_projects_d.milauncher.data.customattrs.customAttrsModule
import io.github.allen_s_projects_d.milauncher.data.i18nDataModule
import io.github.allen_s_projects_d.milauncher.searchable.searchableModule
import io.github.allen_s_projects_d.milauncher.files.filesModule
import io.github.allen_s_projects_d.milauncher.icons.iconsModule
import io.github.allen_s_projects_d.milauncher.music.musicModule
import io.github.allen_s_projects_d.milauncher.search.searchModule
import io.github.allen_s_projects_d.milauncher.unitconverter.unitConverterModule
import io.github.allen_s_projects_d.milauncher.websites.websitesModule
import io.github.allen_s_projects_d.milauncher.widgets.widgetsModule
import io.github.allen_s_projects_d.milauncher.wikipedia.wikipediaModule
import io.github.allen_s_projects_d.milauncher.database.databaseModule
import io.github.allen_s_projects_d.milauncher.debug.initDebugMode
import io.github.allen_s_projects_d.milauncher.globalactions.globalActionsModule
import io.github.allen_s_projects_d.milauncher.notifications.notificationsModule
import io.github.allen_s_projects_d.milauncher.locations.locationsModule
import io.github.allen_s_projects_d.milauncher.permissions.permissionsModule
import io.github.allen_s_projects_d.milauncher.data.plugins.dataPluginsModule
import io.github.allen_s_projects_d.milauncher.devicepose.devicePoseModule
import io.github.allen_s_projects_d.milauncher.feed.feedModule
import io.github.allen_s_projects_d.milauncher.plugins.servicesPluginsModule
import io.github.allen_s_projects_d.milauncher.preferences.preferencesModule
import io.github.allen_s_projects_d.milauncher.profiles.profilesModule
import io.github.allen_s_projects_d.milauncher.searchactions.searchActionsModule
import io.github.allen_s_projects_d.milauncher.services.favorites.favoritesModule
import io.github.allen_s_projects_d.milauncher.services.tags.servicesTagsModule
import io.github.allen_s_projects_d.milauncher.services.widgets.widgetsServiceModule
import io.github.allen_s_projects_d.milauncher.themes.themesModule
import io.github.allen_s_projects_d.milauncher.weather.weatherModule
import kotlinx.coroutines.*
import org.koin.android.ext.koin.androidContext
import org.koin.android.ext.koin.androidLogger
import org.koin.core.context.startKoin
import org.koin.core.logger.Level
import kotlin.coroutines.CoroutineContext

class LauncherApplication : Application(), CoroutineScope, ImageLoaderFactory {

    private val applicationJob = SupervisorJob()

    override val coroutineContext: CoroutineContext = Dispatchers.Main + applicationJob

    override fun onCreate() {
        super.onCreate()

        if (BuildConfig.BUILD_TYPE == "debug") initDebugMode()

        startKoin {
            androidLogger(if (BuildConfig.DEBUG) Level.ERROR else Level.NONE)
            androidContext(this@LauncherApplication)
            modules(
                listOf(
                    accountsModule,
                    applicationsModule,
                    appShortcutsModule,
                    appLockModule,
                    baseModule,
                    calculatorModule,
                    badgesModule,
                    calendarModule,
                    contactsModule,
                    customAttrsModule,
                    databaseModule,
                    favoritesModule,
                    searchableModule,
                    filesModule,
                    globalActionsModule,
                    iconsModule,
                    musicModule,
                    notificationsModule,
                    permissionsModule,
                    preferencesModule,
                    searchModule,
                    searchActionsModule,
                    themesModule,
                    unitConverterModule,
                    weatherModule,
                    websitesModule,
                    widgetsModule,
                    wikipediaModule,
                    locationsModule,
                    servicesTagsModule,
                    widgetsServiceModule,
                    dataPluginsModule,
                    servicesPluginsModule,
                    backupModule,
                    devicePoseModule,
                    profilesModule,
                    i18nDataModule,
                    feedModule,
                )
            )
        }
    }

    override fun newImageLoader(): ImageLoader {
        return ImageLoader.Builder(applicationContext)
            .components {
                add(SvgDecoder.Factory())
            }
            .crossfade(true)
            .crossfade(200)
            .build()
    }
}