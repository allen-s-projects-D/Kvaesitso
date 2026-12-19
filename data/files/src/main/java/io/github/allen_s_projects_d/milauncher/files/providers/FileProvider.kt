package io.github.allen_s_projects_d.milauncher.files.providers

import io.github.allen_s_projects_d.milauncher.search.File

internal interface FileProvider {
    suspend fun search(query: String, allowNetwork: Boolean): List<File>
}