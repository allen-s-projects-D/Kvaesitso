package io.github.allen_s_projects_d.milauncher.plugin

/**
 * Runtime requirements an external plugin declares for the launcher API.
 *
 * A zero minimum and no required capabilities preserves compatibility with launchers that
 * predate the handshake. Plugins should raise these requirements only when they use newer APIs.
 */
data class PluginCompatibility(
    val minimumLauncherApiVersion: Int = 0,
    val requiredLauncherCapabilities: Set<String> = emptySet(),
) {
    init {
        require(minimumLauncherApiVersion >= 0) {
            "minimumLauncherApiVersion must not be negative"
        }
        require(requiredLauncherCapabilities.none { it.isBlank() }) {
            "requiredLauncherCapabilities must not contain blank values"
        }
    }

    fun incompatibility(
        launcherApiVersion: Int,
        launcherCapabilities: Set<String>,
    ): PluginCompatibilityIssue? {
        require(launcherApiVersion >= 0) { "launcherApiVersion must not be negative" }

        val missing = (requiredLauncherCapabilities - launcherCapabilities).toSortedSet()
        if (launcherApiVersion >= minimumLauncherApiVersion && missing.isEmpty()) return null

        return PluginCompatibilityIssue(
            minimumLauncherApiVersion = minimumLauncherApiVersion,
            currentLauncherApiVersion = launcherApiVersion,
            missingCapabilities = missing.toList(),
        )
    }
}

data class PluginCompatibilityIssue(
    val minimumLauncherApiVersion: Int,
    val currentLauncherApiVersion: Int,
    val missingCapabilities: List<String>,
) {
    fun toMessage(): String = buildList {
        if (currentLauncherApiVersion < minimumLauncherApiVersion) {
            add("Requires launcher API $minimumLauncherApiVersion; caller provides API $currentLauncherApiVersion.")
        }
        if (missingCapabilities.isNotEmpty()) {
            add("Missing launcher capabilities: ${missingCapabilities.joinToString()}.")
        }
    }.joinToString(" ")
}
