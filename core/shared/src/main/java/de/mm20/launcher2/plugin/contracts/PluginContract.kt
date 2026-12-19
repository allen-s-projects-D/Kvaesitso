package de.mm20.launcher2.plugin.contracts

object PluginContract {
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