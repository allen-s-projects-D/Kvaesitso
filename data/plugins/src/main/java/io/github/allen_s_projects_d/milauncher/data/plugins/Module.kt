package io.github.allen_s_projects_d.milauncher.data.plugins

import io.github.allen_s_projects_d.milauncher.database.AppDatabase
import io.github.allen_s_projects_d.milauncher.plugin.PluginRepository
import org.koin.dsl.module

val dataPluginsModule = module {
    factory<PluginRepository> { PluginRepositoryImpl(get<AppDatabase>().pluginDao()) }
}