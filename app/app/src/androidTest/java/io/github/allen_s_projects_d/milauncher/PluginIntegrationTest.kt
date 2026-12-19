package io.github.allen_s_projects_d.milauncher

import PluginScanner
import android.Manifest
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Bundle
import android.os.ParcelFileDescriptor
import android.os.SystemClock
import android.provider.Settings
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import io.github.allen_s_projects_d.milauncher.plugin.PluginApi
import io.github.allen_s_projects_d.milauncher.plugin.PluginType
import io.github.allen_s_projects_d.milauncher.plugin.config.StorageStrategy
import io.github.allen_s_projects_d.milauncher.plugin.contracts.ContactPluginContract
import io.github.allen_s_projects_d.milauncher.plugin.contracts.PluginContract
import io.github.allen_s_projects_d.milauncher.plugin.contracts.SearchPluginContract
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Assume.assumeTrue
import org.junit.Test
import org.junit.runner.RunWith

/**
 * Runs from the launcher process against the separately installed sample plugin APK.
 *
 * CI installs the sample APK first and grants this launcher package access through the sample
 * SDK's permission manager. The sample providers are synthetic and offline-only.
 */
@RunWith(AndroidJUnit4::class)
class PluginIntegrationTest {

    private val instrumentation = InstrumentationRegistry.getInstrumentation()
    private val context = instrumentation.targetContext

    @Before
    fun negotiateSamplePluginCompatibility() {
        runBlocking { PluginScanner(context).findPlugins() }
    }

    @Test
    fun installedSampleProvidersAreDiscoveredByTheLauncher() {
        context.packageManager.getApplicationInfo(SAMPLE_PACKAGE, 0)

        val discovered = runBlocking {
            PluginScanner(context).findPlugins()
        }.filter { it.packageName == SAMPLE_PACKAGE }

        assertEquals(
            setOf(CONTACT_AUTHORITY, SAVED_CONTACT_AUTHORITY),
            discovered.map { it.authority }.toSet(),
        )
        assertTrue(discovered.all { it.type == PluginType.ContactSearch })
    }

    @Test
    fun launcherAndSdkAgreeOnProviderTypesAndStorageConfiguration() {
        val discovered = runBlocking {
            PluginScanner(context).findPlugins()
        }.filter { it.packageName == SAMPLE_PACKAGE }

        assertEquals(
            setOf(CONTACT_AUTHORITY, SAVED_CONTACT_AUTHORITY),
            discovered.map { it.authority }.toSet(),
        )

        val copyConfig = PluginApi(CONTACT_AUTHORITY, context.contentResolver)
            .getSearchPluginConfig()
        assertNotNull(copyConfig)
        assertEquals(StorageStrategy.StoreCopy, copyConfig!!.storageStrategy)

        val referenceConfig = PluginApi(SAVED_CONTACT_AUTHORITY, context.contentResolver)
            .getSearchPluginConfig()
        assertNotNull(referenceConfig)
        assertEquals(StorageStrategy.StoreReference, referenceConfig!!.storageStrategy)

        val providerType = context.contentResolver.call(
            baseUri(CONTACT_AUTHORITY),
            PluginContract.Methods.GetType,
            null,
            launcherHandshake(),
        )
        assertEquals(PluginType.ContactSearch.name, providerType?.getString("type"))

        val providerState = context.contentResolver.call(
            baseUri(CONTACT_AUTHORITY),
            PluginContract.Methods.GetState,
            null,
            null,
        )
        assertEquals("Ready", providerState?.getString("type"))
    }

    @Test
    fun launcherReadsSerializedProviderResultsWithNetworkingDisabled() {
        assertEquals(
            "The integration emulator must be in airplane mode",
            1,
            Settings.Global.getInt(
                context.contentResolver,
                Settings.Global.AIRPLANE_MODE_ON,
                0,
            ),
        )

        val packageInfo = context.packageManager.getPackageInfo(
            SAMPLE_PACKAGE,
            PackageManager.GET_PERMISSIONS,
        )
        assertFalse(
            "The offline sample plugin must not request INTERNET permission",
            packageInfo.requestedPermissions.orEmpty().contains(Manifest.permission.INTERNET),
        )

        val result = queryContact(searchUri(CONTACT_AUTHORITY, "Ada"))
        assertEquals(
            ContactSnapshot(
                id = "sample-ada",
                name = "Ada Example",
                uri = "https://example.org/contacts/ada",
            ),
            result,
        )
    }

    @Test
    fun storeReferenceResultRestoresAfterThePluginProcessIsTerminated() {
        val original = queryContact(searchUri(SAVED_CONTACT_AUTHORITY, "Ada"))
        assertEquals("saved-ada", original.id)

        awaitPluginProcessId()
        // A provider bound from earlier ContentResolver calls is not considered a background
        // process by ActivityManager, so `am kill` can leave it alive. Force-stop terminates
        // all package processes and lets the subsequent provider query exercise a clean restart.
        shell("am force-stop --user current " + SAMPLE_PACKAGE)
        awaitPluginProcessExit()

        val restored = queryContact(rootUri(SAVED_CONTACT_AUTHORITY, original.id))
        assertEquals(original, restored)

        assertTrue("The provider process did not recover", awaitPluginProcessId().isNotBlank())
    }

