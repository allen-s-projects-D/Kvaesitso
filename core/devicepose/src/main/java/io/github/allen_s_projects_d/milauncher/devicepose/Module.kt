package io.github.allen_s_projects_d.milauncher.devicepose

import org.koin.android.ext.koin.androidContext
import org.koin.dsl.module

val devicePoseModule = module {
    single<DevicePoseProvider> { DevicePoseProvider(androidContext()) }
}