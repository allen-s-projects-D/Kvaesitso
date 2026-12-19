import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.content.pm.PackageManager
import android.net.Uri
import android.util.Log
import io.github.allen_s_projects_d.milauncher.crashreporter.CrashReporter
import io.github.allen_s_projects_d.milauncher.plugin.Plugin
import io.github.allen_s_projects_d.milauncher.plugin.PluginType
import io.github.allen_s_projects_d.milauncher.plugin.contracts.PluginContract
import io.github.allen_s_projects_d.milauncher.plugins.LauncherPluginCompatibility

class PluginScanner(
    private val context: Context,
) {
    suspend fun findPlugins(): List<Plugin> {
        val contentResolvers = context.packageManager.queryIntentContentProviders(
            Intent("io.github.allen_s_projects_d.milauncher.action.PLUGIN"),
            PackageManager.GET_META_DATA,
        )
        val plugins = mutableListOf<Plugin>()

        for (cr in contentResolvers) {
            try {
                val providerInfo = cr.providerInfo ?: continue
                val authority = providerInfo.authority ?: continue
                val handshake = Bundle().apply {
                    putInt(
                        PluginContract.Compatibility.LauncherApiVersion,
                        LauncherPluginCompatibility.API_VERSION,
                    )
                    putStringArrayList(
                        PluginContract.Compatibility.LauncherCapabilities,
                        ArrayList(LauncherPluginCompatibility.CAPABILITIES),
                    )
                }
                val bundle = context.contentResolver.call(
                    Uri.Builder()
                        .scheme("content")
                        .authority(authority)
                        .build(),
                    PluginContract.Methods.GetType,
                    null,
                    handshake,
                ) ?: continue
                val type = bundle.getString("type")
                    ?.let {
                        try {
                            PluginType.valueOf(it)
                        } catch (e: IllegalArgumentException) {
                            Log.e("MM20", "Invalid plugin type: $it")
                            null
                        }
                    } ?: continue
                plugins.add(
                    Plugin(
                        label = providerInfo.metaData?.getString("io.github.allen_s_projects_d.milauncher.plugin.label")
                            ?: cr.loadLabel(context.packageManager).toString(),
                        description = providerInfo.metaData?.getString("io.github.allen_s_projects_d.milauncher.plugin.description"),
                        packageName = providerInfo.packageName,
                        className = providerInfo.name,
                        type = type,
                        authority = authority,
                        enabled = false,
                    )
                )
            } catch (e: SecurityException) {
                CrashReporter.logException(e)
                continue
            } catch (e: Exception) {
                CrashReporter.logException(e)
                continue
            }
        }

        return plugins
    }
}