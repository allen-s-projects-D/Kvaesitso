package io.github.allen_s_projects_d.milauncher

import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasScrollToIndexAction
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performScrollToIndex
import androidx.test.ext.junit.runners.AndroidJUnit4
import io.github.allen_s_projects_d.milauncher.ui.R
import io.github.allen_s_projects_d.milauncher.ui.settings.SettingsActivity
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class SettingsCustomizationUiTest {

    @get:Rule
    val composeRule = createAndroidComposeRule<SettingsActivity>()

    @Test
    fun themeModeAndHighContrastCanBeChangedThroughSettings() {
        val context = composeRule.activity

        composeRule.onNodeWithText(context.getString(R.string.preference_screen_appearance))
            .performClick()

        composeRule.onNodeWithText(context.getString(R.string.preference_theme))
            .performClick()
        composeRule.onNodeWithText(context.getString(R.string.preference_theme_dark))
            .performClick()

        val highContrastTitle = context.getString(R.string.preference_high_contrast_colors)
        composeRule.onNode(hasScrollToIndexAction()).performScrollToIndex(4)
        composeRule.onNodeWithText(highContrastTitle)
            .performScrollTo()
            .assertIsDisplayed()
            .performClick()
        composeRule.onNodeWithText(highContrastTitle).assertIsDisplayed()
    }

    @Test
    fun gridAppearanceControlsAreAvailable() {
        val context = composeRule.activity
        composeRule.onNodeWithText(context.getString(R.string.preference_screen_icons))
            .performClick()

        listOf(
            R.string.preference_grid_horizontal_spacing,
            R.string.preference_grid_vertical_spacing,
            R.string.preference_grid_label_size,
            R.string.preference_grid_label_lines,
            R.string.preference_grid_label_weight,
        ).forEach { resource ->
            composeRule.onNodeWithText(context.getString(resource))
                .performScrollTo()
                .assertIsDisplayed()
        }
    }

    @Test
    fun screenOrientationOffersDevicePortraitAndLandscapeModes() {
        val context = composeRule.activity
        composeRule.onNodeWithText(context.getString(R.string.preference_screen_homescreen))
            .performClick()
        composeRule.onNodeWithText(context.getString(R.string.preference_screen_orientation))
            .performScrollTo()
            .performClick()

        composeRule.onAllNodesWithText(context.getString(R.string.preference_orientation_follow_device))
            .assertCountEquals(2)
        composeRule.onAllNodesWithText(context.getString(R.string.preference_orientation_portrait))
            .assertCountEquals(1)
        composeRule.onAllNodesWithText(context.getString(R.string.preference_orientation_landscape))
            .assertCountEquals(1)
    }

    @Test
    fun surfaceOpacityAndBorderControlsAreAvailable() {
        val context = composeRule.activity
        composeRule.onNodeWithText(context.getString(R.string.preference_screen_appearance))
            .performClick()

        composeRule.onNodeWithText(context.getString(R.string.preference_surface_opacity))
            .performScrollTo()
            .assertIsDisplayed()
        composeRule.onNodeWithText(context.getString(R.string.preference_surface_border))
            .performScrollTo()
            .assertIsDisplayed()
        composeRule.onNodeWithText(context.getString(R.string.preference_surface_elevation))
            .performScrollTo()
            .assertIsDisplayed()
        composeRule.onNodeWithText(context.getString(R.string.preference_surface_border_color))
            .performScrollTo()
            .assertIsDisplayed()
    }

    @Test
    fun launcherMotionControlsAreAvailable() {
        val context = composeRule.activity
        composeRule.onNodeWithText(context.getString(R.string.preference_screen_homescreen))
            .performClick()
        composeRule.onNode(hasScrollToIndexAction()).performScrollToIndex(4)

        listOf(
            R.string.preference_launcher_animation_style,
            R.string.preference_launcher_animation_speed,
            R.string.preference_launcher_reduce_motion,
            R.string.preference_launcher_animation_haptics,
        ).forEach { resource ->
            composeRule.onNodeWithText(context.getString(resource))
                .performScrollTo()
                .assertIsDisplayed()
        }
    }

    @Test
    fun dockOffersIndependentGridLayoutControls() {
        val context = composeRule.activity
        composeRule.onNodeWithText(context.getString(R.string.preference_screen_homescreen))
            .performClick()
        composeRule.onNodeWithText(context.getString(R.string.preference_clockwidget_favorites_part))
            .performScrollTo()
            .performClick()

        listOf(
            R.string.preference_clockwidget_dock_columns,
            R.string.preference_clockwidget_dock_icon_size,
            R.string.preference_clockwidget_dock_horizontal_spacing,
            R.string.preference_clockwidget_dock_vertical_spacing,
            R.string.preference_clockwidget_dock_labels,
            R.string.preference_clockwidget_dock_reset,
        ).forEach { resource ->
            composeRule.onNodeWithText(context.getString(resource))
                .performScrollTo()
                .assertIsDisplayed()
        }
    }

    @Test
    fun gesturePresetCanBeAppliedFromTheSettingsInterface() {
        val context = composeRule.activity

        composeRule.onNodeWithText(context.getString(R.string.preference_screen_gestures))
            .performClick()
        composeRule.onNodeWithText(context.getString(R.string.gesture_presets_title))
            .performClick()
        composeRule.onNodeWithText(context.getString(R.string.gesture_preset_navigation))
            .performClick()

        val swipeLeftTitle = context.getString(R.string.preference_gesture_swipe_left)
        val notificationsLabel = context.getString(R.string.gesture_action_notifications)
        composeRule.onNodeWithText(swipeLeftTitle)
            .performScrollTo()
            .assertIsDisplayed()

        composeRule.waitUntil(timeoutMillis = 5_000) {
            composeRule.onAllNodesWithText(notificationsLabel)
                .fetchSemanticsNodes()
                .isNotEmpty()
        }
        composeRule.onNodeWithText(notificationsLabel).assertIsDisplayed()
    }
}
