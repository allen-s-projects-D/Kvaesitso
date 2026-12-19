package io.github.allen_s_projects_d.milauncher.benchmark

import androidx.benchmark.macro.MacrobenchmarkScope
import androidx.benchmark.macro.junit4.BaselineProfileRule
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.uiautomator.By
import androidx.test.uiautomator.Direction
import androidx.test.uiautomator.Until
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

private const val TARGET_PACKAGE = "io.github.allen_s_projects_d.milauncher.release"
private const val SEARCH_DESCRIPTION = "Search"

@RunWith(AndroidJUnit4::class)
class LauncherBaselineProfile {

    @get:Rule
    val baselineProfileRule = BaselineProfileRule()

    /**
     * The launcher search control is a Compose BasicTextField. Its collapsed accessibility node
     * exposes its bounds but not a native ACTION_CLICK/ACTION_SET_TEXT action, so drive the real
     * input surface with a coordinate tap followed by Android's input command.
     */
    private fun MacrobenchmarkScope.enterSearchQuery(query: String) {
        val searchBar = device.findObject(By.desc(SEARCH_DESCRIPTION))
        val bounds = searchBar.visibleBounds
        check(bounds.width() > 0 && bounds.height() > 0) {
            "The launcher search control is not visible"
        }
        device.click(bounds.centerX(), bounds.centerY())
        device.executeShellCommand("input text $query")
    }

    @Test
    fun launcherStartup() = baselineProfileRule.collect(
        packageName = TARGET_PACKAGE,
        maxIterations = 4,
        stableIterations = 2,
        includeInStartupProfile = true,
    ) {
        pressHome()
        startActivityAndWait()
        check(device.wait(Until.hasObject(By.desc(SEARCH_DESCRIPTION)), 10_000))
    }

    @Test
    fun launcherSearchJourney() = baselineProfileRule.collect(
        packageName = TARGET_PACKAGE,
        maxIterations = 4,
        stableIterations = 2,
    ) {
        pressHome()
        startActivityAndWait()
        check(device.wait(Until.hasObject(By.desc(SEARCH_DESCRIPTION)), 10_000))
        enterSearchQuery("app:settings")
        check(device.wait(Until.hasObject(By.text("Settings")), 15_000))
    }

    @Test
    fun launcherSearchResultsScrollingJourney() = baselineProfileRule.collect(
        packageName = TARGET_PACKAGE,
        maxIterations = 4,
        stableIterations = 2,
    ) {
        pressHome()
        startActivityAndWait()
        check(device.wait(Until.hasObject(By.desc(SEARCH_DESCRIPTION)), 10_000))
        enterSearchQuery("app:")
        check(device.wait(Until.hasObject(By.text("Settings")), 15_000))
        check(device.wait(Until.hasObject(By.scrollable(true)), 15_000))
        val results = device.findObject(By.scrollable(true))
        results.fling(Direction.DOWN)
        results.fling(Direction.UP)
    }
}
