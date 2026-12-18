package de.mm20.launcher2

import androidx.compose.ui.test.assertTextEquals
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import androidx.test.ext.junit.runners.AndroidJUnit4
import de.mm20.launcher2.ui.launcher.LauncherActivity
import de.mm20.launcher2.preferences.SearchBarStyle
import de.mm20.launcher2.preferences.ui.UiSettings
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withTimeout
import org.junit.Assert.assertTrue
import org.junit.After
import org.junit.Before
import org.koin.core.component.KoinComponent
import org.koin.core.component.inject
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class LauncherSearchUiTest {


    private val uiSettings: UiSettings by lazy {
        object : KoinComponent {
            val settings: UiSettings by inject()
        }.settings
    }

    private var originalSearchBarStyle: SearchBarStyle? = null

    @Before
    fun showSearchBarForUiTest() {
        runBlocking {
            originalSearchBarStyle = uiSettings.searchBarStyle.first()
            uiSettings.setSearchBarStyle(SearchBarStyle.Solid)
            withTimeout(30_000) {
                uiSettings.searchBarStyle.first { it == SearchBarStyle.Solid }
            }
        }
        composeRule.mainClock.autoAdvance = false
        composeRule.activityRule.scenario.recreate()
        composeRule.mainClock.advanceTimeBy(1_000)
    }

    @After
    fun restoreSearchBarPreference() {
        val originalStyle = originalSearchBarStyle ?: return
        runBlocking {
            uiSettings.setSearchBarStyle(originalStyle)
            withTimeout(30_000) {
                uiSettings.searchBarStyle.first { it == originalStyle }
            }
        }
    }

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
        // Let the launcher finish opening its search component before entering text.
        composeRule.mainClock.advanceTimeBy(1_000)
        searchField.performTextInput("app:settings")
        composeRule.mainClock.advanceTimeBy(1_000)
        composeRule.mainClock.advanceTimeBy(1_000)
        searchField.assertTextEquals("app:settings")

        composeRule.waitUntil(timeoutMillis = 15_000) {
            composeRule.onAllNodesWithText("Settings").fetchSemanticsNodes().isNotEmpty()
        }

        assertTrue(
            "The search results should include Settings",
            composeRule.onAllNodesWithText("Settings").fetchSemanticsNodes().isNotEmpty(),
        )
    }
}
