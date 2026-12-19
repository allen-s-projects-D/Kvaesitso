package io.github.allen_s_projects_d.milauncher.themes

import io.github.allen_s_projects_d.milauncher.backup.Backupable
import org.koin.core.qualifier.named
import org.koin.dsl.module

val themesModule = module {
    factory<Backupable>(named<ThemeRepository>()) { ThemeRepository(get(), get()) }
    factory { ThemeRepository(get(), get()) }
}