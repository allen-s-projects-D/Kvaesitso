package io.github.allen_s_projects_d.milauncher.ui.theme.colorscheme

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class HighContrastColorsTest {

    @Test
    fun blackAndWhiteHaveMaximumContrast() {
        assertEquals(21f, contrastRatio(Color.Black, Color.White), 0.001f)
    }

    @Test
    fun compliantForegroundIsNotChanged() {
        val foreground = Color(0xFF202020)
        assertEquals(foreground, ensureContrast(foreground, Color.White))
    }

    @Test
    fun lowContrastForegroundIsAdjustedToTheRequestedRatio() {
        val adjusted = ensureContrast(Color(0xFF888888), Color.White)
        assertTrue(contrastRatio(adjusted, Color.White) >= 7f)
    }

    @Test
    fun adjustmentChoosesTheHigherContrastDirection() {
        val onDark = ensureContrast(Color(0xFF777777), Color(0xFF101010))
        assertTrue(onDark.luminance() > Color(0xFF777777).luminance())
        assertTrue(contrastRatio(onDark, Color(0xFF101010)) >= 7f)
    }

    @Test
    fun impossibleTargetUsesTheBestAvailableEndpoint() {
        val background = Color(0xFF777777)
        val adjusted = ensureContrast(Color(0xFF777777), background, minimumRatio = 7f)
        val best = maxOf(
            contrastRatio(Color.Black, background),
            contrastRatio(Color.White, background),
        )
        assertEquals(best, contrastRatio(adjusted, background), 0.001f)
    }
}
