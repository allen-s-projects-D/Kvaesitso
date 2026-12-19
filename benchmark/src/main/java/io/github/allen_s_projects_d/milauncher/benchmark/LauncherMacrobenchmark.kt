package io.github.allen_s_projects_d.milauncher.benchmark

import androidx.benchmark.macro.BaselineProfileMode
import androidx.benchmark.macro.CompilationMode
import androidx.benchmark.macro.ExperimentalMetricApi
import androidx.benchmark.macro.FrameTimingMetric
import androidx.benchmark.macro.MemoryUsageMetric
import androidx.benchmark.macro.StartupMode
import androidx.benchmark.macro.StartupTimingMetric
import androidx.benchmark.macro.MacrobenchmarkScope
import androidx.benchmark.macro.junit4.MacrobenchmarkRule
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.uiautomator.By
import androidx.test.uiautomator.Direction
import androidx.test.uiautomator.Until
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

private const val TARGET_PACKAGE = "io.github.allen_s_projects_d.milauncher.benchmark"
private const val SEARCH_DESCRIPTION = "Search"
private const val SEARCH_TIMEOUT_MILLIS = 15_000L

/**
 * Macrobenchmarks run against the minified, profileable benchmark build of the launcher.
 *
 * Emulator runs are useful for exercising the measurement pipeline and spotting large changes,
 * but their absolute timings are host-dependent. Use a physical device for performance decisions.
 */
@OptIn(ExperimentalMetricApi::class)
@RunWith(AndroidJUnit4::class)
class LauncherMacrobenchmark {

    @get:Rule
    val benchmarkRule = MacrobenchmarkRule()

    @Test
    fun coldStartupWithoutBaselineProfile() = coldStartup(
        CompilationMode.Partial(baselineProfileMode = BaselineProfileMode.Disable),
    )

    @Test
    fun coldStartupWithBaselineProfile() = coldStartup(
        CompilationMode.Partial(baselineProfileMode = BaselineProfileMode.Require),
    )

    @Test
    fun searchInputFrameAndMemoryTiming() = benchmarkRule.measureRepeated(
        packageName = TARGET_PACKAGE,
        metrics = listOf(
            FrameTimingMetric(),
            MemoryUsageMetric(MemoryUsageMetric.Mode.Max),
        ),
        iterations = 8,
        startupMode = StartupMode.WARM,
        setupBlock = {
            pressHome()
            startActivityAndWait()
            check(device.wait(Until.hasObject(By.desc(SEARCH_DESCRIPTION)), 10_000))
        },
        measureBlock = {
            enterSearchQuery("app:settings")
            check(device.wait(Until.hasObject(By.text("Settings")), SEARCH_TIMEOUT_MILLIS))
        },
    )

    @Test
    fun searchResultsScrollFrameAndMemoryTiming() = benchmarkRule.measureRepeated(
        packageName = TARGET_PACKAGE,
        metrics = listOf(
            FrameTimingMetric(),
            MemoryUsageMetric(MemoryUsageMetric.Mode.Max),
        ),
        iterations = 8,
        startupMode = StartupMode.WARM,
        setupBlock = {
            pressHome()
            startActivityAndWait()
            check(device.wait(Until.hasObject(By.desc(SEARCH_DESCRIPTION)), 10_000))
        },
        measureBlock = {
            enterSearchQuery("app:")
            check(device.wait(Until.hasObject(By.text("Settings")), SEARCH_TIMEOUT_MILLIS))
            check(device.wait(Until.hasObject(By.scrollable(true)), SEARCH_TIMEOUT_MILLIS))

            val results = device.findObject(By.scrollable(true))
            repeat(3) {
                results.fling(Direction.DOWN)
                results.fling(Direction.UP)
            }
        },
    )

    @Test
    fun searchOpenCloseAnimationFrameTiming() = benchmarkRule.measureRepeated(
        packageName = TARGET_PACKAGE,
        metrics = listOf(FrameTimingMetric()),
        iterations = 8,
        startupMode = StartupMode.WARM,
        setupBlock = {
            pressHome()
            startActivityAndWait()
            check(device.wait(Until.hasObject(By.desc(SEARCH_DESCRIPTION)), 10_000))
        },
        measureBlock = {
            repeat(3) {
                tapSearchBar()
                device.pressBack()
                device.pressBack()
                check(device.wait(Until.hasObject(By.desc(SEARCH_DESCRIPTION)), 5_000))
            }
        },
    )

    /**
     * Compose exposes the collapsed search field as an accessibility node with bounds but without
     * native click/set-text actions. Tap its actual input bounds, then send text through Android.
     */
    private fun MacrobenchmarkScope.tapSearchBar() {
        val searchBar = device.findObject(By.desc(SEARCH_DESCRIPTION))
        val bounds = searchBar.visibleBounds
        check(bounds.width() > 0 && bounds.height() > 0) {
            "The launcher search control is not visible"
        }
        check(device.click(bounds.centerX(), bounds.centerY())) {
            "Could not tap the launcher search control"
        }
    }

    private fun MacrobenchmarkScope.enterSearchQuery(query: String) {
        tapSearchBar()
        device.executeShellCommand("input text $query")
    }

    private fun coldStartup(compilationMode: CompilationMode) = benchmarkRule.measureRepeated(
        packageName = TARGET_PACKAGE,
        metrics = listOf(
            StartupTimingMetric(),
            FrameTimingMetric(),
            MemoryUsageMetric(MemoryUsageMetric.Mode.Max),
        ),
        compilationMode = compilationMode,
        iterations = 8,
        startupMode = StartupMode.COLD,
        setupBlock = { pressHome() },
        measureBlock = { startActivityAndWait() },
    )
}
