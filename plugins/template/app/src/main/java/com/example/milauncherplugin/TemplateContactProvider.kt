package com.example.milauncherplugin

import android.net.Uri
import de.mm20.launcher2.plugin.PluginCompatibility
import de.mm20.launcher2.plugin.config.QueryPluginConfig
import de.mm20.launcher2.plugin.config.StorageStrategy
import de.mm20.launcher2.sdk.base.SearchParams
import de.mm20.launcher2.sdk.contacts.Contact
import de.mm20.launcher2.sdk.contacts.ContactProvider

/**
 * Replace this local example with your own contact repository and search implementation.
 *
 * Keep each returned ID stable across app restarts. If you use StoreReference, also override
 * get(id, params) and ensure it restores items without a network request.
 */
class TemplateContactProvider : ContactProvider(
    QueryPluginConfig(storageStrategy = StorageStrategy.StoreCopy)
) {
    override val compatibility = PluginCompatibility(
        minimumLauncherApiVersion = 1,
        requiredLauncherCapabilities = setOf("plugin.contacts.v1"),
    )

    private val exampleContact = Contact(
        id = "replace-with-stable-contact-id",
        name = "Example Contact",
        uri = Uri.parse("https://example.org/replace-this-contact-uri"),
    )

    override suspend fun search(query: String, params: SearchParams): List<Contact> {
        if (query.isBlank()) return emptyList()
        return listOf(exampleContact).filter {
            it.name.contains(query.trim(), ignoreCase = true)
        }
    }
}
