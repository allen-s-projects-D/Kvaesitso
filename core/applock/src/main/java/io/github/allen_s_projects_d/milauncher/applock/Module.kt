package io.github.allen_s_projects_d.milauncher.applock

import org.koin.android.ext.koin.androidContext
import org.koin.dsl.module

val appLockModule = module {
    factory<AppLockManager> { AppLockManager(androidContext(), get(), get()) }
}
