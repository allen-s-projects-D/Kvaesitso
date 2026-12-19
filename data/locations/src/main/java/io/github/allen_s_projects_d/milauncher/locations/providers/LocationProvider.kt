package io.github.allen_s_projects_d.milauncher.locations.providers

import io.github.allen_s_projects_d.milauncher.search.Location
import io.github.allen_s_projects_d.milauncher.search.UpdateResult

internal typealias AndroidLocation = android.location.Location

internal interface LocationProvider<TId> {
    suspend fun search(
        query: String,
        userLocation: AndroidLocation,
        allowNetwork: Boolean,
        searchRadiusMeters: Int,
        hideUncategorized: Boolean
    ): List<Location>
}