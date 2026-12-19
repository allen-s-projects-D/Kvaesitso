package de.mm20.launcher2.samples.contacts

import android.net.Uri
import de.mm20.launcher2.plugin.PluginCompatibility
import de.mm20.launcher2.plugin.config.QueryPluginConfig
import de.mm20.launcher2.plugin.config.StorageStrategy
import de.mm20.launcher2.sdk.base.GetParams
import de.mm20.launcher2.sdk.base.SearchParams
import de.mm20.launcher2.sdk.contacts.Contact
import de.mm20.launcher2.sdk.contacts.ContactProvider

/**
 * Deterministic StoreReference provider used by launcher/plugin integration tests.
 *
 * The fixture deliberately has no network client: both search and restoration are local.
 */
class SampleSavedContactSearchPlugin : ContactProvider(
    QueryPluginConfig(storageStrategy = StorageStrategy.StoreReference),
) {
    override val compatibility = PluginCompatibility(
        minimumLauncherApiVersion = 1,
        requiredLauncherCapabilities = setOf("plugin.contacts.v1"),
    )

    private val savedContacts = listOf(
        Contact(
            id = "saved-ada",
            name = "Ada Saved Example",
            uri = Uri.parse("https://example.org/contacts/saved-ada"),
        ),
    )

    override suspend fun search(query: String, params: SearchParams): List<Contact> {
        val normalizedQuery = query.trim()
        if (normalizedQuery.isEmpty()) return savedContacts
        return savedContacts.filter {
            it.name.contains(normalizedQuery, ignoreCase = true)
        }
    }

    override suspend fun get(id: String, params: GetParams): Contact? {
        return savedContacts.firstOrNull { it.id == id }
    }
}
