package io.github.allen_s_projects_d.milauncher.sdk.locations

data class LocationQuery(
    val query: String,
    val userLatitude: Double,
    val userLongitude: Double,
    val searchRadius: Long,
)
