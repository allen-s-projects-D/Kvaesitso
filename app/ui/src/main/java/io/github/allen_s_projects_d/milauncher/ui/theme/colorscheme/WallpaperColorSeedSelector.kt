package io.github.allen_s_projects_d.milauncher.ui.theme.colorscheme

import io.github.allen_s_projects_d.milauncher.preferences.WallpaperColorSource
import hct.Hct

/**
 * Selects the ARGB seed used to generate a wallpaper-derived color palette.
 * Missing secondary/tertiary colors fall back to the primary wallpaper color.
 */
internal fun selectWallpaperColorSeed(
    source: WallpaperColorSource,
    primary: Int,
    secondary: Int?,
    tertiary: Int?,
): Int = when (source) {
    WallpaperColorSource.Primary -> primary
    WallpaperColorSource.Secondary -> secondary ?: primary
    WallpaperColorSource.Tertiary -> tertiary ?: primary
    WallpaperColorSource.MostVibrant -> listOfNotNull(primary, secondary, tertiary)
        .maxByOrNull { Hct.fromInt(it).chroma } ?: primary
}