package io.github.allen_s_projects_d.milauncher.plugin.contracts

object PluginContract {
    /** Android manifest action and metadata keys owned by the miLauncher plugin protocol. */
    object Actions {
        const val Plugin = "io.github.allen_s_projects_d.milauncher.action.PLUGIN"
    }

    object Metadata {
        const val Label = "io.github.allen_s_projects_d.milauncher.plugin.label"
        const val Description = "io.github.allen_s_projects_d.milauncher.plugin.description"
        const val Author = "io.github.allen_s_projects_d.milauncher.plugin.author"
    }

    object Methods {
        const val GetType = "getType"
        const val GetState = "getState"
        const val GetConfig = "getConfig"
    }

    /** Stable wire keys for the opt-in launcher API compatibility handshake. */
    object Compatibility {
        const val LauncherApiVersion = "launcherApiVersion"
        const val LauncherCapabilities = "launcherCapabilities"
        const val MinimumLauncherApiVersion = "minimumLauncherApiVersion"
        const val RequiredLauncherCapabilities = "requiredLauncherCapabilities"
        const val CurrentLauncherApiVersion = "currentLauncherApiVersion"
        const val MissingLauncherCapabilities = "missingLauncherCapabilities"
        const val IncompatibleState = "Incompatible"
    }
}