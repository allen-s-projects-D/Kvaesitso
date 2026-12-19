package io.github.allen_s_projects_d.milauncher.samples.contacts

import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import io.github.allen_s_projects_d.milauncher.sdk.permissions.PluginPermissionManager
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith

/**
 * Test-only bridge for changing the actual SDK permission entries used by launcher instrumentation.
 *
 * CI invokes this test once to grant and once to revoke access. With no pluginAccessAction
 * argument it is a no-op, so ordinary sample instrumentation runs stay safe.
 */
@RunWith(AndroidJUnit4::class)
class PluginLauncherAccessFixtureTest {

    @Test
    fun applyRequestedLauncherAccessChange() {
        val instrumentation = InstrumentationRegistry.getInstrumentation()
        val arguments = InstrumentationRegistry.getArguments()
        val action = arguments.getString("pluginAccessAction") ?: return
        val packageValues = arguments.getString("pluginAccessPackages")
            ?: arguments.getString("pluginAccessPackage")
            ?: error("pluginAccessPackages is required when pluginAccessAction is provided")
        val launcherPackages = packageValues.split(",")
            .map { it.trim() }
            .filter { it.isNotEmpty() }
            .toSet()
        require(launcherPackages.isNotEmpty()) {
            "At least one launcher package must be provided"
        }

        val permissionManager = PluginPermissionManager(instrumentation.targetContext)
        when (action) {
            "grant" -> launcherPackages.forEach(permissionManager::grantPermission)
            "revoke" -> launcherPackages.forEach(permissionManager::revokePermission)
            else -> error("Unsupported pluginAccessAction: " + action)
        }

        val expected = action == "grant"
        val actual = runBlocking {
            launcherPackages.associateWith { packageName ->
                permissionManager.hasPermission(packageName).first()
            }
        }
        assertEquals(
            launcherPackages.associateWith { expected },
            actual,
        )
    }
}
