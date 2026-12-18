package de.mm20.launcher2

import androidx.compose.ui.test.assertTextEquals
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import androidx.test.ext.junit.runners.AndroidJUnit4
import de.mm20.launcher2.ui.launcher.LauncherActivity
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class LauncherSearchUiTest {

    @get:Rule
    val composeRule = createAndroidComposeRule<LauncherActivity>()

    @Test
    fun operatorQueryCanBeEnteredAndReturnsAnInstalledApplication() {
        // The launcher contains perpetual animations. Keep the Compose test clock deterministic
        // so Espresso does not wait forever for an animation that is designed never to finish.
        composeRule.mainClock.autoAdvance = false
        composeRule.mainClock.advanceTimeBy(1_000)

        val searchField = composeRule.onNodeWithContentDescription("Search")
        searchField.assertExists()
        searchField.performClick()
        searchField.performTextInput("app:settings")
        searchField.assertTextEquals("app:settings")

        composeRule.waitUntil(timeoutMillis = 15_000) {
            composeRule.onAllNodesWithText("Settings").fetchSemanticsNodes().isNotEmpty()
        }

        assertTrue(
            "The search result should expose Settings",
            composeRule.onAllNodesWithText("Settings").fetchSemanticsNodes().isNotEmpty(),
        )
    }
}
