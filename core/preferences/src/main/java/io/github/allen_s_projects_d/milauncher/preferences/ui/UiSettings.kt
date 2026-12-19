package io.github.allen_s_projects_d.milauncher.preferences.ui

import io.github.allen_s_projects_d.milauncher.preferences.ColorScheme
import io.github.allen_s_projects_d.milauncher.preferences.GestureAction
import io.github.allen_s_projects_d.milauncher.preferences.IconShape
import io.github.allen_s_projects_d.milauncher.preferences.LauncherAnimationStyle
import io.github.allen_s_projects_d.milauncher.preferences.SurfaceBorderColor
import io.github.allen_s_projects_d.milauncher.preferences.GridLabelWeight
import io.github.allen_s_projects_d.milauncher.preferences.LauncherDataStore
import io.github.allen_s_projects_d.milauncher.preferences.WallpaperColorSource
import io.github.allen_s_projects_d.milauncher.preferences.ScreenOrientation
import io.github.allen_s_projects_d.milauncher.preferences.SearchBarColors
import io.github.allen_s_projects_d.milauncher.preferences.SearchBarStyle
import io.github.allen_s_projects_d.milauncher.preferences.SystemBarColors
import io.github.allen_s_projects_d.milauncher.preferences.WidgetScreenTarget
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import java.util.UUID

data class CardStyle(
    val opacity: Float = 1f,
    val borderWidth: Int = 0,
    val elevationScale: Float = 1f,
    val borderColor: SurfaceBorderColor = SurfaceBorderColor.Outline,
)

data class MotionSettings(
    val style: LauncherAnimationStyle = LauncherAnimationStyle.Automatic,
    val speed: Float = 1f,
    val reduceMotion: Boolean = false,
    val haptics: Boolean = true,
)

data class GridSettings(
    val columnCount: Int = 5,
    val iconSize: Int = 48,
    val showLabels: Boolean = true,
    val showList: Boolean = false,
    val showListIcons: Boolean = true,
    val horizontalSpacing: Int = 4,
    val verticalSpacing: Int = 4,
    val labelTextSize: Int = 12,
    val labelMaxLines: Int = 1,
    val labelWeight: GridLabelWeight = GridLabelWeight.Normal,
)

data class DockSettings(
    val columnCount: Int = 5,
    val iconSize: Int = 48,
    val showLabels: Boolean = false,
    val horizontalSpacing: Int = 4,
    val verticalSpacing: Int = 4,
)

