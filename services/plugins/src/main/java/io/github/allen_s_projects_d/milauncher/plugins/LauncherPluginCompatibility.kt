package io.github.allen_s_projects_d.milauncher.plugins

/**
 * Public capabilities exposed by the launcher plugin API.
 *
 * Increment API_VERSION for incompatible contract changes. Add capabilities when an optional
 * feature becomes available; plugins should request only the features they actually use.
 */
internal object LauncherPluginCompatibility {
    const val API_VERSION = 1

    val CAPABILITIES = setOf(
        "plugin.search.v1",
        "plugin.search.get",
        "plugin.search.refresh",
        "plugin.files.v1",
        "plugin.contacts.v1",
        "plugin.calendar.v1",
        "plugin.locations.v1",
        "plugin.weather.uv-index",
    )
}
