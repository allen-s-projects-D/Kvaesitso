package io.github.allen_s_projects_d.milauncher.appshortcuts

import io.github.allen_s_projects_d.milauncher.search.AppShortcut
import io.github.allen_s_projects_d.milauncher.search.SearchableDeserializer
import io.github.allen_s_projects_d.milauncher.search.SearchableRepository
import org.koin.android.ext.koin.androidContext
import org.koin.core.qualifier.named
import org.koin.dsl.module

val appShortcutsModule = module {
    single<AppShortcutRepository> {
        AppShortcutRepositoryImpl(
            androidContext(),
            get(),
            get(),
            get(),
            get(),
            get(),
        )
    }
    factory<SearchableRepository<AppShortcut>>(named<AppShortcut>()) { get<AppShortcutRepository>() }
    factory<SearchableDeserializer>(named(LauncherShortcut.Domain)) {
        LauncherShortcutDeserializer(
            androidContext()
        )
    }
    factory<SearchableDeserializer>(named(LegacyShortcut.Domain)) {
        LegacyShortcutDeserializer(
            androidContext()
        )
    }
}