package io.github.allen_s_projects_d.milauncher.data.customattrs

import io.github.allen_s_projects_d.milauncher.backup.Backupable
import org.koin.core.qualifier.named
import org.koin.dsl.module

val customAttrsModule = module {
    factory<Backupable>(named<CustomAttributesRepository>()) { CustomAttributesRepositoryImpl(get(), get()) }
    factory<CustomAttributesRepository> { CustomAttributesRepositoryImpl(get(), get()) }
}