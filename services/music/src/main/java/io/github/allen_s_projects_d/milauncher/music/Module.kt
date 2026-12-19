package io.github.allen_s_projects_d.milauncher.music

import org.koin.android.ext.koin.androidContext
import org.koin.dsl.module

val musicModule = module {
    single<MusicService> { MusicServiceImpl(androidContext(), get(), get()) }
}