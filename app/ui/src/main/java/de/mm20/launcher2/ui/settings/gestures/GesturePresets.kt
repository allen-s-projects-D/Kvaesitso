package de.mm20.launcher2.ui.settings.gestures

import de.mm20.launcher2.preferences.GestureAction
import de.mm20.launcher2.preferences.WidgetScreenTarget
import de.mm20.launcher2.preferences.ui.GestureSettingsData

internal enum class GesturePreset {
    Balanced,
    Navigation,
    Productivity,
}

internal fun createGesturePreset(
    preset: GesturePreset,
    widgetTarget: WidgetScreenTarget,
): GestureSettingsData = when (preset) {
    GesturePreset.Balanced -> GestureSettingsData(
        swipeDown = GestureAction.Search,
        swipeLeft = GestureAction.NoAction,
        swipeRight = GestureAction.NoAction,
        swipeUp = GestureAction.Widgets(widgetTarget),
        doubleTap = GestureAction.Search,
        longPress = GestureAction.NoAction,
        homeButton = GestureAction.NoAction,
    )

    GesturePreset.Navigation -> GestureSettingsData(
        swipeDown = GestureAction.Search,
        swipeLeft = GestureAction.Notifications,
        swipeRight = GestureAction.QuickSettings,
        swipeUp = GestureAction.Widgets(widgetTarget),
        doubleTap = GestureAction.NoAction,
        longPress = GestureAction.LauncherSettings,
        homeButton = GestureAction.NoAction,
    )

    GesturePreset.Productivity -> GestureSettingsData(
        swipeDown = GestureAction.Notifications,
        swipeLeft = GestureAction.QuickSettings,
        swipeRight = GestureAction.Search,
        swipeUp = GestureAction.Widgets(widgetTarget),
        doubleTap = GestureAction.LauncherSettings,
        longPress = GestureAction.NoAction,
        homeButton = GestureAction.NoAction,
    )
}

/** Picks a page that is available as a separate destination in the current home layout. */
internal fun presetWidgetTarget(widgetsOnHomeScreen: Boolean): WidgetScreenTarget =
    if (widgetsOnHomeScreen) WidgetScreenTarget.Widgets2 else WidgetScreenTarget.Default
