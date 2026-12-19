package io.github.allen_s_projects_d.milauncher.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialExpressiveTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import io.github.allen_s_projects_d.milauncher.preferences.ui.UiSettings
import io.github.allen_s_projects_d.milauncher.themes.ThemeRepository
import io.github.allen_s_projects_d.milauncher.ui.locals.LocalDarkTheme
import io.github.allen_s_projects_d.milauncher.ui.theme.colorscheme.darkColorSchemeOf
import io.github.allen_s_projects_d.milauncher.ui.theme.colorscheme.lightColorSchemeOf
import io.github.allen_s_projects_d.milauncher.ui.theme.colorscheme.withEnhancedContrast
import io.github.allen_s_projects_d.milauncher.ui.theme.shapes.shapesOf
import io.github.allen_s_projects_d.milauncher.ui.theme.transparency.LocalTransparencyScheme
import io.github.allen_s_projects_d.milauncher.ui.theme.transparency.transparencySchemeOf
import io.github.allen_s_projects_d.milauncher.ui.theme.typography.typographyOf
import kotlinx.coroutines.flow.flatMapLatest
import org.koin.compose.koinInject
import io.github.allen_s_projects_d.milauncher.preferences.ColorScheme as ColorSchemePref


@Composable
fun LauncherTheme(
    content: @Composable () -> Unit
) {
    val uiSettings: UiSettings = koinInject()
    val themeRepository: ThemeRepository = koinInject()

    val themeColors by remember {
        uiSettings.colorsId.flatMapLatest {
            themeRepository.colors.getOrDefault(it)
        }
    }.collectAsState(null)

    val themeShapes by remember {
        uiSettings.shapesId.flatMapLatest {
            themeRepository.shapes.getOrDefault(it)
        }
    }.collectAsState(null)

    val themeTypography by remember {
        uiSettings.typographyId.flatMapLatest {
            themeRepository.typographies.getOrDefault(it)
        }
    }.collectAsState(null)

    val themeTransparencies by remember {
        uiSettings.transparenciesId.flatMapLatest {
            themeRepository.transparencies.getOrDefault(it)
        }
    }.collectAsState(null)

    val colorSchemePref by remember { uiSettings.colorScheme }.collectAsState(
        ColorSchemePref.System
    )
    val highContrastColors by remember { uiSettings.highContrastColors }.collectAsState(false)
    val darkTheme =
        colorSchemePref == ColorSchemePref.Dark || colorSchemePref == ColorSchemePref.System && isSystemInDarkTheme()

    if (themeColors == null || themeShapes == null || themeTransparencies == null || themeTypography == null) {
        return
    }

    val baseColorScheme = if (darkTheme) {
        darkColorSchemeOf(themeColors!!)
    } else {
        lightColorSchemeOf(themeColors!!)
    }
    val colorScheme = if (highContrastColors) {
        baseColorScheme.withEnhancedContrast()
    } else {
        baseColorScheme
    }

    val shapes = shapesOf(themeShapes!!)
    val typography = typographyOf(themeTypography!!)

    val transparencyScheme = transparencySchemeOf(themeTransparencies!!)


    CompositionLocalProvider(
        LocalDarkTheme provides darkTheme,
        LocalTransparencyScheme provides transparencyScheme,
    ) {
        MaterialExpressiveTheme(
            colorScheme = colorScheme,
            typography = typography,
            shapes = shapes,
            content = content
        )
    }
}