    @Test
    fun launcherCannotReadProtectedPluginDataAfterPermissionRevocation() {
        assumeTrue(
            "This test is enabled by the emulator workflow after the sample fixture revokes access",
            InstrumentationRegistry.getArguments().getString("pluginPermissionExpectation") == "revoked",
        )

        assertThrows(SecurityException::class.java) {
            context.contentResolver.call(
                baseUri(CONTACT_AUTHORITY),
                PluginContract.Methods.GetState,
                null,
                null,
            )
        }
        assertThrows(SecurityException::class.java) {
            context.contentResolver.query(
                searchUri(CONTACT_AUTHORITY, "Ada"),
                null,
                null,
                null,
                null,
            )
        }

        // Discovery metadata remains intentionally public so the launcher can list the provider.
        val type = context.contentResolver.call(
            baseUri(CONTACT_AUTHORITY),
            PluginContract.Methods.GetType,
            null,
            null,
        )
        assertEquals(PluginType.ContactSearch.name, type?.getString("type"))
    }

    private fun queryContact(uri: Uri): ContactSnapshot {
        val cursor = context.contentResolver.query(uri, null, null, null, null)
        assertNotNull("No result cursor returned for " + uri, cursor)
        return cursor!!.use {
            val idColumn = it.getColumnIndexOrThrow(ContactPluginContract.ContactColumns.Id.name)
            val nameColumn = it.getColumnIndexOrThrow(ContactPluginContract.ContactColumns.Name.name)
            val uriColumn = it.getColumnIndexOrThrow(ContactPluginContract.ContactColumns.Uri.name)
            assertTrue("Provider returned no result rows for " + uri, it.moveToFirst())
            ContactSnapshot(
                id = it.getString(idColumn),
                name = it.getString(nameColumn),
                uri = it.getString(uriColumn),
            )
        }
    }

    private fun searchUri(authority: String, query: String): Uri {
        return baseUri(authority).buildUpon()
            .appendPath(SearchPluginContract.Paths.Search)
            .appendQueryParameter(SearchPluginContract.Params.Query, query)
            .appendQueryParameter(SearchPluginContract.Params.AllowNetwork, "false")
            .appendQueryParameter(SearchPluginContract.Params.Lang, "en")
            .build()
    }

    private fun rootUri(authority: String, id: String): Uri {
        return baseUri(authority).buildUpon()
            .appendPath(SearchPluginContract.Paths.Root)
            .appendPath(id)
            .appendQueryParameter(SearchPluginContract.Params.Lang, "en")
            .build()
    }

    private fun launcherHandshake(): Bundle = Bundle().apply {
        putInt(PluginContract.Compatibility.LauncherApiVersion, 1)
        putStringArrayList(
            PluginContract.Compatibility.LauncherCapabilities,
            arrayListOf("plugin.contacts.v1"),
        )
    }

    private fun baseUri(authority: String): Uri {
        return Uri.Builder()
            .scheme("content")
            .authority(authority)
            .build()
    }

    private fun awaitPluginProcessId(): String {
        val deadline = SystemClock.elapsedRealtime() + PROCESS_TIMEOUT_MS
        while (SystemClock.elapsedRealtime() < deadline) {
            val pid = shell("pidof " + SAMPLE_PACKAGE)
                .split(Regex("\\s+"))
                .firstOrNull()
                ?.takeIf { it.isNotBlank() }
            if (pid != null) return pid
            SystemClock.sleep(100)
        }
        throw AssertionError("The sample plugin process did not start")
    }

    private fun awaitPluginProcessExit() {
        val deadline = SystemClock.elapsedRealtime() + PROCESS_TIMEOUT_MS
        while (SystemClock.elapsedRealtime() < deadline) {
            if (shell("pidof " + SAMPLE_PACKAGE).isBlank()) return
            SystemClock.sleep(100)
        }
        throw AssertionError("The sample plugin process did not terminate")
    }

    private fun shell(command: String): String {
        val descriptor = instrumentation.uiAutomation.executeShellCommand(command)
        return ParcelFileDescriptor.AutoCloseInputStream(descriptor)
            .bufferedReader()
            .use { it.readText().trim() }
    }

    private data class ContactSnapshot(
        val id: String,
        val name: String,
        val uri: String,
    )

    private companion object {
        const val SAMPLE_PACKAGE = "io.github.allen_s_projects_d.milauncher.samples.contacts"
        const val CONTACT_AUTHORITY = "io.github.allen_s_projects_d.milauncher.samples.contacts.contacts"
        const val SAVED_CONTACT_AUTHORITY = "io.github.allen_s_projects_d.milauncher.samples.contacts.savedcontacts"
        const val PROCESS_TIMEOUT_MS = 10_000L
    }
}
