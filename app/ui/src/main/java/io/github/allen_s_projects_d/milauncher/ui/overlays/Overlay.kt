package io.github.allen_s_projects_d.milauncher.ui.overlays

import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect

@Composable
fun Overlay(
    zIndex: Float = LocalZIndex.current + 1f,
    overlay: @Composable () -> Unit
) {
    val overlayManager = LocalOverlayManager.current
    DisposableEffect(Unit) {
        overlayManager.addOverlay(overlay, zIndex)
        onDispose {
            overlayManager.removeOverlay(overlay)
        }
    }
}