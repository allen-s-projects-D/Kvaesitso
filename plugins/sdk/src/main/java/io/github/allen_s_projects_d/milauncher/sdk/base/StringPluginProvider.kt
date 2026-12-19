package io.github.allen_s_projects_d.milauncher.sdk.base

import android.net.Uri
import io.github.allen_s_projects_d.milauncher.plugin.config.QueryPluginConfig
import io.github.allen_s_projects_d.milauncher.plugin.contracts.SearchPluginContract

abstract class StringPluginProvider<T>(
    config: QueryPluginConfig,
) : QueryPluginProvider<String, T>(config) {

    override fun getQuery(uri: Uri): String? {
        return uri.getQueryParameter(SearchPluginContract.Paths.QueryParam)
    }
}