package io.github.allen_s_projects_d.milauncher.contacts

import android.net.Uri
import android.os.Bundle
import android.os.ParcelFileDescriptor
import android.os.SystemClock
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import io.github.allen_s_projects_d.milauncher.contacts.providers.PluginContact
import io.github.allen_s_projects_d.milauncher.plugin.contracts.ContactPluginContract
import io.github.allen_s_projects_d.milauncher.plugin.Plugin
import io.github.allen_s_projects_d.milauncher.plugin.PluginRepository
import io.github.allen_s_projects_d.milauncher.plugin.PluginType
import io.github.allen_s_projects_d.milauncher.plugin.contracts.PluginContract
import io.github.allen_s_projects_d.milauncher.plugin.config.StorageStrategy
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith

/**
 * Exercises the launcher's actual saved-plugin-contact serializer and deserializer against the
 * separately installed sample plugin APK.
 */
@RunWith(AndroidJUnit4::class)
class PluginContactSerializationIntegrationTest {

    private val instrumentation = InstrumentationRegistry.getInstrumentation()
    // The instrumentation package owns the provider visibility queries and is allowlisted by the fixture.
    private val context = instrumentation.context

    @Test
    fun storeCopySavedContactRestoresFromItsSerializedPayload() {
        val saved = savedContact(CONTACT_AUTHORITY, StorageStrategy.StoreCopy)
        val serialized = PluginContactSerializer().serialize(saved)

        val restored = restore(serialized)

        assertNotNull(restored)
        assertTrue(restored is PluginContact)
        assertContact(restored as PluginContact, StorageStrategy.StoreCopy)
    }

    @Test
    fun storeReferenceSavedContactRestoresAfterPluginProcessTermination() {
        val saved = savedContact(SAVED_CONTACT_AUTHORITY, StorageStrategy.StoreReference)
        val serialized = PluginContactSerializer().serialize(saved)

        val installedApk = shell("pm path " + SAMPLE_PACKAGE)
        assertTrue(
            "The sample provider APK is not installed for caller " + context.packageName + ": " + installedApk,
            installedApk.startsWith("package:"),
        )
        val providerInfo = context.packageManager.resolveContentProvider(SAVED_CONTACT_AUTHORITY, 0)
        assertNotNull(
            "The StoreReference provider is installed but not visible to " + context.packageName,
            providerInfo,
        )

        val referenceUri = Uri.parse(
            "content://$SAVED_CONTACT_AUTHORITY/root/saved-ada?lang=en",
        )
        val referenceCursor = context.contentResolver.query(referenceUri, null, null, null, null)
        assertNotNull("The StoreReference provider returned no cursor for $referenceUri", referenceCursor)
        referenceCursor!!.use {
            assertTrue("The StoreReference provider returned no row for $referenceUri", it.moveToFirst())
            val idColumn = it.getColumnIndexOrThrow(ContactPluginContract.ContactColumns.Id.name)
            assertEquals("saved-ada", it.getString(idColumn))
        }

        val initial = restore(serialized)
        assertNotNull(initial)
        assertTrue(initial is PluginContact)
        assertContact(initial as PluginContact, StorageStrategy.StoreReference)

        awaitPluginProcessId()
        // Force-stop terminates the provider even if Android still retains a provider binding.
        // It preserves app data, allowing the subsequent content request to verify restoration.
        shell("am force-stop " + SAMPLE_PACKAGE)
        awaitPluginProcessExit()

        val restored = restore(serialized)
        assertNotNull(restored)
        assertTrue(restored is PluginContact)
        assertContact(restored as PluginContact, StorageStrategy.StoreReference)

        assertTrue("Restoring the reference did not restart the plugin process", awaitPluginProcessId().isNotBlank())
    }

    private fun restore(serialized: String) = runBlocking {
        PluginContactDeserializer(
            context,
            SinglePluginRepository(pluginsForSamples()),
        ).deserialize(serialized)
    }

