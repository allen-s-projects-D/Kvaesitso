package io.github.allen_s_projects_d.milauncher.services.favorites

import org.koin.dsl.module

val favoritesModule = module {
    factory { FavoritesService(get(), get()) }
}