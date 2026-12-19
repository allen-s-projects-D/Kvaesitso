package io.github.allen_s_projects_d.milauncher.samples.contacts

import android.net.Uri
import android.os.Bundle
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import io.github.allen_s_projects_d.milauncher.plugin.contracts.PluginContract
import io.github.allen_s_projects_d.milauncher.sdk.permissions.PluginPermissionManager
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.flow.first
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class PluginCompatibilityHandshakeTest {
    private val instrumentation = InstrumentationRegistry.getInstrumentation()
    private val callerContext = instrumentation.context
    private val providerContext = instrumentation.targetContext
    private val authority = "${providerContext.packageName}.contacts"

    @Test
    fun legacyLauncherIsRejectedWhenPluginRequiresApiOne() {
        grantCallerPermission()
        callGetType(null)

        val state = callerContext.contentResolver.call(
            baseUri(),
            PluginContract.Methods.GetState,
            null,
            null,
        )

        assertEquals(PluginContract.Compatibility.IncompatibleState, state?.getString("type"))
        assertEquals(1, state?.getInt(PluginContract.Compatibility.MinimumLauncherApiVersion))
        assertEquals(0, state?.getInt(PluginContract.Compatibility.CurrentLauncherApiVersion))
        assertThrowsSecurityException()
    }

    @Test
    fun currentLauncherHandshakeAllowsProtectedOperations() {
        grantCallerPermission()
        callGetType(handshake(setOf("plugin.contacts.v1")))

        val state = callerContext.contentResolver.call(
            baseUri(),
            PluginContract.Methods.GetState,
            null,
            null,
        )
        assertEquals("Ready", state?.getString("type"))

        val cursor = callerContext.contentResolver.query(searchUri(), null, null, null, null)
        assertNotNull(cursor)
        cursor!!.use {
            assertTrue(it.moveToFirst())
            assertEquals("sample-ada", it.getString(it.getColumnIndexOrThrow("id")))
        }
    }

    @Test
    fun missingRequiredCapabilityIsReportedAndBlocked() {
        grantCallerPermission()
        callGetType(handshake(emptySet()))

        val state = callerContext.contentResolver.call(
            baseUri(),
            PluginContract.Methods.GetState,
            null,
            null,
        )
        assertEquals(PluginContract.Compatibility.IncompatibleState, state?.getString("type"))
        assertEquals(
            listOf("plugin.contacts.v1"),
            state?.getStringArrayList(PluginContract.Compatibility.MissingLauncherCapabilities),
        )
        assertThrowsSecurityException()
    }

    private fun grantCallerPermission() {
        val permissionManager = PluginPermissionManager(providerContext)
        callerPackages().forEach(permissionManager::grantPermission)
        val granted = runBlocking {
            callerPackages().associateWith { packageName ->
                permissionManager.hasPermission(packageName).first()
            }
        }
        assertTrue(granted.values.all { it })
    }

    private fun callerPackages(): Set<String> = setOf(
        providerContext.packageName,
        callerContext.packageName,
    )

    private fun callGetType(extras: Bundle?) {
        val response = callerContext.contentResolver.call(
            baseUri(),
            PluginContract.Methods.GetType,
            null,
            extras,
        )
        assertEquals("ContactSearch", response?.getString("type"))
    }

    private fun handshake(capabilities: Set<String>): Bundle = Bundle().apply {
        putInt(PluginContract.Compatibility.LauncherApiVersion, 1)
        putStringArrayList(
            PluginContract.Compatibility.LauncherCapabilities,
            ArrayList(capabilities),
        )
    }

    private fun assertThrowsSecurityException() {
        try {
            callerContext.contentResolver.query(searchUri(), null, null, null, null)
            throw AssertionError("Expected a SecurityException for an incompatible caller")
        } catch (_: SecurityException) {
            // Expected: compatibility checks are enforced before returning plugin data.
        }
    }

    private fun baseUri() = Uri.parse("content://$authority")

    private fun searchUri() = baseUri().buildUpon()
        .appendPath("search")
        .appendQueryParameter("query", "Ada")
        .appendQueryParameter("network", "false")
        .appendQueryParameter("lang", "en")
        .build()
}
