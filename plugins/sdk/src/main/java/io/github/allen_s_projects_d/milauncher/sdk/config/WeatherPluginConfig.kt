package io.github.allen_s_projects_d.milauncher.sdk.config

import android.os.Bundle
import io.github.allen_s_projects_d.milauncher.plugin.config.WeatherPluginConfig

internal fun WeatherPluginConfig.toBundle(): Bundle {
    return Bundle().apply {
        putLong("minUpdateInterval", minUpdateInterval)
        putBoolean("managedLocation", managedLocation)
    }
}