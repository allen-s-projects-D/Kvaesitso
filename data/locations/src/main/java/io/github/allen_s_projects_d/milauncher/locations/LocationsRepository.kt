package io.github.allen_s_projects_d.milauncher.locations

import android.content.Context
import io.github.allen_s_projects_d.milauncher.devicepose.DevicePoseProvider
import io.github.allen_s_projects_d.milauncher.locations.providers.PluginLocationProvider
import io.github.allen_s_projects_d.milauncher.locations.providers.openstreetmaps.OsmLocationProvider
import io.github.allen_s_projects_d.milauncher.permissions.PermissionGroup
import io.github.allen_s_projects_d.milauncher.permissions.PermissionsManager
import io.github.allen_s_projects_d.milauncher.preferences.search.LocationSearchSettings
import io.github.allen_s_projects_d.milauncher.search.Location
import io.github.allen_s_projects_d.milauncher.search.SearchableRepository
import kotlinx.collections.immutable.ImmutableList
import kotlinx.collections.immutable.persistentListOf
import kotlinx.collections.immutable.toPersistentList
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.combineTransform
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.take
import kotlinx.coroutines.flow.timeout
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.supervisorScope
import kotlin.time.Duration.Companion.seconds

internal class LocationsRepository(
    private val context: Context,
    private val settings: LocationSearchSettings,
    private val poseProvider: DevicePoseProvider,
    private val permissionsManager: PermissionsManager,
) : SearchableRepository<Location> {

    // Reuse the provider (and its HttpClient) instead of creating a new one for every search
    private val osmLocationProvider by lazy { OsmLocationProvider(context, settings) }

    @OptIn(FlowPreview::class)
    override fun search(
        query: String,
        allowNetwork: Boolean
    ): Flow<ImmutableList<Location>> {
        if (query.isBlank() || query.length <= 1) {
            return flowOf(persistentListOf())
        }
        // Named-place geocoding does not depend on the device's current location or permission.
        // Debounce searches so typing a city name does not generate a request for every character.
        val namedPlaces = kotlinx.coroutines.flow.flow {
            if (!allowNetwork || query.trim().length < 3) {
                emit(persistentListOf())
                return@flow
            }
            val settingsData = settings.data.first()
            if ("openstreetmaps" !in settingsData.providers) {
                emit(persistentListOf())
                return@flow
            }
            delay(650)
            emit(osmLocationProvider.searchNamedPlaces(query, settingsData.photonUrl).toPersistentList())
        }

        val nearbyPlaces = combineTransform(
            poseProvider
                .getLocation(minTimeMs = 2000, minDistanceM = 50.0f)
                // 1st location: lastCachedLocation of poseProvider, if available
                // 2nd location: LocationManager.getLastKnownLocation(), if available and better than lastCachedLocation
                // 3rd location: live location from LocationManager.requestLocationUpdates() that is better than any of the previous
                .take(3)
                // only request locations for 30 seconds
                .timeout(30.seconds),
            permissionsManager.hasPermission(PermissionGroup.Location),
            settings.data
        ) { userLocation, hasPermission, settingsData ->
            emit(persistentListOf())

            if (!hasPermission || settingsData.providers.isEmpty()) {
                return@combineTransform
            }

            val providers = settingsData.providers.map {
                when (it) {
                    "openstreetmaps" -> osmLocationProvider
                    else -> PluginLocationProvider(context, it)
                }
            }

            supervisorScope {
                val result = MutableStateFlow(persistentListOf<Location>())

                for (provider in providers) {
                    launch {
                        val r = provider.search(
                            query,
                            userLocation,
                            allowNetwork,
                            settingsData.searchRadius,
                            settingsData.hideUncategorized
                        )
                        result.update {
                            (it + r).toPersistentList()
                        }
                    }
                }
                emitAll(result)
            }
        }.onStart {
            // Let named-place results arrive even when a device location cannot be obtained.
            emit(persistentListOf())
        }.catch {
            emit(persistentListOf())
        }

        return combine(namedPlaces, nearbyPlaces) { named, nearby ->
            (named + nearby).distinctBy { it.key }.toPersistentList()
        }
    }
}