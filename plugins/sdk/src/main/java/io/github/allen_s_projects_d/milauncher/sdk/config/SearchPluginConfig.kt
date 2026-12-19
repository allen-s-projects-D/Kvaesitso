package io.github.allen_s_projects_d.milauncher.sdk.config

import android.os.Bundle
import io.github.allen_s_projects_d.milauncher.plugin.config.QueryPluginConfig

internal fun QueryPluginConfig.toBundle(): Bundle {
    return Bundle().apply {
        putString("storageStrategy", storageStrategy.name)
    }
}