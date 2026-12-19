package io.github.allen_s_projects_d.milauncher.ui.common

import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import io.github.allen_s_projects_d.milauncher.preferences.weather.WeatherLocation
import io.github.allen_s_projects_d.milauncher.preferences.weather.WeatherSettings
import io.github.allen_s_projects_d.milauncher.weather.WeatherRepository
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.first
import org.koin.core.component.KoinComponent
import org.koin.core.component.inject
import kotlin.coroutines.coroutineContext

class WeatherLocationSearchDialogVM: ViewModel(), KoinComponent {
    private val weatherSettings: WeatherSettings by inject()
    private val repository: WeatherRepository by inject()

    val isSearchingLocation = mutableStateOf(false)
    val locationResults = mutableStateOf<List<WeatherLocation>>(emptyList())

    private var debounceSearchJob: Job? = null
    suspend fun searchLocation(query: String) {
        if (query.isBlank()) {
            locationResults.value = emptyList()
            isSearchingLocation.value = false
            return
        }
        debounceSearchJob?.cancelAndJoin()
        withContext(coroutineContext) {
            debounceSearchJob = launch {
                isSearchingLocation.value = true
                delay(1000)
                locationResults.value = repository.searchLocations(query).first()
                isSearchingLocation.value = false
            }
        }
    }

    fun setLocation(location: WeatherLocation) {
        locationResults.value = emptyList()
        weatherSettings.setLocation(location)
    }
}