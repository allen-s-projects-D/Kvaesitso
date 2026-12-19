package io.github.allen_s_projects_d.milauncher.samples.contacts

import android.net.Uri
import io.github.allen_s_projects_d.milauncher.plugin.PluginCompatibility
import io.github.allen_s_projects_d.milauncher.plugin.config.QueryPluginConfig
import io.github.allen_s_projects_d.milauncher.sdk.base.SearchParams
import io.github.allen_s_projects_d.milauncher.sdk.contacts.Contact
import io.github.allen_s_projects_d.milauncher.sdk.contacts.ContactProvider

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
