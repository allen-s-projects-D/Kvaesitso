package io.github.allen_s_projects_d.milauncher.benchmark

import android.os.Build
import androidx.benchmark.macro.ExperimentalMetricApi
import androidx.benchmark.macro.FrameTimingMetric
import androidx.benchmark.macro.PowerCategory
import androidx.benchmark.macro.PowerCategoryDisplayLevel
import androidx.benchmark.macro.PowerMetric
import androidx.benchmark.macro.StartupMode
import androidx.benchmark.macro.junit4.MacrobenchmarkRule
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.uiautomator.By
import androidx.test.uiautomator.Direction
import androidx.test.uiautomator.Until
import org.junit.Assume.assumeTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

private const val TARGET_PACKAGE = "io.github.allen_s_projects_d.milauncher.benchmark"
private const val SEARCH_DESCRIPTION = "Search"

/**
 * Battery and system power metrics are device-specific and are collected only on physical
 * Google Pixel 6+ hardware. They are deliberately not inferred from emulator power state.
 */
@OptIn(ExperimentalMetricApi::class)
@RunWith(AndroidJUnit4::class)
class LauncherPowerBenchmark {

    @get:Rule
    val benchmarkRule = MacrobenchmarkRule()

    @Test
    fun launcherSearchAndScrollingBatteryUsage() = measureSearchAndScroll(
        PowerMetric(PowerMetric.Type.Battery()),
    )

    @Test
    fun launcherSearchAndScrollingSystemPowerUsage() = measureSearchAndScroll(
        PowerMetric(
            PowerMetric.Type.Power(
                mapOf(
                    PowerCategory.CPU to PowerCategoryDisplayLevel.TOTAL,
                    PowerCategory.DISPLAY to PowerCategoryDisplayLevel.TOTAL,
                    PowerCategory.GPU to PowerCategoryDisplayLevel.TOTAL,
                    PowerCategory.NETWORK to PowerCategoryDisplayLevel.TOTAL,
                ),
            ),
        ),
    )

    private fun measureSearchAndScroll(powerMetric: PowerMetric) {
        assumeTrue(
            "Battery and power-rail metrics require a physical Google Pixel 6 or newer",
            isSupportedPixel(),
        )

        benchmarkRule.measureRepeated(
            packageName = TARGET_PACKAGE,
            metrics = listOf(FrameTimingMetric(), powerMetric),
            iterations = 5,
            startupMode = StartupMode.WARM,
            setupBlock = {
                pressHome()
                startActivityAndWait()
                check(device.wait(Until.hasObject(By.desc(SEARCH_DESCRIPTION)), 10_000))
            },
            measureBlock = {
                val searchField = device.findObject(By.desc(SEARCH_DESCRIPTION))
                searchField.click()
                searchField.setText("app:")
                check(device.wait(Until.hasObject(By.text("Settings")), 15_000))
                check(device.wait(Until.hasObject(By.scrollable(true)), 15_000))
                val results = device.findObject(By.scrollable(true))
                repeat(3) {
                    results.fling(Direction.DOWN)
                    results.fling(Direction.UP)
                }
            },
        )
    }

    private fun isSupportedPixel(): Boolean {
        if (!Build.MANUFACTURER.equals("Google", ignoreCase = true)) return false
        val generation = Regex("""Pixel (\d+)""")
            .find(Build.MODEL)
            ?.groupValues
            ?.getOrNull(1)
            ?.toIntOrNull()
        return generation != null && generation >= 6
    }
}
