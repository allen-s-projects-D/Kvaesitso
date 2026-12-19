package io.github.allen_s_projects_d.milauncher.files

import io.github.allen_s_projects_d.milauncher.files.providers.LocalFile
import io.github.allen_s_projects_d.milauncher.files.providers.NextcloudFile
import io.github.allen_s_projects_d.milauncher.files.providers.OwncloudFile
import io.github.allen_s_projects_d.milauncher.files.providers.PluginFile
import io.github.allen_s_projects_d.milauncher.search.File
import io.github.allen_s_projects_d.milauncher.search.SearchableDeserializer
import io.github.allen_s_projects_d.milauncher.search.SearchableRepository
import org.koin.android.ext.koin.androidContext
import org.koin.core.qualifier.named
import org.koin.dsl.module

val filesModule = module {
    factory<SearchableRepository<File>>(named<File>()) {
        FileRepository(
            androidContext(),
            get(),
            get()
        )
    }
    factory<SearchableDeserializer>(named(LocalFile.Domain)) { LocalFileDeserializer(androidContext()) }
    factory<SearchableDeserializer>(named(OwncloudFile.Domain)) { OwncloudFileDeserializer() }
    factory<SearchableDeserializer>(named(NextcloudFile.Domain)) { NextcloudFileDeserializer() }
    factory<SearchableDeserializer>(named(PluginFile.Domain)) {
        PluginFileDeserializer(
            androidContext(),
            get()
        )
    }
}