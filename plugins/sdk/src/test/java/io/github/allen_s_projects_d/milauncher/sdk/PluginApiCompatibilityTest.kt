package io.github.allen_s_projects_d.milauncher.sdk

import io.github.allen_s_projects_d.milauncher.plugin.PluginType
import io.github.allen_s_projects_d.milauncher.plugin.config.StorageStrategy
import io.github.allen_s_projects_d.milauncher.plugin.contracts.CalendarPluginContract
import io.github.allen_s_projects_d.milauncher.plugin.contracts.ContactPluginContract
import io.github.allen_s_projects_d.milauncher.plugin.contracts.FilePluginContract
import io.github.allen_s_projects_d.milauncher.plugin.contracts.LocationPluginContract
import io.github.allen_s_projects_d.milauncher.plugin.contracts.PluginContract
import io.github.allen_s_projects_d.milauncher.plugin.contracts.SearchPluginContract
import io.github.allen_s_projects_d.milauncher.plugin.contracts.WeatherPluginContract
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import org.junit.Assert.assertEquals
import org.junit.Test

/**
 * Guard the IPC names that are shared by third-party plugins and the launcher.
 *
 * Changing these values is a protocol change, not an internal refactor. Update the SDK changelog
 * and launcher compatibility notes when an intentional breaking change is unavoidable.
 */
class PluginApiCompatibilityTest {

    @Test
    fun pluginTypesKeepTheirWireNamesAndOrder() {
        assertEquals(
            listOf("FileSearch", "Weather", "LocationSearch", "Calendar", "ContactSearch"),
            PluginType.values().map { it.name },
        )
    }

    @Test
    fun launcherIntentActionAndMetadataKeysUseTheMiLauncherNamespace() {
        assertEquals("io.github.allen_s_projects_d.milauncher.action.PLUGIN", PluginContract.Actions.Plugin)
        assertEquals("io.github.allen_s_projects_d.milauncher.plugin.label", PluginContract.Metadata.Label)
        assertEquals("io.github.allen_s_projects_d.milauncher.plugin.description", PluginContract.Metadata.Description)
        assertEquals("io.github.allen_s_projects_d.milauncher.plugin.author", PluginContract.Metadata.Author)
    }

    @Test
    fun discoveryAndStateMethodsKeepTheirNames() {
        assertEquals("getType", PluginContract.Methods.GetType)
        assertEquals("getState", PluginContract.Methods.GetState)
        assertEquals("getConfig", PluginContract.Methods.GetConfig)
    }

    @Test
    fun pluginCompatibilityHandshakeKeysRemainStable() {
        assertEquals("launcherApiVersion", PluginContract.Compatibility.LauncherApiVersion)
        assertEquals("launcherCapabilities", PluginContract.Compatibility.LauncherCapabilities)
        assertEquals("minimumLauncherApiVersion", PluginContract.Compatibility.MinimumLauncherApiVersion)
        assertEquals("requiredLauncherCapabilities", PluginContract.Compatibility.RequiredLauncherCapabilities)
        assertEquals("currentLauncherApiVersion", PluginContract.Compatibility.CurrentLauncherApiVersion)
        assertEquals("missingLauncherCapabilities", PluginContract.Compatibility.MissingLauncherCapabilities)
        assertEquals("Incompatible", PluginContract.Compatibility.IncompatibleState)
    }

    @Test
    fun queryPathsAndParametersKeepTheirNames() {
        assertEquals("search", SearchPluginContract.Paths.Search)
        assertEquals("root", SearchPluginContract.Paths.Root)
        assertEquals("refresh", SearchPluginContract.Paths.Refresh)
        assertEquals("query", SearchPluginContract.Params.Query)
        assertEquals("network", SearchPluginContract.Params.AllowNetwork)
        assertEquals("lang", SearchPluginContract.Params.Lang)
        assertEquals("updatedAt", SearchPluginContract.Params.UpdatedAt)
        assertEquals("notUpdated", SearchPluginContract.Extras.NotUpdated)
    }

