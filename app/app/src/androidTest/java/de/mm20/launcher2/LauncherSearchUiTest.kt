package de.mm20.launcher2

import androidx.compose.ui.test.assertTextEquals
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import androidx.test.ext.junit.runners.AndroidJUnit4
import de.mm20.launcher2.ui.launcher.LauncherActivity
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class LauncherSearchUiTest {

    @get:Rule
    val composeRule = createAndroidComposeRule<LauncherActivity>()

    @Test
    fun operatorQueryCanBeEnteredAndReturnsAnInstalledApplication() {
        // The launcher contains perpetual animations; freeze the Compose clock so the
        // idling resource does not wait for animations that are designed never to finish.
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

        composeRule.onNodeWithText("Settings").assertExists()
    }
}
