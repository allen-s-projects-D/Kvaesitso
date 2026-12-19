package io.github.allen_s_projects_d.milauncher

import io.github.allen_s_projects_d.milauncher.base.BuildConfig

object FeatureFlags {
    val feed = BuildConfig.BUILD_TYPE != "release"
    val smartspacerIntegration = BuildConfig.BUILD_TYPE != "release"
}