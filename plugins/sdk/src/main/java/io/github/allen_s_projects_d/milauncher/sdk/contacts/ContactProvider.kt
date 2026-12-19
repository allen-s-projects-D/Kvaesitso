package io.github.allen_s_projects_d.milauncher.sdk.contacts

import android.database.Cursor
import android.net.Uri
import android.os.Bundle
import io.github.allen_s_projects_d.milauncher.plugin.PluginType
import io.github.allen_s_projects_d.milauncher.plugin.config.QueryPluginConfig
import io.github.allen_s_projects_d.milauncher.plugin.contracts.ContactPluginContract.ContactColumns
import io.github.allen_s_projects_d.milauncher.plugin.contracts.SearchPluginContract
import io.github.allen_s_projects_d.milauncher.plugin.data.buildCursor
import io.github.allen_s_projects_d.milauncher.plugin.data.get
import io.github.allen_s_projects_d.milauncher.sdk.base.QueryPluginProvider

abstract class ContactProvider(
    config: QueryPluginConfig,
) : QueryPluginProvider<String, Contact>(config) {

    override fun getQuery(uri: Uri): String? {
        return uri.getQueryParameter(SearchPluginContract.Params.Query)
    }

    override fun List<Contact>.toCursor(): Cursor {
        return buildCursor(ContactColumns, this) {
            put(ContactColumns.Id, it.id)
            put(ContactColumns.Uri, it.uri.toString())
            put(ContactColumns.Name, it.name)
            put(ContactColumns.PhoneNumbers, it.phoneNumbers)
            put(ContactColumns.EmailAddresses, it.emailAddresses)
            put(ContactColumns.PostalAddresses, it.postalAddresses)
            put(ContactColumns.CustomActions, it.customActions)
            put(ContactColumns.PhotoUri, it.photoUri?.toString())
        }
    }

    override fun Bundle.toResult(): Contact? {
        return Contact(
            id = get(ContactColumns.Id) ?: return null,
            name = get(ContactColumns.Name) ?: return null,
            uri = Uri.parse(get(ContactColumns.Uri) ?: return null),
            phoneNumbers = get(ContactColumns.PhoneNumbers) ?: emptyList(),
            emailAddresses = get(ContactColumns.EmailAddresses) ?: emptyList(),
            postalAddresses = get(ContactColumns.PostalAddresses) ?: emptyList(),
            customActions = get(ContactColumns.CustomActions) ?: emptyList(),
            photoUri = get(ContactColumns.PhotoUri)?.let { Uri.parse(it) },
        )
    }

    final override fun getPluginType(): PluginType {
        return PluginType.ContactSearch
    }
}