package com.example.milauncherplugin

import android.net.Uri
import io.github.allen_s_projects_d.milauncher.plugin.PluginCompatibility
import io.github.allen_s_projects_d.milauncher.plugin.config.QueryPluginConfig
import io.github.allen_s_projects_d.milauncher.plugin.config.StorageStrategy
import io.github.allen_s_projects_d.milauncher.sdk.base.SearchParams
import io.github.allen_s_projects_d.milauncher.sdk.contacts.Contact
import io.github.allen_s_projects_d.milauncher.sdk.contacts.ContactProvider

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
