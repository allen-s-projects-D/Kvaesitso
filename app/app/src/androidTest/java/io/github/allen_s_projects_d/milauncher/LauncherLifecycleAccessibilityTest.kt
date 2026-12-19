package io.github.allen_s_projects_d.milauncher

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
import io.github.allen_s_projects_d.milauncher.ui.launcher.LauncherActivity
import io.github.allen_s_projects_d.milauncher.preferences.SearchBarStyle
import io.github.allen_s_projects_d.milauncher.preferences.ui.UiSettings
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withTimeout
import org.junit.After
import org.junit.Before
import org.koin.core.component.KoinComponent
import org.koin.core.component.inject
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class LauncherLifecycleAccessibilityTest {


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
        // Pause the clock before recreation so perpetual launcher animations do not
        // keep the instrumentation idling resource waiting indefinitely.
        composeRule.mainClock.autoAdvance = false
        composeRule.activityRule.scenario.recreate()
        composeRule.mainClock.advanceTimeBy(1_000)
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
        composeRule.mainClock.advanceTimeBy(1_000)
        search.performTextInput("app:settings")
        composeRule.mainClock.advanceTimeBy(1_000)
        search.assertTextEquals("app:settings")

        composeRule.activityRule.scenario.recreate()
        composeRule.mainClock.advanceTimeBy(1_000)
        composeRule.mainClock.advanceTimeBy(1_000)

        // Search text is session state and is reset on activity recreation. The field itself
        // must remain accessible and accept a new query after the activity is rebuilt.
        val recreatedSearch = composeRule.onNodeWithContentDescription("Search")
        recreatedSearch.assertIsDisplayed()
            .assertHasClickAction()
        assertTrue(
            "Recreated search must expose a set-text accessibility action",
            recreatedSearch.fetchSemanticsNode().config.contains(SemanticsActions.SetText),
        )
        recreatedSearch.performClick()
        composeRule.mainClock.advanceTimeBy(1_000)
        recreatedSearch.performTextInput("app:settings")
        composeRule.mainClock.advanceTimeBy(1_000)
        recreatedSearch.assertTextEquals("app:settings")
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
            composeRule.mainClock.advanceTimeBy(1_000)
            composeRule.mainClock.advanceTimeBy(1_000)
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
            composeRule.mainClock.advanceTimeBy(1_000)
            composeRule.mainClock.advanceTimeBy(1_000)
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
