package io.github.allen_s_projects_d.milauncher.plugin

import android.content.Intent


data class PluginPackage(
    val packageName: String,
    val label: String,
    val description: String? = null,
    val author: String? = null,
    val settings: Intent? = null,
    val plugins: List<Plugin>,
    val isVerified: Boolean = false,
) {
    val enabled: Boolean = plugins.all { it.enabled }
}