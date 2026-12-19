package io.github.allen_s_projects_d.milauncher.ui.launcher.sheets

import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.ViewModel
import io.github.allen_s_projects_d.milauncher.permissions.PermissionGroup
import io.github.allen_s_projects_d.milauncher.permissions.PermissionsManager
import io.github.allen_s_projects_d.milauncher.preferences.GestureAction
import io.github.allen_s_projects_d.milauncher.preferences.ui.GestureSettings
import io.github.allen_s_projects_d.milauncher.ui.launcher.scaffold.Gesture
import org.koin.core.component.KoinComponent
import org.koin.core.component.inject

class FailedGestureSheetVM : ViewModel(), KoinComponent {
    private val permissionsManager: PermissionsManager by inject()
    private val gestureSettings: GestureSettings by inject()

    fun requestPermission(context: AppCompatActivity) {
        permissionsManager.requestPermission(context, PermissionGroup.Accessibility)
    }

    fun disableGesture(gesture: Gesture) {
        when(gesture) {
            Gesture.DoubleTap -> gestureSettings.setDoubleTap(GestureAction.NoAction)
            Gesture.LongPress -> gestureSettings.setLongPress(GestureAction.NoAction)
            Gesture.SwipeDown -> gestureSettings.setSwipeDown(GestureAction.NoAction)
            Gesture.SwipeLeft -> gestureSettings.setSwipeLeft(GestureAction.NoAction)
            Gesture.SwipeRight -> gestureSettings.setSwipeRight(GestureAction.NoAction)
            //Gesture.HomeButton -> gestureSettings.setHomeButton(GestureAction.NoAction)
            else -> {}
        }
    }
}