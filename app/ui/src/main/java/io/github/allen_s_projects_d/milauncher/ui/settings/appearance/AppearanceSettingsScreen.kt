package io.github.allen_s_projects_d.milauncher.ui.settings.appearance

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation3.runtime.NavKey
import io.github.allen_s_projects_d.milauncher.ktx.isAtLeastApiLevel
import io.github.allen_s_projects_d.milauncher.preferences.ColorScheme
import io.github.allen_s_projects_d.milauncher.preferences.WallpaperColorSource
import io.github.allen_s_projects_d.milauncher.preferences.SurfaceBorderColor
import io.github.allen_s_projects_d.milauncher.ui.R
import io.github.allen_s_projects_d.milauncher.ui.component.preferences.ListPreference
import io.github.allen_s_projects_d.milauncher.ui.component.preferences.Preference
import io.github.allen_s_projects_d.milauncher.ui.component.preferences.PreferenceCategory
import io.github.allen_s_projects_d.milauncher.ui.component.preferences.PreferenceScreen
import io.github.allen_s_projects_d.milauncher.ui.component.preferences.SliderPreference
import io.github.allen_s_projects_d.milauncher.ui.component.preferences.SwitchPreference
import io.github.allen_s_projects_d.milauncher.ui.locals.LocalBackStack
import io.github.allen_s_projects_d.milauncher.ui.locals.LocalBackStack
import io.github.allen_s_projects_d.milauncher.ui.settings.colorscheme.ColorSchemesSettingsRoute
import io.github.allen_s_projects_d.milauncher.ui.settings.shapes.ShapeSchemesSettingsRoute
import io.github.allen_s_projects_d.milauncher.ui.settings.transparencies.TransparencySchemesSettingsRoute
import io.github.allen_s_projects_d.milauncher.ui.settings.typography.TypographiesSettingsRoute
import kotlinx.serialization.Serializable

@Serializable
data object AppearanceSettingsRoute: NavKey

