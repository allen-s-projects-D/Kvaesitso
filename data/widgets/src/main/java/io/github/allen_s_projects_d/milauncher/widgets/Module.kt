package io.github.allen_s_projects_d.milauncher.widgets

import io.github.allen_s_projects_d.milauncher.backup.Backupable
import org.koin.core.qualifier.named
import org.koin.dsl.module

val widgetsModule = module {
    factory<Backupable>(named<WidgetRepository>()) { WidgetRepositoryImpl(get()) }
    factory<WidgetRepository> { WidgetRepositoryImpl(get()) }
}