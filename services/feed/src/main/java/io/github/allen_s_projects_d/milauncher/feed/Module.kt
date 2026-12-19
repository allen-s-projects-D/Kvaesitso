package io.github.allen_s_projects_d.milauncher.feed

import org.koin.android.ext.koin.androidContext
import org.koin.dsl.module

val feedModule = module {
    single { FeedService(androidContext()) }
}