class UiSettings internal constructor(
    private val launcherDataStore: LauncherDataStore,
) {
    val favoritesEnabled
        get() = launcherDataStore.data.map { it.favoritesEnabled || it.homeScreenDock }

    val iconShape
        get() = launcherDataStore.data.map {
            it.iconsShape
        }

    fun setIconShape(iconShape: IconShape) {
        launcherDataStore.update {
            it.copy(iconsShape = iconShape)
        }
    }

    val gridSettings
        get() = launcherDataStore.data.map {
            GridSettings(
                showLabels = it.gridLabels,
                showList = it.gridList,
                showListIcons = it.gridListIcons,
                iconSize = it.gridIconSize.coerceIn(24, 80),
                columnCount = it.gridColumnCount.coerceIn(3, 12),
                horizontalSpacing = it.gridHorizontalSpacing.coerceIn(0, 20),
                verticalSpacing = it.gridVerticalSpacing.coerceIn(0, 20),
                labelTextSize = it.gridLabelTextSize.coerceIn(10, 18),
                labelMaxLines = it.gridLabelMaxLines.coerceIn(1, 3),
                labelWeight = it.gridLabelWeight,
            )
        }

    fun setGridColumnCount(columnCount: Int) {
        launcherDataStore.update {
            it.copy(gridColumnCount = columnCount)
        }
    }

    fun setGridIconSize(iconSize: Int) {
        launcherDataStore.update {
            it.copy(gridIconSize = iconSize)
        }
    }

    fun setGridShowLabels(showLabels: Boolean) {
        launcherDataStore.update {
            it.copy(gridLabels = showLabels)
        }
    }

    fun setGridShowList(showList: Boolean) {
        launcherDataStore.update {
            it.copy(gridList = showList)
        }
    }

    fun setGridShowListIcons(showIcons: Boolean) {
        launcherDataStore.update {
            it.copy(gridListIcons = showIcons)
        }
    }

    fun setGridHorizontalSpacing(spacing: Int) {
        launcherDataStore.update {
            it.copy(gridHorizontalSpacing = spacing.coerceIn(0, 20))
        }
    }

    fun setGridVerticalSpacing(spacing: Int) {
        launcherDataStore.update {
            it.copy(gridVerticalSpacing = spacing.coerceIn(0, 20))
        }
    }

    fun setGridLabelTextSize(size: Int) {
        launcherDataStore.update {
            it.copy(gridLabelTextSize = size.coerceIn(10, 18))
        }
    }

    fun setGridLabelMaxLines(lines: Int) {
        launcherDataStore.update {
            it.copy(gridLabelMaxLines = lines.coerceIn(1, 3))
        }
    }

    fun setGridLabelWeight(weight: GridLabelWeight) {
        launcherDataStore.update {
            it.copy(gridLabelWeight = weight)
        }
    }

    fun resetGridSettings() {
        launcherDataStore.update {
            it.copy(
                gridColumnCount = 5,
                gridIconSize = 48,
                gridLabels = true,
                gridList = false,
                gridListIcons = true,
                gridHorizontalSpacing = 4,
                gridVerticalSpacing = 4,
                gridLabelTextSize = 12,
                gridLabelMaxLines = 1,
                gridLabelWeight = GridLabelWeight.Normal,
            )
        }
    }

    val cardStyle
        get() = launcherDataStore.data.map {
            CardStyle(
                opacity = it.surfacesOpacity.coerceIn(0.2f, 1f),
                borderWidth = it.surfacesBorderWidth.coerceIn(0, 4),
                elevationScale = it.surfacesElevationScale.coerceIn(0f, 2f),
                borderColor = it.surfacesBorderColor,
            )
        }

    fun setCardOpacity(opacity: Float) {
        launcherDataStore.update {
            it.copy(surfacesOpacity = opacity.coerceIn(0.2f, 1f))
        }
    }

    fun setCardBorderWidth(borderWidth: Int) {
        launcherDataStore.update {
            it.copy(surfacesBorderWidth = borderWidth.coerceIn(0, 4))
        }
    }

    fun setCardElevationScale(scale: Float) {
        launcherDataStore.update { it.copy(surfacesElevationScale = scale.coerceIn(0f, 2f)) }
    }

    fun setCardBorderColor(color: SurfaceBorderColor) {
        launcherDataStore.update { it.copy(surfacesBorderColor = color) }
    }

    val dimWallpaper
        get() = launcherDataStore.data.map {
            it.wallpaperDim
        }

    fun setDimWallpaper(dimWallpaper: Boolean) {
        launcherDataStore.update {
            it.copy(wallpaperDim = dimWallpaper)
        }
    }

    val blurWallpaper
        get() = launcherDataStore.data.map {
            it.wallpaperBlur
        }.distinctUntilChanged()

    fun setBlurWallpaper(blurWallpaper: Boolean) {
        launcherDataStore.update {
            it.copy(wallpaperBlur = blurWallpaper)
        }
    }

    val wallpaperBlurRadius
        get() = launcherDataStore.data.map {
            it.wallpaperBlurRadius
        }.distinctUntilChanged()

    fun setWallpaperBlurRadius(wallpaperBlurRadius: Int) {
        launcherDataStore.update {
            it.copy(wallpaperBlurRadius = wallpaperBlurRadius)
        }
    }

    val colorScheme
        get() = launcherDataStore.data.map {
            it.uiColorScheme
        }.distinctUntilChanged()

    val compatModeColors
        get() = launcherDataStore.data.map {
            it.uiCompatModeColors
        }.distinctUntilChanged()

    fun setCompatModeColors(enabled: Boolean) {
        launcherDataStore.update {
            it.copy(uiCompatModeColors = enabled)
        }
    }

    val wallpaperColorSource
        get() = launcherDataStore.data.map {
            it.wallpaperColorSource
        }.distinctUntilChanged()

    val highContrastColors
        get() = launcherDataStore.data.map {
            it.uiHighContrastColors
        }.distinctUntilChanged()

    fun setHighContrastColors(enabled: Boolean) {
        launcherDataStore.update {
            it.copy(uiHighContrastColors = enabled)
        }
    }

    fun setWallpaperColorSource(source: WallpaperColorSource) {
        launcherDataStore.update {
            it.copy(wallpaperColorSource = source)
        }
    }

    val statusBarColor
        get() = launcherDataStore.data.map {
            it.systemBarsStatusColors
        }.distinctUntilChanged()

    val hideStatusBar
        get() = launcherDataStore.data.map {
            it.systemBarsHideStatus
        }.distinctUntilChanged()

    val hideNavigationBar
        get() = launcherDataStore.data.map {
            it.systemBarsHideNav
        }.distinctUntilChanged()

    fun setHideStatusBar(hideStatusBar: Boolean) {
        launcherDataStore.update {
            it.copy(systemBarsHideStatus = hideStatusBar)
        }
    }

    fun setHideNavigationBar(hideNavigationBar: Boolean) {
        launcherDataStore.update {
            it.copy(systemBarsHideNav = hideNavigationBar)
        }
    }

    val navigationBarColor
        get() = launcherDataStore.data.map {
            it.systemBarsNavColors
        }.distinctUntilChanged()

    fun setStatusBarColor(statusBarColor: SystemBarColors) {
        launcherDataStore.update {
            it.copy(systemBarsStatusColors = statusBarColor)
        }
    }

    fun setNavigationBarColor(navigationBarColor: SystemBarColors) {
        launcherDataStore.update {
            it.copy(systemBarsNavColors = navigationBarColor)
        }
    }

    val motionSettings
        get() = launcherDataStore.data.map {
            MotionSettings(
                style = it.launcherAnimationStyle,
                speed = it.launcherAnimationSpeed.coerceIn(0.5f, 2f),
                reduceMotion = it.launcherReduceMotion,
                haptics = it.launcherAnimationHaptics,
            )
        }.distinctUntilChanged()

    fun setLauncherAnimationStyle(style: LauncherAnimationStyle) {
        launcherDataStore.update { it.copy(launcherAnimationStyle = style) }
    }

    fun setLauncherAnimationSpeed(speed: Float) {
        launcherDataStore.update { it.copy(launcherAnimationSpeed = speed.coerceIn(0.5f, 2f)) }
    }

    fun setLauncherReduceMotion(enabled: Boolean) {
        launcherDataStore.update { it.copy(launcherReduceMotion = enabled) }
    }

    fun setLauncherAnimationHaptics(enabled: Boolean) {
        launcherDataStore.update { it.copy(launcherAnimationHaptics = enabled) }
    }

    val chargingAnimation
        get() = launcherDataStore.data.map {
            it.animationsCharging
        }.distinctUntilChanged()

    fun setChargingAnimation(chargingAnimation: Boolean) {
        launcherDataStore.update {
            it.copy(animationsCharging = chargingAnimation)
        }
    }

    val clockFillScreen
        get() = launcherDataStore.data.map {
            it.homeScreenWidgets
        }.distinctUntilChanged()

    val searchBarStyle
        get() = launcherDataStore.data.map {
            it.searchBarStyle
        }.distinctUntilChanged()

    fun setSearchBarStyle(searchBarStyle: SearchBarStyle) {
        launcherDataStore.update {
            it.copy(searchBarStyle = searchBarStyle)
        }
    }

    val searchBarColor
        get() = launcherDataStore.data.map {
            it.searchBarColors
        }.distinctUntilChanged()

    fun setSearchBarColor(color: SearchBarColors) {
        launcherDataStore.update {
            it.copy(searchBarColors = color)
        }
    }

    val bottomSearchBar
        get() = launcherDataStore.data.map {
            it.searchBarBottom
        }.distinctUntilChanged()

    fun setBottomSearchBar(bottomSearchBar: Boolean) {
        launcherDataStore.update {
            it.copy(searchBarBottom = bottomSearchBar)
        }
    }

    val reverseSearchResults
        get() = launcherDataStore.data.map {
            it.searchResultsReversed
        }.distinctUntilChanged()

    fun setReverseSearchResults(reverseSearchResults: Boolean) {
        launcherDataStore.update {
            it.copy(searchResultsReversed = reverseSearchResults)
        }
    }

    val fixedSearchBar
        get() = launcherDataStore.data.map {
            it.searchBarFixed
        }.distinctUntilChanged()

    fun setFixedSearchBar(fixedSearchBar: Boolean) {
        launcherDataStore.update {
            it.copy(searchBarFixed = fixedSearchBar)
        }
    }

    val openKeyboardOnSearch
        get() = launcherDataStore.data.map {
            it.searchBarKeyboard
        }.distinctUntilChanged()


    val orientation
        get() = launcherDataStore.data.map {
            it.uiOrientation
        }.distinctUntilChanged()

    fun setOrientation(orientation: ScreenOrientation) {
        launcherDataStore.update {
            it.copy(uiOrientation = orientation)
        }
    }


    val colorsId
        get() = launcherDataStore.data.map {
            it.uiColorsId
        }.distinctUntilChanged()

    fun setColorsId(colorsId: UUID) {
        launcherDataStore.update {
            it.copy(uiColorsId = colorsId)
        }
    }

    val shapesId
        get() = launcherDataStore.data.map {
            it.uiShapesId
        }.distinctUntilChanged()

    fun setShapesId(shapesId: UUID) {
        launcherDataStore.update {
            it.copy(uiShapesId = shapesId)
        }
    }

    val transparenciesId
        get() = launcherDataStore.data.map {
            it.uiTransparenciesId
        }.distinctUntilChanged()

    fun setTransparenciesId(transparenciesId: UUID) {
        launcherDataStore.update {
            it.copy(uiTransparenciesId = transparenciesId)
        }
    }

    val typographyId
        get() = launcherDataStore.data.map {
            it.uiTypographyId
        }.distinctUntilChanged()

    fun setTypographyId(typographyId: UUID) {
        launcherDataStore.update {
            it.copy(uiTypographyId = typographyId)
        }
    }

    fun setColorScheme(colorScheme: ColorScheme) {
        launcherDataStore.update {
            it.copy(uiColorScheme = colorScheme)
        }
    }

    val dock
        get() = launcherDataStore.data.map {
            it.homeScreenDock
        }.distinctUntilChanged()

    fun setDock(dock: Boolean) {
        launcherDataStore.update {
            it.copy(homeScreenDock = dock)
        }
    }

    val dockRows
        get() = launcherDataStore.data.map {
            it.homeScreenDockRows
        }.distinctUntilChanged()

    fun setDockRows(rows: Int) {
        launcherDataStore.update {
            it.copy(homeScreenDockRows = rows.coerceIn(1, 4))
        }
    }

    val dockSettings
        get() = launcherDataStore.data.map { settings ->
            DockSettings(
                columnCount = (settings.homeScreenDockColumnCount ?: settings.gridColumnCount).coerceIn(3, 12),
                iconSize = (settings.homeScreenDockIconSize ?: settings.gridIconSize).coerceIn(24, 80),
                showLabels = settings.homeScreenDockLabels,
                horizontalSpacing = (settings.homeScreenDockHorizontalSpacing ?: settings.gridHorizontalSpacing).coerceIn(0, 20),
                verticalSpacing = (settings.homeScreenDockVerticalSpacing ?: settings.gridVerticalSpacing).coerceIn(0, 20),
            )
        }.distinctUntilChanged()

    fun setDockColumnCount(columns: Int) {
        launcherDataStore.update { it.copy(homeScreenDockColumnCount = columns.coerceIn(3, 12)) }
    }

    fun setDockIconSize(size: Int) {
        launcherDataStore.update { it.copy(homeScreenDockIconSize = size.coerceIn(24, 80)) }
    }

    fun setDockLabels(showLabels: Boolean) {
        launcherDataStore.update { it.copy(homeScreenDockLabels = showLabels) }
    }

    fun setDockHorizontalSpacing(spacing: Int) {
        launcherDataStore.update { it.copy(homeScreenDockHorizontalSpacing = spacing.coerceIn(0, 20)) }
    }

    fun setDockVerticalSpacing(spacing: Int) {
        launcherDataStore.update { it.copy(homeScreenDockVerticalSpacing = spacing.coerceIn(0, 20)) }
    }

    fun resetDockSettings() {
        launcherDataStore.update {
            it.copy(
                homeScreenDockColumnCount = null,
                homeScreenDockIconSize = null,
                homeScreenDockHorizontalSpacing = null,
                homeScreenDockVerticalSpacing = null,
                homeScreenDockLabels = false,
            )
        }
    }

    val homeScreenWidgets
        get() = launcherDataStore.data.map {
            it.homeScreenWidgets
        }.distinctUntilChanged()

    fun setHomeScreenWidgets(widgets: Boolean) {
        launcherDataStore.update {
            it.copy(homeScreenWidgets = widgets)
        }
    }

    val widgetEditButton
        get() = launcherDataStore.data.map {
            it.widgetsEditButton
        }.distinctUntilChanged()

    fun setWidgetEditButton(editButton: Boolean) {
        launcherDataStore.update {
            it.copy(widgetsEditButton = editButton)
        }
    }
}
