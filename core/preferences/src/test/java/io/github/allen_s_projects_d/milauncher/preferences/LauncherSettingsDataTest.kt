package io.github.allen_s_projects_d.milauncher.preferences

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
        Assert.assertEquals(4, settings.gridHorizontalSpacing)
        Assert.assertEquals(4, settings.gridVerticalSpacing)
        Assert.assertEquals(12, settings.gridLabelTextSize)
        Assert.assertEquals(1, settings.gridLabelMaxLines)
        Assert.assertEquals(GridLabelWeight.Normal, settings.gridLabelWeight)
        Assert.assertEquals(ScreenOrientation.Auto, settings.uiOrientation)
        Assert.assertEquals(1f, settings.surfacesOpacity, 0f)
        Assert.assertEquals(0, settings.surfacesBorderWidth)
        Assert.assertEquals(1f, settings.surfacesElevationScale, 0f)
        Assert.assertEquals(SurfaceBorderColor.Outline, settings.surfacesBorderColor)
        Assert.assertEquals(LauncherAnimationStyle.Automatic, settings.launcherAnimationStyle)
        Assert.assertEquals(1f, settings.launcherAnimationSpeed, 0f)
        Assert.assertFalse(settings.launcherReduceMotion)
        Assert.assertTrue(settings.launcherAnimationHaptics)
        Assert.assertNull(settings.locationSearchPhotonUrl)
        Assert.assertNull(settings.homeScreenDockColumnCount)
        Assert.assertNull(settings.homeScreenDockIconSize)
        Assert.assertNull(settings.homeScreenDockHorizontalSpacing)
        Assert.assertNull(settings.homeScreenDockVerticalSpacing)
        Assert.assertFalse(settings.homeScreenDockLabels)
    }

    @Test
    fun newPreferencesSurviveSerializationRoundTrip() {
        val settings = LauncherSettingsData(
            wallpaperColorSource = WallpaperColorSource.MostVibrant,
            searchInstantOpenApps = true,
            uiHighContrastColors = true,
            gridHorizontalSpacing = 12,
            gridVerticalSpacing = 16,
            gridLabelTextSize = 16,
            gridLabelMaxLines = 3,
            gridLabelWeight = GridLabelWeight.Bold,
            uiOrientation = ScreenOrientation.Landscape,
            surfacesOpacity = 0.65f,
            surfacesBorderWidth = 3,
            surfacesElevationScale = 1.6f,
            surfacesBorderColor = SurfaceBorderColor.Primary,
            launcherAnimationStyle = LauncherAnimationStyle.Rubberband,
            launcherAnimationSpeed = 1.5f,
            launcherReduceMotion = true,
            launcherAnimationHaptics = false,
            locationSearchPhotonUrl = "https://photon.example/api",
            homeScreenDockColumnCount = 7,
            homeScreenDockIconSize = 60,
            homeScreenDockHorizontalSpacing = 10,
            homeScreenDockVerticalSpacing = 12,
            homeScreenDockLabels = true,
        )

        val decoded = json.decodeFromString<LauncherSettingsData>(
            json.encodeToString(settings)
        )

        Assert.assertEquals(settings.wallpaperColorSource, decoded.wallpaperColorSource)
        Assert.assertEquals(settings.searchInstantOpenApps, decoded.searchInstantOpenApps)
        Assert.assertEquals(settings.uiHighContrastColors, decoded.uiHighContrastColors)
        Assert.assertEquals(settings.gridHorizontalSpacing, decoded.gridHorizontalSpacing)
        Assert.assertEquals(settings.gridVerticalSpacing, decoded.gridVerticalSpacing)
        Assert.assertEquals(settings.gridLabelTextSize, decoded.gridLabelTextSize)
        Assert.assertEquals(settings.gridLabelMaxLines, decoded.gridLabelMaxLines)
        Assert.assertEquals(settings.gridLabelWeight, decoded.gridLabelWeight)
        Assert.assertEquals(settings.uiOrientation, decoded.uiOrientation)
        Assert.assertEquals(settings.surfacesOpacity, decoded.surfacesOpacity, 0.001f)
        Assert.assertEquals(settings.surfacesBorderWidth, decoded.surfacesBorderWidth)
        Assert.assertEquals(settings.surfacesElevationScale, decoded.surfacesElevationScale, 0.001f)
        Assert.assertEquals(settings.surfacesBorderColor, decoded.surfacesBorderColor)
        Assert.assertEquals(settings.launcherAnimationStyle, decoded.launcherAnimationStyle)
        Assert.assertEquals(settings.launcherAnimationSpeed, decoded.launcherAnimationSpeed, 0.001f)
        Assert.assertEquals(settings.launcherReduceMotion, decoded.launcherReduceMotion)
        Assert.assertEquals(settings.launcherAnimationHaptics, decoded.launcherAnimationHaptics)
        Assert.assertEquals(settings.locationSearchPhotonUrl, decoded.locationSearchPhotonUrl)
        Assert.assertEquals(settings.homeScreenDockColumnCount, decoded.homeScreenDockColumnCount)
        Assert.assertEquals(settings.homeScreenDockIconSize, decoded.homeScreenDockIconSize)
        Assert.assertEquals(settings.homeScreenDockHorizontalSpacing, decoded.homeScreenDockHorizontalSpacing)
        Assert.assertEquals(settings.homeScreenDockVerticalSpacing, decoded.homeScreenDockVerticalSpacing)
        Assert.assertEquals(settings.homeScreenDockLabels, decoded.homeScreenDockLabels)
    }

    @Test
    fun settingsPayloadWithoutNewFieldsUsesSafeDefaults() {
        val decoded = json.decodeFromString<LauncherSettingsData>("""{"schemaVersion":6}""")

        Assert.assertEquals(WallpaperColorSource.Primary, decoded.wallpaperColorSource)
        Assert.assertFalse(decoded.searchInstantOpenApps)
        Assert.assertFalse(decoded.uiHighContrastColors)
        Assert.assertEquals(4, decoded.gridHorizontalSpacing)
        Assert.assertEquals(4, decoded.gridVerticalSpacing)
        Assert.assertEquals(12, decoded.gridLabelTextSize)
        Assert.assertEquals(1, decoded.gridLabelMaxLines)
        Assert.assertEquals(GridLabelWeight.Normal, decoded.gridLabelWeight)
        Assert.assertEquals(ScreenOrientation.Auto, decoded.uiOrientation)
        Assert.assertEquals(1f, decoded.surfacesElevationScale, 0f)
        Assert.assertEquals(SurfaceBorderColor.Outline, decoded.surfacesBorderColor)
        Assert.assertEquals(LauncherAnimationStyle.Automatic, decoded.launcherAnimationStyle)
        Assert.assertEquals(1f, decoded.launcherAnimationSpeed, 0f)
        Assert.assertFalse(decoded.launcherReduceMotion)
        Assert.assertTrue(decoded.launcherAnimationHaptics)
        Assert.assertNull(decoded.locationSearchPhotonUrl)
        Assert.assertNull(decoded.homeScreenDockColumnCount)
        Assert.assertNull(decoded.homeScreenDockIconSize)
        Assert.assertNull(decoded.homeScreenDockHorizontalSpacing)
        Assert.assertNull(decoded.homeScreenDockVerticalSpacing)
        Assert.assertFalse(decoded.homeScreenDockLabels)
    }

    @Test
    fun unknownFutureFieldsAreIgnored() {
        val decoded = json.decodeFromString<LauncherSettingsData>(
            """{"schemaVersion":6,"futureSetting":"value"}"""
        )

        Assert.assertEquals(6, decoded.schemaVersion)
    }
}