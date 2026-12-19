package io.github.allen_s_projects_d.milauncher.websites

import io.github.allen_s_projects_d.milauncher.search.SearchableDeserializer
import io.github.allen_s_projects_d.milauncher.search.SearchableRepository
import io.github.allen_s_projects_d.milauncher.search.Website
import org.koin.android.ext.koin.androidContext
import org.koin.core.qualifier.named
import org.koin.dsl.module

val websitesModule = module {
    single<SearchableRepository<Website>>(named<Website>()) { WebsiteRepository(androidContext(), get()) }
    factory<SearchableDeserializer>(named(WebsiteImpl.Domain)) { WebsiteDeserializer() }
}