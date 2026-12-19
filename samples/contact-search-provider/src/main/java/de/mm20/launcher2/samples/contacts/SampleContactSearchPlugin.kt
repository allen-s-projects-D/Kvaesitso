package de.mm20.launcher2.samples.contacts

import android.net.Uri
import de.mm20.launcher2.plugin.PluginCompatibility
import de.mm20.launcher2.plugin.config.QueryPluginConfig
import de.mm20.launcher2.sdk.base.SearchParams
import de.mm20.launcher2.sdk.contacts.Contact
import de.mm20.launcher2.sdk.contacts.ContactProvider

/**
 * An offline contact-search example. The contacts are synthetic and exist only to demonstrate
 * the provider contract; replace this in-memory list with your own repository.
 */
class SampleContactSearchPlugin : ContactProvider(QueryPluginConfig()) {

    override val compatibility = PluginCompatibility(
        minimumLauncherApiVersion = 1,
        requiredLauncherCapabilities = setOf("plugin.contacts.v1"),
    )

    private val sampleContacts = listOf(
        Contact(
            id = "sample-ada",
            name = "Ada Example",
            uri = Uri.parse("https://example.org/contacts/ada"),
        ),
        Contact(
            id = "sample-alex",
            name = "Alex Example",
            uri = Uri.parse("https://example.org/contacts/alex"),
        ),
        Contact(
            id = "sample-sam",
            name = "Sam Example",
            uri = Uri.parse("https://example.org/contacts/sam"),
        ),
    )

    override suspend fun search(query: String, params: SearchParams): List<Contact> {
        val normalizedQuery = query.trim()
        if (normalizedQuery.isEmpty()) return sampleContacts
        return sampleContacts.filter { it.name.contains(normalizedQuery, ignoreCase = true) }
    }
}