    @Test
    fun searchAndContactResultColumnsKeepTheirNames() {
        assertEquals("id", ContactPluginContract.ContactColumns.Id.name)
        assertEquals("uri", ContactPluginContract.ContactColumns.Uri.name)
        assertEquals("name", ContactPluginContract.ContactColumns.Name.name)
        assertEquals("phone_numbers", ContactPluginContract.ContactColumns.PhoneNumbers.name)
        assertEquals("email_addresses", ContactPluginContract.ContactColumns.EmailAddresses.name)
        assertEquals("postal_addresses", ContactPluginContract.ContactColumns.PostalAddresses.name)
        assertEquals("custom_actions", ContactPluginContract.ContactColumns.CustomActions.name)
        assertEquals("photo_uri", ContactPluginContract.ContactColumns.PhotoUri.name)

        assertEquals("id", FilePluginContract.FileColumns.Id.name)
        assertEquals("display_name", FilePluginContract.FileColumns.DisplayName.name)
        assertEquals("mime_type", FilePluginContract.FileColumns.MimeType.name)
        assertEquals("uri", FilePluginContract.FileColumns.ContentUri.name)
        assertEquals("thumbnail_uri", FilePluginContract.FileColumns.ThumbnailUri.name)
    }

    @Test
    fun weatherLocationAndForecastColumnsKeepTheirNames() {
        assertEquals("forecasts", WeatherPluginContract.Paths.Forecasts)
        assertEquals("locations", WeatherPluginContract.Paths.Locations)
        assertEquals("lat", WeatherPluginContract.ForecastParams.Lat)
        assertEquals("lon", WeatherPluginContract.ForecastParams.Lon)
        assertEquals("location_name", WeatherPluginContract.ForecastParams.LocationName)
        assertEquals("lang", WeatherPluginContract.ForecastParams.Language)
        assertEquals("timestamp", WeatherPluginContract.ForecastColumns.Timestamp.name)
        assertEquals("temperature", WeatherPluginContract.ForecastColumns.Temperature.name)
        assertEquals("condition", WeatherPluginContract.ForecastColumns.Condition.name)
        assertEquals("location", WeatherPluginContract.ForecastColumns.Location.name)
    }

    @Test
    fun calendarAndLocationQueryColumnsKeepTheirNames() {
        assertEquals("calendar_lists", CalendarPluginContract.Paths.CalendarLists)
        assertEquals("start", CalendarPluginContract.Params.StartTime)
        assertEquals("end", CalendarPluginContract.Params.EndTime)
        assertEquals("exclude", CalendarPluginContract.Params.Exclude)
        assertEquals("id", CalendarPluginContract.EventColumns.Id.name)
        assertEquals("title", CalendarPluginContract.EventColumns.Title.name)
        assertEquals("start_time", CalendarPluginContract.EventColumns.StartTime.name)
        assertEquals("end_time", CalendarPluginContract.EventColumns.EndTime.name)
        assertEquals("completed", CalendarPluginContract.EventColumns.IsCompleted.name)

        assertEquals("search", LocationPluginContract.Paths.Search)
        assertEquals("query", LocationPluginContract.Params.Query)
        assertEquals("user_latitude", LocationPluginContract.Params.UserLatitude)
        assertEquals("user_longitude", LocationPluginContract.Params.UserLongitude)
        assertEquals("search_radius", LocationPluginContract.Params.SearchRadius)
        assertEquals("latitude", LocationPluginContract.LocationColumns.Latitude.name)
        assertEquals("longitude", LocationPluginContract.LocationColumns.Longitude.name)
    }

    @Test
    fun storageStrategyBundleNamesRemainStable() {
        // QueryPluginConfig.toBundle() exposes StorageStrategy.name to the launcher.
        assertEquals("StoreCopy", StorageStrategy.StoreCopy.name)
        assertEquals("StoreReference", StorageStrategy.StoreReference.name)
    }

    @Test
    fun storageStrategiesKeepTheirSerializedIdentifiers() {
        assertEquals("\"copy\"", Json.encodeToString(StorageStrategy.StoreCopy))
        assertEquals("\"ref\"", Json.encodeToString(StorageStrategy.StoreReference))
    }
}
