package io.github.allen_s_projects_d.milauncher.files

import android.content.Context
import io.github.allen_s_projects_d.milauncher.files.providers.LocalFileProvider
import io.github.allen_s_projects_d.milauncher.files.providers.NextcloudFileProvider
import io.github.allen_s_projects_d.milauncher.files.providers.OwncloudFileProvider
import io.github.allen_s_projects_d.milauncher.files.providers.PluginFileProvider
import io.github.allen_s_projects_d.milauncher.nextcloud.NextcloudApiHelper
import io.github.allen_s_projects_d.milauncher.owncloud.OwncloudClient
import io.github.allen_s_projects_d.milauncher.permissions.PermissionGroup
import io.github.allen_s_projects_d.milauncher.permissions.PermissionsManager
import io.github.allen_s_projects_d.milauncher.preferences.search.FileSearchSettings
import io.github.allen_s_projects_d.milauncher.search.File
import io.github.allen_s_projects_d.milauncher.search.Location
import io.github.allen_s_projects_d.milauncher.search.SearchableRepository
import kotlinx.collections.immutable.ImmutableList
import kotlinx.collections.immutable.persistentListOf
import kotlinx.collections.immutable.toImmutableList
import kotlinx.collections.immutable.toPersistentList
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.combineTransform
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.supervisorScope

internal class FileRepository(
    private val context: Context,
    private val permissionsManager: PermissionsManager,
    private val settings: FileSearchSettings,
) : SearchableRepository<File> {

    private val nextcloudClient by lazy {
        NextcloudApiHelper(context)
    }
    private val owncloudClient by lazy {
        OwncloudClient(context)
    }

    override fun search(
        query: String,
        allowNetwork: Boolean,
    ): Flow<ImmutableList<File>> {
        if (query.isBlank()) {
            return flowOf(persistentListOf())
        }

        val hasPermission = permissionsManager.hasPermission(PermissionGroup.ExternalStorage)


        return combineTransform(settings.enabledProviders, hasPermission) { providerIds, permission ->
            emit(persistentListOf())
            if (providerIds.isEmpty()) {
                return@combineTransform
            }
            val providers = providerIds.mapNotNull {
                when (it) {
                    "local" -> if (permission) LocalFileProvider(
                        context,
                        permissionsManager
                    ) else null

                    "nextcloud" -> NextcloudFileProvider(nextcloudClient)
                    "owncloud" -> OwncloudFileProvider(owncloudClient)
                    else -> PluginFileProvider(context, it)
                }
            }

            supervisorScope {
                val result = MutableStateFlow(persistentListOf<File>())

                for (provider in providers) {
                    launch {
                        val r = provider.search(
                            query,
                            allowNetwork,
                        )
                        result.update {
                            (it + r).toPersistentList()
                        }
                    }
                }
                emitAll(result)
            }

        }
    }
}