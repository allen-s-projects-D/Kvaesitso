package io.github.allen_s_projects_d.milauncher.globalactions

import org.koin.android.ext.koin.androidContext
import org.koin.dsl.module

val globalActionsModule = module {
    single { GlobalActionsService(androidContext()) }
}