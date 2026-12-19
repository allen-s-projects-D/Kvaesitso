package io.github.allen_s_projects_d.milauncher.plugin.config

import android.os.Bundle

fun QueryPluginConfig(bundle: Bundle): QueryPluginConfig {
    return QueryPluginConfig(
        storageStrategy = valueOfOrElse(
            bundle.getString(
                "storageStrategy",
                StorageStrategy.StoreCopy.name
            ),
            StorageStrategy.StoreCopy,
        )
    )
}

private fun valueOfOrElse(value: String, default: StorageStrategy): StorageStrategy {
    return try {
        StorageStrategy.valueOf(value)
    } catch (e: IllegalArgumentException) {
        default
    }
}