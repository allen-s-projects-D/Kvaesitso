package io.github.allen_s_projects_d.milauncher.ui

import io.github.allen_s_projects_d.milauncher.preferences.GestureAction
import io.github.allen_s_projects_d.milauncher.preferences.WidgetScreenTarget
import io.github.allen_s_projects_d.milauncher.ui.launcher.widgets.moveItem
import io.github.allen_s_projects_d.milauncher.ui.settings.gestures.GesturePreset
import io.github.allen_s_projects_d.milauncher.ui.settings.gestures.createGesturePreset
import io.github.allen_s_projects_d.milauncher.ui.settings.gestures.presetWidgetTarget
import org.junit.Assert.assertEquals
import org.junit.Assert.assertSame
import org.junit.Test

class CustomizationAccessibilityTest {

    @Test
    fun widgetMoveMovesItemsInBothDirections() {
        val original = listOf("clock", "weather", "notes")
        assertEquals(listOf("weather", "clock", "notes"), moveItem(original, 1, 0))
        assertEquals(listOf("clock", "notes", "weather"), moveItem(original, 1, 2))
    }

    @Test
    fun widgetMoveIgnoresInvalidOrUnchangedPositions() {
        val original = listOf("clock", "weather")
        assertSame(original, moveItem(original, -1, 0))
        assertSame(original, moveItem(original, 0, 2))
        assertSame(original, moveItem(original, 1, 1))
    }

    @Test
    fun presetUsesTheFirstSeparateWidgetPageWhenWidgetsAreOnHomeScreen() {
        assertEquals(WidgetScreenTarget.Widgets1, presetWidgetTarget(false))
        assertEquals(WidgetScreenTarget.Widgets2, presetWidgetTarget(true))
    }

    @Test
    fun balancedPresetUsesCurrentWidgetPageAndSearchActions() {
        val preset = createGesturePreset(GesturePreset.Balanced, WidgetScreenTarget.Widgets2)
        assertEquals(GestureAction.Widgets(WidgetScreenTarget.Widgets2), preset.swipeUp)
        assertEquals(GestureAction.Search, preset.swipeDown)
        assertEquals(GestureAction.Search, preset.doubleTap)
        assertEquals(GestureAction.NoAction, preset.homeButton)
    }

    @Test
    fun navigationPresetMapsDirectionalGesturesToSystemNavigation() {
        val preset = createGesturePreset(GesturePreset.Navigation, WidgetScreenTarget.Widgets1)
        assertEquals(GestureAction.Notifications, preset.swipeLeft)
        assertEquals(GestureAction.QuickSettings, preset.swipeRight)
        assertEquals(GestureAction.Widgets(WidgetScreenTarget.Widgets1), preset.swipeUp)
        assertEquals(GestureAction.LauncherSettings, preset.longPress)
    }

    @Test
    fun productivityPresetProvidesQuickAccessWithoutAccessibilityOnlyActions() {
        val preset = createGesturePreset(GesturePreset.Productivity, WidgetScreenTarget.Default)
        assertEquals(GestureAction.Notifications, preset.swipeDown)
        assertEquals(GestureAction.QuickSettings, preset.swipeLeft)
        assertEquals(GestureAction.Search, preset.swipeRight)
        assertEquals(GestureAction.LauncherSettings, preset.doubleTap)
        assertEquals(GestureAction.NoAction, preset.longPress)
    }

    @Test
    fun widgetMovesPreserveEveryItemAndTheirRelativeOrder() {
        val original = listOf("clock", "weather", "notes", "favorites", "music")
        val moved = moveItem(original, 0, 3)

        assertEquals(listOf("weather", "notes", "favorites", "clock", "music"), moved)
        assertEquals(original.size, moved.size)
        assertEquals(original.toSet(), moved.toSet())
    }

    @Test
    fun everyGesturePresetKeepsTheSelectedWidgetDestination() {
        val target = WidgetScreenTarget.Widgets3

        for (preset in GesturePreset.values()) {
            val settings = createGesturePreset(preset, target)
            assertEquals(GestureAction.Widgets(target), settings.swipeUp)
        }
    }
}
