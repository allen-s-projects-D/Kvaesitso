package io.github.allen_s_projects_d.milauncher.wikipedia

import io.github.allen_s_projects_d.milauncher.search.Article
import io.github.allen_s_projects_d.milauncher.search.SearchableDeserializer
import io.github.allen_s_projects_d.milauncher.search.SearchableRepository
import org.koin.android.ext.koin.androidContext
import org.koin.core.qualifier.named
import org.koin.dsl.module

val wikipediaModule = module {
    single<SearchableRepository<Article>>(named<Article>()) { WikipediaRepository(androidContext(), get()) }
    factory<SearchableDeserializer>(named(Wikipedia.Domain)) { WikipediaDeserializer(androidContext()) }
}