package io.github.allen_s_projects_d.milauncher.sdk.base

import android.app.PendingIntent
import android.content.ContentProvider
import android.content.Context
import android.content.pm.PackageManager
import android.os.Binder
import android.os.Bundle
import io.github.allen_s_projects_d.milauncher.plugin.PluginCompatibility
import io.github.allen_s_projects_d.milauncher.plugin.PluginCompatibilityIssue
import io.github.allen_s_projects_d.milauncher.plugin.PluginType
import io.github.allen_s_projects_d.milauncher.plugin.contracts.PluginContract
import io.github.allen_s_projects_d.milauncher.sdk.PluginState
import io.github.allen_s_projects_d.milauncher.sdk.permissions.PluginPermissionManager
import io.github.allen_s_projects_d.milauncher.sdk.permissions.permissionsDataStore
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking

abstract class BasePluginProvider : ContentProvider() {

    /**
     * Declare a minimum launcher API version or capabilities when the plugin needs them.
     * The default keeps plugins compatible with launchers that do not send handshake metadata.
     */
    open val compatibility: PluginCompatibility = PluginCompatibility()

    private data class LauncherClient(val apiVersion: Int, val capabilities: Set<String>)

    private companion object {
        const val COMPATIBILITY_PREFERENCES = "milauncher_plugin_compatibility"
    }

    override fun call(method: String, arg: String?, extras: Bundle?): Bundle? {
        val context = context ?: return null
        return when (method) {
            PluginContract.Methods.GetType -> {
                rememberLauncherClient(context, extras)
                Bundle().apply {
                    putString("type", getPluginType().name)
                }
            }

            PluginContract.Methods.GetState -> {
                checkPermissionGranted(context)
                val issue = compatibilityIssue(context)
                if (issue != null) {
                    issue.toBundle()
                } else {
                    runBlocking { getPluginState() }.toBundle()
                }
            }

            PluginContract.Methods.GetConfig -> {
                checkPermissionOrThrow(context)
                getPluginConfig()
            }

            else -> super.call(method, arg, extras)
        }
    }

    internal abstract fun getPluginType(): PluginType

    internal open fun getPluginConfig(): Bundle {
        return Bundle.EMPTY
    }

    open suspend fun getPluginState(): PluginState {
        return PluginState.Ready()
    }

    internal fun checkPermissionOrThrow(context: Context) {
        checkPermissionGranted(context)
        compatibilityIssue(context)?.let {
            throw SecurityException(it.toMessage())
        }
    }

    private fun checkPermissionGranted(context: Context) {
        val packageName = callingPackage ?: throw IllegalArgumentException("No calling package")
        val permissionManager = PluginPermissionManager(context)
        val hasPermission = runBlocking {
            permissionManager.hasPermission(packageName).first()
        }
        if (!hasPermission) {
            throw SecurityException("Caller does not have permission to use plugins")
        }
    }

    private fun rememberLauncherClient(context: Context, extras: Bundle?) {
        val packageName = callingPackage ?: return
        val prefix = preferencePrefix(Binder.getCallingUid(), packageName)
        val client = LauncherClient(
            apiVersion = extras?.getInt(PluginContract.Compatibility.LauncherApiVersion, 0) ?: 0,
            capabilities = extras
                ?.getStringArrayList(PluginContract.Compatibility.LauncherCapabilities)
                ?.toSet()
                ?: emptySet(),
        )
        val saved = context.applicationContext
            .getSharedPreferences(COMPATIBILITY_PREFERENCES, Context.MODE_PRIVATE)
            .edit()
            .putInt("$prefix.apiVersion", client.apiVersion)
            .putStringSet("$prefix.capabilities", client.capabilities)
            .commit()
        check(saved) { "Could not persist launcher compatibility metadata for $packageName" }
    }

    private fun compatibilityIssue(context: Context): PluginCompatibilityIssue? {
        val packageName = callingPackage
            ?: return compatibility.incompatibility(0, emptySet())
        val prefix = preferencePrefix(Binder.getCallingUid(), packageName)
        val preferences = context.applicationContext
            .getSharedPreferences(COMPATIBILITY_PREFERENCES, Context.MODE_PRIVATE)
        val client = LauncherClient(
            apiVersion = preferences.getInt("$prefix.apiVersion", 0),
            capabilities = preferences.getStringSet("$prefix.capabilities", emptySet())?.toSet()
                ?: emptySet(),
        )
        return compatibility.incompatibility(client.apiVersion, client.capabilities)
    }

    private fun preferencePrefix(uid: Int, packageName: String): String = "launcher.$uid.$packageName"

    private fun PluginCompatibilityIssue.toBundle(): Bundle = Bundle().apply {
        putString("type", PluginContract.Compatibility.IncompatibleState)
        putInt(
            PluginContract.Compatibility.MinimumLauncherApiVersion,
            minimumLauncherApiVersion,
        )
        putInt(
            PluginContract.Compatibility.CurrentLauncherApiVersion,
            currentLauncherApiVersion,
        )
        putStringArrayList(
            PluginContract.Compatibility.MissingLauncherCapabilities,
            ArrayList(missingCapabilities),
        )
    }

    private fun PluginState.toBundle(): Bundle {
        when (this) {
            is PluginState.Ready -> {
                return Bundle().apply {
                    putString("type", "Ready")
                    putString("text", text)
                }
            }

            is PluginState.SetupRequired -> {
                val requestCode = (this::class.qualifiedName + "-setup").hashCode()
                return Bundle().apply {
                    putString("type", "SetupRequired")
                    putParcelable(
                        "setupActivity",
                        PendingIntent.getActivity(
                            context,
                            requestCode,
                            setupActivity,
                            PendingIntent.FLAG_IMMUTABLE,
                        )
                    )
                    putString("message", message)
                }
            }
        }
    }
}