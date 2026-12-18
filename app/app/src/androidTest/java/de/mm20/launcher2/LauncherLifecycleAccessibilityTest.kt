package de.mm20.launcher2

import android.os.ParcelFileDescriptor
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.test.assertHasClickAction
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertTextEquals
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import de.mm20.launcher2.ui.launcher.LauncherActivity
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class LauncherLifecycleAccessibilityTest {

    @get:Rule
    val composeRule = createAndroidComposeRule<LauncherActivity>()

    @Test
    fun searchControlExposesAccessibleActionsAndSurvivesActivityRecreation() {
        composeRule.mainClock.autoAdvance = false
        composeRule.mainClock.advanceTimeBy(1_000)

        val search = composeRule.onNodeWithContentDescription("Search")
        search.assertIsDisplayed()
            .assertHasClickAction()
        assertTrue(
            "Search must expose a set-text accessibility action",
            search.fetchSemanticsNode().config.contains(SemanticsActions.SetText),
        )

        search.performClick()
        search.performTextInput("app:settings")
        search.assertTextEquals("app:settings")

        composeRule.activityRule.scenario.recreate()
        composeRule.waitForIdle()
        composeRule.onNodeWithContentDescription("Search").assertIsDisplayed()
    }

    @Test
    fun launcherRemainsUsableWithIncreasedSystemFontScale() {
        composeRule.mainClock.autoAdvance = false
        composeRule.mainClock.advanceTimeBy(1_000)

        val originalScale = runShell("settings get system font_scale")
            .takeIf { it.matches(Regex("""\d+(\.\d+)?""")) }
            ?: "1.0"

        try {
            runShell("settings put system font_scale 1.3")
            composeRule.activityRule.scenario.recreate()
            composeRule.waitForIdle()
            composeRule.mainClock.advanceTimeBy(1_000)

            var appliedScale = 0f
            composeRule.activityRule.scenario.onActivity {
                appliedScale = it.resources.configuration.fontScale
            }

            assertEquals(1.3f, appliedScale, 0.05f)
            composeRule.onNodeWithContentDescription("Search").assertIsDisplayed()
        } finally {
            runShell("settings put system font_scale $originalScale")
            composeRule.activityRule.scenario.recreate()
            composeRule.waitForIdle()
            composeRule.mainClock.advanceTimeBy(1_000)
        }
    }

    private fun runShell(command: String): String {
        val descriptor = InstrumentationRegistry.getInstrumentation()
            .uiAutomation
            .executeShellCommand(command)
        return ParcelFileDescriptor.AutoCloseInputStream(descriptor)
            .bufferedReader()
            .use { it.readText().trim() }
    }
}
