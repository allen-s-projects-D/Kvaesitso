package io.github.allen_s_projects_d.milauncher.contacts.providers

import io.github.allen_s_projects_d.milauncher.search.Contact

internal interface ContactProvider {
    suspend fun search(query: String, allowNetwork: Boolean): List<Contact>
}