    private fun savedContact(authority: String, strategy: StorageStrategy): PluginContact {
        val handshake = Bundle().apply {
            putInt(PluginContract.Compatibility.LauncherApiVersion, 1)
            putStringArrayList(
                PluginContract.Compatibility.LauncherCapabilities,
                arrayListOf("plugin.contacts.v1"),
            )
        }
        val type = context.contentResolver.call(
            Uri.parse("content://$authority"),
            PluginContract.Methods.GetType,
            null,
            handshake,
        )
        assertEquals("ContactSearch", type?.getString("type"))
        return PluginContact(
            id = if (strategy == StorageStrategy.StoreReference) "saved-ada" else "sample-ada",
            uri = Uri.parse(
                if (strategy == StorageStrategy.StoreReference) {
                    "https://example.org/contacts/saved-ada"
                } else {
                    "https://example.org/contacts/ada"
                },
            ),
            name = if (strategy == StorageStrategy.StoreReference) {
                "Ada Saved Example"
            } else {
                "Ada Example"
            },
            phoneNumbers = emptyList(),
            emailAddresses = emptyList(),
            postalAddresses = emptyList(),
            customActions = emptyList(),
            photoUri = null,
            authority = authority,
            storageStrategy = strategy,
            timestamp = 1234L,
            updatedSelf = null,
        )
    }

    private fun assertContact(contact: PluginContact, expectedStrategy: StorageStrategy) {
        assertEquals(
            if (expectedStrategy == StorageStrategy.StoreReference) "saved-ada" else "sample-ada",
            contact.id,
        )
        assertEquals(
            if (expectedStrategy == StorageStrategy.StoreReference) {
                "Ada Saved Example"
            } else {
                "Ada Example"
            },
            contact.name,
        )
        assertEquals(
            if (expectedStrategy == StorageStrategy.StoreReference) {
                "https://example.org/contacts/saved-ada"
            } else {
                "https://example.org/contacts/ada"
            },
            contact.uri.toString(),
        )
        assertEquals(expectedStrategy, contact.storageStrategy)
        assertEquals(
            if (expectedStrategy == StorageStrategy.StoreReference) {
                SAVED_CONTACT_AUTHORITY
            } else {
                CONTACT_AUTHORITY
            },
            contact.authority,
        )
    }

    private fun pluginsForSamples(): Map<String, Plugin> = mapOf(
        CONTACT_AUTHORITY to Plugin(
            enabled = true,
            label = "Sample contacts",
            packageName = SAMPLE_PACKAGE,
            className = "io.github.allen_s_projects_d.milauncher.samples.contacts.SampleContactSearchPlugin",
            type = PluginType.ContactSearch,
            authority = CONTACT_AUTHORITY,
        ),
        SAVED_CONTACT_AUTHORITY to Plugin(
            enabled = true,
            label = "Saved sample contacts",
            packageName = SAMPLE_PACKAGE,
            className = "io.github.allen_s_projects_d.milauncher.samples.contacts.SampleSavedContactSearchPlugin",
            type = PluginType.ContactSearch,
            authority = SAVED_CONTACT_AUTHORITY,
        ),
    )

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

    private class SinglePluginRepository(
        private val plugins: Map<String, Plugin>,
    ) : PluginRepository {
        override fun findMany(
            type: PluginType?,
            enabled: Boolean?,
            packageName: String?,
        ): Flow<List<Plugin>> {
            return flowOf(plugins.values.filter { plugin ->
                (type == null || plugin.type == type) &&
                    (enabled == null || plugin.enabled == enabled) &&
                    (packageName == null || plugin.packageName == packageName)
            })
        }

        override fun get(authority: String): Flow<Plugin?> {
            return flowOf(plugins[authority])
        }

        override fun insertMany(plugins: List<Plugin>): Job = Job()
        override fun insert(plugin: Plugin): Job = Job()
        override fun update(plugin: Plugin): Job = Job()
        override fun updateMany(plugins: List<Plugin>): Job = Job()
        override fun deleteMany(): Job = Job()
    }

    private companion object {
        const val SAMPLE_PACKAGE = "io.github.allen_s_projects_d.milauncher.samples.contacts"
        const val CONTACT_AUTHORITY = "io.github.allen_s_projects_d.milauncher.samples.contacts.contacts"
        const val SAVED_CONTACT_AUTHORITY = "io.github.allen_s_projects_d.milauncher.samples.contacts.savedcontacts"
        const val PROCESS_TIMEOUT_MS = 10_000L
    }
}
