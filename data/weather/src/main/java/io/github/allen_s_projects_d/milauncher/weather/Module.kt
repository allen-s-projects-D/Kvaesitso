package io.github.allen_s_projects_d.milauncher.weather

import io.github.allen_s_projects_d.milauncher.weather.breezy.BreezyWeatherProvider
import io.github.allen_s_projects_d.milauncher.weather.brightsky.BrightSkyProvider
import io.github.allen_s_projects_d.milauncher.weather.metno.MetNoProvider
import io.github.allen_s_projects_d.milauncher.weather.openweathermap.OpenWeatherMapProvider
import io.github.allen_s_projects_d.milauncher.weather.plugin.PluginWeatherProvider
import org.koin.android.ext.koin.androidContext
import org.koin.dsl.module

val weatherModule = module {
    single<WeatherRepository> { WeatherRepositoryImpl(androidContext(), get(), get(), get()) }
    factory<WeatherProvider> { (providerId: String) ->
        when (providerId) {
            OpenWeatherMapProvider.Id -> OpenWeatherMapProvider(androidContext())
            MetNoProvider.Id -> MetNoProvider(androidContext(), get())
            BrightSkyProvider.Id -> BrightSkyProvider(androidContext())
            BreezyWeatherProvider.Id -> BreezyWeatherProvider(androidContext())
            else -> PluginWeatherProvider(androidContext(), providerId)
        }
    }
}