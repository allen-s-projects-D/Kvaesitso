package io.github.allen_s_projects_d.milauncher.files.providers

import io.github.allen_s_projects_d.milauncher.owncloud.OwncloudClient
import io.github.allen_s_projects_d.milauncher.search.File

internal class OwncloudFileProvider(
    private val owncloudClient: OwncloudClient
) : FileProvider {
    override suspend fun search(query: String, allowNetwork: Boolean): List<File> {
        if (query.length < 4 || !allowNetwork) return emptyList()
        val server = owncloudClient.getServer() ?: return emptyList()
        return owncloudClient.files.query(query).map {
            OwncloudFile(
                fileId = it.id,
                label = it.name,
                path = server + it.url,
                mimeType = it.mimeType,
                size = it.size,
                isDirectory = it.isDirectory,
                server = server,
                owner = it.owner,
            )
        }
    }
}