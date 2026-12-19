package io.github.allen_s_projects_d.milauncher.samples.contacts

import android.content.Context
import android.net.Uri
import android.os.Bundle
import android.os.CancellationSignal
import android.os.OperationCanceledException
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import io.github.allen_s_projects_d.milauncher.plugin.PluginType
import io.github.allen_s_projects_d.milauncher.plugin.contracts.ContactPluginContract
import io.github.allen_s_projects_d.milauncher.plugin.contracts.PluginContract
import io.github.allen_s_projects_d.milauncher.plugin.contracts.SearchPluginContract
import io.github.allen_s_projects_d.milauncher.sdk.permissions.PluginPermissionManager
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class SampleContactProviderInstrumentedTest {

    private val instrumentation = InstrumentationRegistry.getInstrumentation()
    private val targetContext: Context = instrumentation.targetContext
    private val callerContext: Context = instrumentation.context
    private val permissionManager = PluginPermissionManager(targetContext)
    private val providerUri = Uri.Builder()
        .scheme("content")
        .authority("${targetContext.packageName}.contacts")
        .build()

    @Before
    fun revokeTestCallerPermissions() {
        callerPackages().forEach(permissionManager::revokePermission)
    }

    @After
    fun cleanUpPermissions() {
        callerPackages().forEach(permissionManager::revokePermission)
    }

    @Test
    fun providerIsInstalledExportedAndDiscoverableWithoutDataPermission() {
        val providerInfo = targetContext.packageManager.resolveContentProvider(
            providerUri.authority!!,
            0,
        )
        assertNotNull(providerInfo)
        assertTrue(providerInfo!!.exported)

        val type = callerContext.contentResolver.call(
            providerUri,
            PluginContract.Methods.GetType,
            null,
            null,
        )

        assertEquals(PluginType.ContactSearch.name, type?.getString("type"))
        assertThrows(SecurityException::class.java) {
            callerContext.contentResolver.call(
                providerUri,
                PluginContract.Methods.GetState,
                null,
                null,
            )
        }
        assertThrows(SecurityException::class.java) {
            callerContext.contentResolver.call(
                providerUri,
                PluginContract.Methods.GetConfig,
                null,
                null,
            )
        }
    }

    @Test
    fun searchRequiresPermissionAndGrantAndRevokeAreEnforced() {
        val searchUri = searchUri("ada")

        assertThrows(SecurityException::class.java) {
            callerContext.contentResolver.query(searchUri, null, null, null, null)
        }

        grantTestCallerPermissions()
        val firstRead = readIds(searchUri)
        val repeatedRead = readIds(searchUri)
        assertEquals(listOf("sample-ada"), firstRead)
        assertEquals(firstRead, repeatedRead)

        val state = callerContext.contentResolver.call(
            providerUri,
            PluginContract.Methods.GetState,
            null,
            null,
        )
        assertEquals("Ready", state?.getString("type"))

        val config = callerContext.contentResolver.call(
            providerUri,
            PluginContract.Methods.GetConfig,
            null,
            null,
        )
        assertNotNull(config)

        callerPackages().forEach(permissionManager::revokePermission)
        assertThrows(SecurityException::class.java) {
            callerContext.contentResolver.query(searchUri, null, null, null, null)
        }
    }

    @Test
    fun emptyUnmatchedAndUnknownRequestsHavePredictableResults() {
        grantTestCallerPermissions()

        assertEquals(3, readIds(searchUri("")).size)
        assertTrue(readIds(searchUri("no matching contact")).isEmpty())

        val unsupportedUri = providerUri.buildUpon()
            .appendPath("unsupported")
            .build()
        assertNull(callerContext.contentResolver.query(unsupportedUri, null, null, null, null))
    }

    @Test
    fun alreadyCancelledSearchSignalsAreRejectedBeforeReadingResults() {
        grantTestCallerPermissions()
        val signal = CancellationSignal().apply { cancel() }

        val failure = assertThrows(RuntimeException::class.java) {
            callerContext.contentResolver.query(
                searchUri("Ada"),
                null,
                null,
                null,
                null,
                signal,
            )
        }

        assertTrue(
            "Expected cancellation, got ${failure::class.java.name}",
            failure is OperationCanceledException,
        )
    }

    private fun grantTestCallerPermissions() {
        callerPackages().forEach(permissionManager::grantPermission)
        val handshake = Bundle().apply {
            putInt(PluginContract.Compatibility.LauncherApiVersion, 1)
            putStringArrayList(
                PluginContract.Compatibility.LauncherCapabilities,
                arrayListOf("plugin.contacts.v1"),
            )
        }
        val type = callerContext.contentResolver.call(
            providerUri,
            PluginContract.Methods.GetType,
            null,
            handshake,
        )
        assertEquals(PluginType.ContactSearch.name, type?.getString("type"))
    }

    private fun callerPackages(): Set<String> = setOf(
        targetContext.packageName,
        callerContext.packageName,
    )

    private fun searchUri(query: String): Uri {
        val builder = providerUri.buildUpon()
            .appendPath(SearchPluginContract.Paths.Search)
            .appendQueryParameter(SearchPluginContract.Params.AllowNetwork, "false")
        builder.appendQueryParameter(SearchPluginContract.Params.Query, query)
        return builder.build()
    }

    private fun readIds(uri: Uri): List<String> {
        val cursor = callerContext.contentResolver.query(uri, null, null, null, null)
        assertNotNull(cursor)
        return cursor!!.use {
            val idColumn = it.getColumnIndexOrThrow(ContactPluginContract.ContactColumns.Id.name)
            buildList {
                while (it.moveToNext()) {
                    add(it.getString(idColumn))
                }
            }
        }
    }
}
