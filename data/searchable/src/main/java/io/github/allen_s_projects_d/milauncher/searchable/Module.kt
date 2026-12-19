package io.github.allen_s_projects_d.milauncher.searchable

import io.github.allen_s_projects_d.milauncher.backup.Backupable
import io.github.allen_s_projects_d.milauncher.search.SearchableDeserializer
import io.github.allen_s_projects_d.milauncher.search.Tag
import org.koin.core.qualifier.named
import org.koin.dsl.module

val searchableModule = module {
    factory <Backupable>(named<SavableSearchableRepository>()) { SavableSearchableRepositoryImpl(
        get(),
        get()
    ) }
    factory <SavableSearchableRepository> { SavableSearchableRepositoryImpl(get(), get()) }
}