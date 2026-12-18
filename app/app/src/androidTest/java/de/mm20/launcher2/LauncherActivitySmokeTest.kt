package de.mm20.launcher2

import androidx.test.core.app.ActivityScenario
import androidx.test.ext.junit.runners.AndroidJUnit4
import de.mm20.launcher2.ui.launcher.LauncherActivity
import org.junit.Assert
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class LauncherActivitySmokeTest {

    @Test
    fun launcherActivityCreatesSuccessfully() {
        ActivityScenario.launch(LauncherActivity::class.java).use { scenario ->
            var activityIsUsable = false
            scenario.onActivity { activity ->
                activityIsUsable = !activity.isFinishing && !activity.isDestroyed
                // Finish explicitly so the smoke test does not rely on implicit scenario cleanup.
                activity.finish()
            }
            Assert.assertTrue("LauncherActivity did not reach a usable state", activityIsUsable)
        }
    }
}