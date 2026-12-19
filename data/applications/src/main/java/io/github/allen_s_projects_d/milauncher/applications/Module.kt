package io.github.allen_s_projects_d.milauncher.applications

import io.github.allen_s_projects_d.milauncher.search.SearchableDeserializer
import io.github.allen_s_projects_d.milauncher.search.Application
import io.github.allen_s_projects_d.milauncher.search.SearchableRepository
import org.koin.android.ext.koin.androidContext
import org.koin.core.qualifier.named
import org.koin.dsl.module

val applicationsModule = module {
    factory<SearchableRepository<Application>>(named<Application>()) { get<AppRepository>() }
    single<AppRepository> { AppRepositoryImpl(androidContext(), get(), get(), get()) }
    factory<SearchableDeserializer>(named(LauncherApp.Domain)) { LauncherAppDeserializer(androidContext()) }
}