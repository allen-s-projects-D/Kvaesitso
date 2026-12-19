package io.github.allen_s_projects_d.milauncher.ui.theme.colorscheme

import androidx.compose.material3.ColorScheme
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.luminance

/**
 * Returns the WCAG contrast ratio for two opaque theme colors.
 */
internal fun contrastRatio(foreground: Color, background: Color): Float {
    val foregroundLuminance = foreground.luminance()
    val backgroundLuminance = background.luminance()
    val lighter = maxOf(foregroundLuminance, backgroundLuminance)
    val darker = minOf(foregroundLuminance, backgroundLuminance)
    return (lighter + 0.05f) / (darker + 0.05f)
}

/**
 * Moves a foreground color toward whichever neutral endpoint provides the strongest contrast.
 * When the requested ratio is achievable, binary search finds the smallest adjustment that
 * reaches it. Otherwise the highest-contrast endpoint is returned.
 */
internal fun ensureContrast(
    foreground: Color,
    background: Color,
    minimumRatio: Float = 7f,
): Color {
    require(minimumRatio >= 1f) { "minimumRatio must be at least 1" }
    if (contrastRatio(foreground, background) >= minimumRatio) return foreground

    val black = Color.Black
    val white = Color.White
    val endpoint = if (
        contrastRatio(black, background) >= contrastRatio(white, background)
    ) black else white

    var low = 0f
    var high = 1f
    repeat(24) {
        val midpoint = (low + high) / 2f
        val candidate = lerp(foreground, endpoint, midpoint)
        if (contrastRatio(candidate, background) >= minimumRatio) {
            high = midpoint
        } else {
            low = midpoint
        }
    }
    return lerp(foreground, endpoint, high)
}

/**
 * Strengthens text, icon, and outline contrast while preserving the selected theme surfaces.
 */
internal fun ColorScheme.withEnhancedContrast(): ColorScheme = copy(
    onPrimary = ensureContrast(onPrimary, primary),
    onPrimaryContainer = ensureContrast(onPrimaryContainer, primaryContainer),
    onSecondary = ensureContrast(onSecondary, secondary),
    onSecondaryContainer = ensureContrast(onSecondaryContainer, secondaryContainer),
    onTertiary = ensureContrast(onTertiary, tertiary),
    onTertiaryContainer = ensureContrast(onTertiaryContainer, tertiaryContainer),
    onError = ensureContrast(onError, error),
    onErrorContainer = ensureContrast(onErrorContainer, errorContainer),
    onBackground = ensureContrast(onBackground, background),
    onSurface = ensureContrast(onSurface, surface),
    onSurfaceVariant = ensureContrast(onSurfaceVariant, surfaceVariant),
    inverseOnSurface = ensureContrast(inverseOnSurface, inverseSurface),
    outline = ensureContrast(outline, surface, minimumRatio = 3f),
    outlineVariant = ensureContrast(outlineVariant, surface, minimumRatio = 3f),
)
