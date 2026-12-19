package io.github.allen_s_projects_d.milauncher.ui.settings.appearance

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import io.github.allen_s_projects_d.milauncher.preferences.ColorScheme
import io.github.allen_s_projects_d.milauncher.preferences.WallpaperColorSource
import io.github.allen_s_projects_d.milauncher.preferences.SurfaceBorderColor
import io.github.allen_s_projects_d.milauncher.preferences.ui.CardStyle
import io.github.allen_s_projects_d.milauncher.preferences.ui.UiSettings
import io.github.allen_s_projects_d.milauncher.themes.ThemeRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import org.koin.core.component.KoinComponent
import org.koin.core.component.inject

class AppearanceSettingsScreenVM : ViewModel(), KoinComponent {
    private val uiSettings: UiSettings by inject()

    private val themeRepository: ThemeRepository by inject()

    val colorScheme = uiSettings.colorScheme
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(), null)

    fun setColorScheme(colorScheme: ColorScheme) {
        uiSettings.setColorScheme(colorScheme)
    }

    val colorThemeName = uiSettings.colorsId.flatMapLatest {
        themeRepository.colors.getOrDefault(it)
    }.map {
        it.name
    }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(), null)

    val shapeThemeName = uiSettings.shapesId.flatMapLatest {
        themeRepository.shapes.getOrDefault(it)
    }.map {
        it.name
    }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(), null)

    val typographyThemeName = uiSettings.typographyId.flatMapLatest {
        themeRepository.typographies.getOrDefault(it)
    }.map {
        it.name
    }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(), null)

    val transparencyThemeName = uiSettings.transparenciesId.flatMapLatest {
        themeRepository.transparencies.getOrDefault(it)
    }.map {
        it.name
    }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(), null)

    val compatModeColors = uiSettings.compatModeColors
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(), false)

    fun setCompatModeColors(enabled: Boolean) {
        uiSettings.setCompatModeColors(enabled)
    }

    val wallpaperColorSource = uiSettings.wallpaperColorSource
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(), WallpaperColorSource.Primary)

    fun setWallpaperColorSource(source: WallpaperColorSource) {
        uiSettings.setWallpaperColorSource(source)
    }

    val highContrastColors = uiSettings.highContrastColors
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(), false)

    fun setHighContrastColors(enabled: Boolean) {
        uiSettings.setHighContrastColors(enabled)
    }

    val cardStyle = uiSettings.cardStyle
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(), CardStyle())

    fun setCardOpacity(opacity: Float) {
        uiSettings.setCardOpacity(opacity)
    }

    fun setCardBorderWidth(borderWidth: Int) {
        uiSettings.setCardBorderWidth(borderWidth)
    }

    fun setCardElevationScale(scale: Float) {
        uiSettings.setCardElevationScale(scale)
    }

    fun setCardBorderColor(color: SurfaceBorderColor) {
        uiSettings.setCardBorderColor(color)
    }
}