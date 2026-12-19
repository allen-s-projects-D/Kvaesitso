package io.github.allen_s_projects_d.milauncher.plugin

import android.app.PendingIntent
import android.os.Bundle
import io.github.allen_s_projects_d.milauncher.plugin.contracts.PluginContract


sealed class PluginState {
    data class Ready(
        /**
         * Status text, providing additional info what this plugin is currently configured to do.
         * For example "Search %user's files on %service"
         */
        val text: String? = null,
    ) : PluginState()
    data class SetupRequired(
        val setupActivity: PendingIntent,
        val message: String? = null,
    ) : PluginState()

    data object Error: PluginState()

    data object NoPermission: PluginState()

    data class Incompatible(
        val minimumLauncherApiVersion: Int,
        val currentLauncherApiVersion: Int,
        val missingCapabilities: List<String>,
    ) : PluginState()

    companion object {
        fun fromBundle(bundle: Bundle): PluginState? {
            val type = bundle.getString("type") ?: return null
            return when(type) {
                "Ready" -> Ready(
                    text = bundle.getString("text"),
                )
                "SetupRequired" -> SetupRequired(
                    setupActivity = bundle.getParcelable("setupActivity") ?: return null,
                    message = bundle.getString("message"),
                )
                PluginContract.Compatibility.IncompatibleState -> Incompatible(
                    minimumLauncherApiVersion = bundle.getInt(
                        PluginContract.Compatibility.MinimumLauncherApiVersion,
                    ),
                    currentLauncherApiVersion = bundle.getInt(
                        PluginContract.Compatibility.CurrentLauncherApiVersion,
                    ),
                    missingCapabilities = bundle
                        .getStringArrayList(PluginContract.Compatibility.MissingLauncherCapabilities)
                        ?.toList()
                        ?: emptyList(),
                )
                else -> null
            }
        }
    }
}