package de.mm20.launcher2.preferences

import kotlinx.serialization.decodeFromString
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import org.junit.Assert
import org.junit.Test

class LauncherSettingsDataTest {

    private val json = Json {
        ignoreUnknownKeys = true
        encodeDefaults = true
        coerceInputValues = true
    }

    @Test
    fun newPreferencesHaveBackwardCompatibleDefaults() {
        val settings = LauncherSettingsData()

        Assert.assertEquals(WallpaperColorSource.Primary, settings.wallpaperColorSource)
        Assert.assertFalse(settings.searchInstantOpenApps)
        Assert.assertFalse(settings.uiHighContrastColors)
    }

    @Test
    fun newPreferencesSurviveSerializationRoundTrip() {
        val settings = LauncherSettingsData(
            wallpaperColorSource = WallpaperColorSource.MostVibrant,
            searchInstantOpenApps = true,
            uiHighContrastColors = true,
        )

        val decoded = json.decodeFromString<LauncherSettingsData>(
            json.encodeToString(settings)
        )

        Assert.assertEquals(settings.wallpaperColorSource, decoded.wallpaperColorSource)
        Assert.assertEquals(settings.searchInstantOpenApps, decoded.searchInstantOpenApps)
        Assert.assertEquals(settings.uiHighContrastColors, decoded.uiHighContrastColors)
    }

    @Test
    fun settingsPayloadWithoutNewFieldsUsesSafeDefaults() {
        val decoded = json.decodeFromString<LauncherSettingsData>("""{"schemaVersion":6}""")

        Assert.assertEquals(WallpaperColorSource.Primary, decoded.wallpaperColorSource)
        Assert.assertFalse(decoded.searchInstantOpenApps)
        Assert.assertFalse(decoded.uiHighContrastColors)
    }

    @Test
    fun unknownFutureFieldsAreIgnored() {
        val decoded = json.decodeFromString<LauncherSettingsData>(
            """{"schemaVersion":6,"futureSetting":"value"}"""
        )

        Assert.assertEquals(6, decoded.schemaVersion)
    }
}