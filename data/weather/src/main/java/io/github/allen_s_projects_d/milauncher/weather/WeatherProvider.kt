package io.github.allen_s_projects_d.milauncher.weather

import io.github.allen_s_projects_d.milauncher.preferences.weather.WeatherLocation
import org.koin.core.component.KoinComponent
import org.koin.core.component.get
import org.koin.core.parameter.parametersOf

interface WeatherProvider {

    suspend fun getUpdateInterval(): Long {
        return 1000 * 60 * 60L
    }

    suspend fun getWeatherData(location: WeatherLocation): List<Forecast>?
    suspend fun getWeatherData(lat: Double, lon: Double): List<Forecast>?
    suspend fun findLocation(query: String): List<WeatherLocation>

    companion object: KoinComponent {
        internal fun getInstance(providerId: String): WeatherProvider {
            return get { parametersOf(providerId) }
        }
    }
}