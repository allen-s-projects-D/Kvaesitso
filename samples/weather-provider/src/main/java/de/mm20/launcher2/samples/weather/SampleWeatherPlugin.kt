package de.mm20.launcher2.samples.weather

import de.mm20.launcher2.plugin.config.WeatherPluginConfig
import de.mm20.launcher2.sdk.weather.Forecast
import de.mm20.launcher2.sdk.weather.WeatherLocation
import de.mm20.launcher2.sdk.weather.WeatherProvider
import de.mm20.launcher2.sdk.weather.C
import de.mm20.launcher2.weather.WeatherIcon

/**
 * A deliberately offline provider that demonstrates the WeatherProvider API.
 *
 * Replace [sampleForecasts] with your own data source. Do not make network requests unless your
 * product requires them and the user has enabled online weather access.
 */
class SampleWeatherPlugin : WeatherProvider(
    WeatherPluginConfig(
        minUpdateInterval = 30 * 60 * 1000L,
        managedLocation = false,
    )
) {

    override suspend fun findLocations(query: String, lang: String): List<WeatherLocation> {
        if (query.isBlank()) return emptyList()
        return listOf(WeatherLocation.LatLon("Sample City", 47.4979, 19.0402))
    }

    override suspend fun getWeatherData(
        lat: Double,
        lon: Double,
        lang: String?,
    ): List<Forecast> = sampleForecasts("Current location")

    override suspend fun getWeatherData(
        location: WeatherLocation,
        lang: String?,
    ): List<Forecast> = sampleForecasts(
        when (location) {
            is WeatherLocation.Id -> location.name
            is WeatherLocation.LatLon -> location.name
            WeatherLocation.Managed -> "Current location"
        }
    )

    private fun sampleForecasts(location: String): List<Forecast> {
        val now = System.currentTimeMillis()
        return listOf(
            Forecast(
                timestamp = now,
                createdAt = now,
                temperature = 18.0.C,
                condition = "Partly cloudy (sample data)",
                icon = WeatherIcon.PartlyCloudy,
                humidity = 54,
                windSpeed = null,
                location = location,
                provider = "Sample Weather Plugin",
            ),
            Forecast(
                timestamp = now + 3 * 60 * 60 * 1000L,
                createdAt = now,
                temperature = 21.0.C,
                condition = "Clear (sample data)",
                icon = WeatherIcon.Clear,
                humidity = 42,
                location = location,
                provider = "Sample Weather Plugin",
            ),
        )
    }
}
