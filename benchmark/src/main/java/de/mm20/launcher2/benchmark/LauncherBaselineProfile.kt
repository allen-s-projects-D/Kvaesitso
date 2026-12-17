package de.mm20.launcher2.benchmark

import androidx.benchmark.macro.junit4.BaselineProfileRule
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.uiautomator.By
import androidx.test.uiautomator.Until
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

private const val TARGET_PACKAGE = "de.mm20.launcher2.benchmark"
private const val SEARCH_DESCRIPTION = "Search"

@RunWith(AndroidJUnit4::class)
class LauncherBaselineProfile {

    @get:Rule
    val baselineProfileRule = BaselineProfileRule()

    @Test
    fun launcherStartup() = baselineProfileRule.collect(
        packageName = TARGET_PACKAGE,
        includeInStartupProfile = true,
    ) {
        pressHome()
        startActivityAndWait()
        check(device.wait(Until.hasObject(By.desc(SEARCH_DESCRIPTION)), 10_000))
    }

    @Test
    fun launcherSearchJourney() = baselineProfileRule.collect(
        packageName = TARGET_PACKAGE,
    ) {
        pressHome()
        startActivityAndWait()
        check(device.wait(Until.hasObject(By.desc(SEARCH_DESCRIPTION)), 10_000))
        val searchField = device.findObject(By.desc(SEARCH_DESCRIPTION))
        searchField.click()
        searchField.setText("app:settings")
        check(device.wait(Until.hasObject(By.text("Settings")), 15_000))
    }
}
