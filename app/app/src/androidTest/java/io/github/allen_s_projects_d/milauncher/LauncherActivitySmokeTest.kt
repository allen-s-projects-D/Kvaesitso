package io.github.allen_s_projects_d.milauncher

import android.content.Intent
import androidx.test.platform.app.InstrumentationRegistry
import io.github.allen_s_projects_d.milauncher.ui.launcher.LauncherActivity
import org.junit.Assert.assertNotNull
import org.junit.Test
import org.junit.runner.RunWith
import androidx.test.ext.junit.runners.AndroidJUnit4

@RunWith(AndroidJUnit4::class)
class LauncherActivitySmokeTest {

    @Test
    fun launcherActivityCreatesSuccessfully() {
        val instrumentation = InstrumentationRegistry.getInstrumentation()
        val monitor = instrumentation.addMonitor(
            LauncherActivity::class.java.name,
            null,
            false,
        )
        val targetContext = instrumentation.targetContext

        try {
            targetContext.startActivity(
                Intent(targetContext, LauncherActivity::class.java)
                    .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK),
            )

            val activity = instrumentation.waitForMonitorWithTimeout(monitor, 60_000)
            assertNotNull("LauncherActivity was not created within 60 seconds", activity)

            activity?.runOnUiThread { activity.finish() }
        } finally {
            instrumentation.removeMonitor(monitor)
        }
    }
}
