package io.github.allen_s_projects_d.milauncher.ui.component

import androidx.compose.foundation.BorderStroke
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import io.github.allen_s_projects_d.milauncher.preferences.SurfaceBorderColor
import io.github.allen_s_projects_d.milauncher.ui.locals.LocalCardStyle
import io.github.allen_s_projects_d.milauncher.ui.theme.transparency.transparency

@Composable
fun LauncherCard(
    modifier: Modifier = Modifier,
    elevation: Dp = 2.dp,
    backgroundOpacity: Float = MaterialTheme.transparency.surface,
    shape: Shape = MaterialTheme.shapes.medium,
    color: Color = MaterialTheme.colorScheme.surface.copy(
        alpha = backgroundOpacity.coerceIn(
            0f,
            1f
        )
    ),
    content: @Composable () -> Unit = {}
) {
    val cardStyle = LocalCardStyle.current
    val effectiveColor = color.copy(
        alpha = (color.alpha * cardStyle.opacity).coerceIn(0f, 1f)
    )
    val borderColor = when (cardStyle.borderColor) {
        SurfaceBorderColor.Outline -> MaterialTheme.colorScheme.outlineVariant
        SurfaceBorderColor.Primary -> MaterialTheme.colorScheme.primary
        SurfaceBorderColor.Secondary -> MaterialTheme.colorScheme.secondary
        SurfaceBorderColor.Tertiary -> MaterialTheme.colorScheme.tertiary
    }
    val cardBorder = cardStyle.borderWidth
        .takeIf { it > 0 }
        ?.let {
            BorderStroke(it.dp, borderColor.copy(alpha = cardStyle.opacity.coerceIn(0f, 1f)))
        }
    val effectiveElevation = elevation * cardStyle.elevationScale

    Surface(
        modifier = modifier,
        shape = shape,
        content = content,
        contentColor = MaterialTheme.colorScheme.onSurface,
        color = effectiveColor,
        border = cardBorder,
        shadowElevation = if (effectiveColor.alpha >= 0.999f) effectiveElevation else 0.dp,
        tonalElevation = effectiveElevation,
    )
}