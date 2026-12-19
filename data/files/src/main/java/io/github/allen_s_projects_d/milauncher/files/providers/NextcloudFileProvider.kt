package io.github.allen_s_projects_d.milauncher.files.providers

import io.github.allen_s_projects_d.milauncher.nextcloud.NextcloudApiHelper
import io.github.allen_s_projects_d.milauncher.search.File
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlin.math.min

internal class NextcloudFileProvider(
    private val nextcloudClient: NextcloudApiHelper
) : FileProvider {
    override suspend fun search(query: String, allowNetwork: Boolean): List<File> {
        if (query.length < 4 || !allowNetwork) return emptyList()
        val server = nextcloudClient.getServer() ?: return emptyList()
        return withContext(Dispatchers.IO) {
            nextcloudClient.files.search(query).let { it.subList(0, min(10, it.size)) }.map {
                NextcloudFile(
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
}