package io.github.allen_s_projects_d.milauncher.weather

data class WeatherProviderInfo(
    val id: String,
    val name: String,
    val managedLocation: Boolean = false,
)