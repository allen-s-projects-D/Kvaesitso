package io.github.allen_s_projects_d.milauncher.samples.contacts

import android.net.Uri
import io.github.allen_s_projects_d.milauncher.plugin.PluginCompatibility
import io.github.allen_s_projects_d.milauncher.plugin.config.QueryPluginConfig
import io.github.allen_s_projects_d.milauncher.plugin.config.StorageStrategy
import io.github.allen_s_projects_d.milauncher.sdk.base.GetParams
import io.github.allen_s_projects_d.milauncher.sdk.base.SearchParams
import io.github.allen_s_projects_d.milauncher.sdk.contacts.Contact
import io.github.allen_s_projects_d.milauncher.sdk.contacts.ContactProvider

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
