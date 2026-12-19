package io.github.allen_s_projects_d.milauncher.ui.theme.colorscheme

import io.github.allen_s_projects_d.milauncher.preferences.WallpaperColorSource
import hct.Hct
import org.junit.Assert
import org.junit.Test

class WallpaperColorSeedSelectorTest {

    private val primary = 0xFF808080.toInt()
    private val vividRed = 0xFFFF0000.toInt()
    private val vividBlue = 0xFF0000FF.toInt()

    @Test
    fun primarySourceAlwaysUsesPrimary() {
        Assert.assertEquals(
            primary,
            selectWallpaperColorSeed(WallpaperColorSource.Primary, primary, vividRed, vividBlue),
        )
    }

    @Test
    fun secondaryAndTertiarySourcesUseTheirColorWhenPresent() {
        Assert.assertEquals(
            vividRed,
            selectWallpaperColorSeed(WallpaperColorSource.Secondary, primary, vividRed, vividBlue),
        )
        Assert.assertEquals(
            vividBlue,
            selectWallpaperColorSeed(WallpaperColorSource.Tertiary, primary, vividRed, vividBlue),
        )
    }

    @Test
    fun missingSecondaryAndTertiaryColorsFallBackToPrimary() {
        Assert.assertEquals(
            primary,
            selectWallpaperColorSeed(WallpaperColorSource.Secondary, primary, null, vividBlue),
        )
        Assert.assertEquals(
            primary,
            selectWallpaperColorSeed(WallpaperColorSource.Tertiary, primary, vividRed, null),
        )
    }

    @Test
    fun mostVibrantSourceSelectsTheHighestChromaCandidate() {
        val selected = selectWallpaperColorSeed(
            WallpaperColorSource.MostVibrant,
            primary,
            vividRed,
            vividBlue,
        )
        val selectedChroma = Hct.fromInt(selected).chroma
        Assert.assertTrue(selectedChroma > Hct.fromInt(primary).chroma)
        Assert.assertTrue(selectedChroma >= Hct.fromInt(vividRed).chroma)
        Assert.assertTrue(selectedChroma >= Hct.fromInt(vividBlue).chroma)
    }

    @Test
    fun mostVibrantWithOnlyPrimaryUsesPrimary() {
        Assert.assertEquals(
            primary,
            selectWallpaperColorSeed(WallpaperColorSource.MostVibrant, primary, null, null),
        )
    }
}