@Composable
fun AppearanceSettingsScreen() {
    val viewModel: AppearanceSettingsScreenVM = viewModel()
    val backStack = LocalBackStack.current
    val colorThemeName by viewModel.colorThemeName.collectAsStateWithLifecycle(null)
    val typographyThemeName by viewModel.typographyThemeName.collectAsStateWithLifecycle(null)
    val shapeThemeName by viewModel.shapeThemeName.collectAsStateWithLifecycle(null)
    val transparencyThemeName by viewModel.transparencyThemeName.collectAsStateWithLifecycle(null)
    val compatModeColors by viewModel.compatModeColors.collectAsState()
    val wallpaperColorSource by viewModel.wallpaperColorSource.collectAsStateWithLifecycle()
    val highContrastColors by viewModel.highContrastColors.collectAsStateWithLifecycle(false)
    val cardStyle by viewModel.cardStyle.collectAsStateWithLifecycle()

    val importLauncher = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) {
        if (it == null) {
            return@rememberLauncherForActivityResult
        }
        backStack.add(ImportThemeSettingsRoute(it))
    }

    PreferenceScreen(title = stringResource(id = R.string.preference_screen_appearance)) {
        item {
            PreferenceCategory {
                val theme by viewModel.colorScheme.collectAsState()
                ListPreference(
                    title = stringResource(id = R.string.preference_theme),
                    items = listOf(
                        stringResource(id = R.string.preference_theme_system) to ColorScheme.System,
                        stringResource(id = R.string.preference_theme_light) to ColorScheme.Light,
                        stringResource(id = R.string.preference_theme_dark) to ColorScheme.Dark,
                    ),
                    value = theme,
                    onValueChanged = { newValue ->
                        if (newValue == null) return@ListPreference
                        viewModel.setColorScheme(newValue)
                    }
                )
            }
        }
        item {
            PreferenceCategory(title = stringResource(R.string.preference_category_surfaces)) {
                SliderPreference(
                    title = stringResource(R.string.preference_surface_opacity),
                    value = cardStyle.opacity,
                    min = 0.2f,
                    max = 1f,
                    step = 0.05f,
                    onValueChanged = viewModel::setCardOpacity,
                )
                SliderPreference(
                    title = stringResource(R.string.preference_surface_border),
                    value = cardStyle.borderWidth,
                    min = 0,
                    max = 4,
                    step = 1,
                    onValueChanged = viewModel::setCardBorderWidth,
                )
                SliderPreference(
                    title = stringResource(R.string.preference_surface_elevation),
                    value = cardStyle.elevationScale,
                    min = 0f,
                    max = 2f,
                    step = 0.1f,
                    onValueChanged = viewModel::setCardElevationScale,
                )
                ListPreference(
                    title = stringResource(R.string.preference_surface_border_color),
                    items = listOf(
                        stringResource(R.string.preference_surface_border_outline) to SurfaceBorderColor.Outline,
                        stringResource(R.string.preference_surface_border_primary) to SurfaceBorderColor.Primary,
                        stringResource(R.string.preference_surface_border_secondary) to SurfaceBorderColor.Secondary,
                        stringResource(R.string.preference_surface_border_tertiary) to SurfaceBorderColor.Tertiary,
                    ),
                    value = cardStyle.borderColor,
                    onValueChanged = { it?.let(viewModel::setCardBorderColor) },
                )
            }
        }
        item {
            PreferenceCategory {
                Preference(
                    title = stringResource(id = R.string.preference_screen_colors),
                    summary = colorThemeName,
                    onClick = {
                        backStack.add(ColorSchemesSettingsRoute)
                    },
                    icon = R.drawable.palette_24px,
                )
                Preference(
                    title = stringResource(id = R.string.preference_screen_typography),
                    summary = typographyThemeName,
                    onClick = {
                        backStack.add(TypographiesSettingsRoute)
                    },
                    icon = R.drawable.text_fields_24px,
                )
                Preference(
                    title = stringResource(id = R.string.preference_screen_shapes),
                    summary = shapeThemeName,
                    onClick = {
                        backStack.add(ShapeSchemesSettingsRoute)
                    },
                    icon = R.drawable.crop_square_24px,
                )
                Preference(
                    title = stringResource(id = R.string.preference_screen_transparencies),
                    summary = transparencyThemeName,
                    onClick = {
                        backStack.add(TransparencySchemesSettingsRoute)
                    },
                    icon = R.drawable.opacity_24px,
                )
            }
        }

        item {
            PreferenceCategory {
                Preference(
                    title = stringResource(R.string.theme_import_title),
                    icon = R.drawable.arrow_circle_down_24px,
                    onClick = {
                        importLauncher.launch(arrayOf("*/*"))
                    }
                )
                Preference(
                    title = stringResource(R.string.theme_export_title),
                    icon = R.drawable.arrow_circle_up_24px,
                    onClick = {
                        backStack.add(ExportThemeSettingsRoute)
                    }
                )
            }
        }

        item {
            PreferenceCategory(stringResource(R.string.preference_category_advanced)) {
                if (isAtLeastApiLevel(31)) {
                    ListPreference(
                        title = stringResource(R.string.preference_mdy_color_source),
                        items = listOf(
                            stringResource(R.string.preference_mdy_color_source_system) to false,
                            stringResource(R.string.preference_mdy_color_source_wallpaper) to true,
                        ),
                        value = compatModeColors,
                        onValueChanged = {
                            viewModel.setCompatModeColors(it)
                        }
                    )
                }
                if (compatModeColors || !isAtLeastApiLevel(31)) {
                    ListPreference(
                        title = stringResource(R.string.preference_wallpaper_color_seed),
                        items = listOf(
                            stringResource(R.string.preference_wallpaper_color_primary) to WallpaperColorSource.Primary,
                            stringResource(R.string.preference_wallpaper_color_secondary) to WallpaperColorSource.Secondary,
                            stringResource(R.string.preference_wallpaper_color_tertiary) to WallpaperColorSource.Tertiary,
                            stringResource(R.string.preference_wallpaper_color_most_vibrant) to WallpaperColorSource.MostVibrant,
                        ),
                        value = wallpaperColorSource,
                        onValueChanged = { source ->
                            if (source != null) viewModel.setWallpaperColorSource(source)
                        }
                    )
                }
                SwitchPreference(
                    title = stringResource(R.string.preference_high_contrast_colors),
                    summary = stringResource(R.string.preference_high_contrast_colors_summary),
                    value = highContrastColors,
                    onValueChanged = viewModel::setHighContrastColors,
                )
            }
        }
    }
}