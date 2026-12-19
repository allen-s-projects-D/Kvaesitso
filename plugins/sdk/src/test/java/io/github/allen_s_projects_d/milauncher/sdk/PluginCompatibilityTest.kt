package io.github.allen_s_projects_d.milauncher.sdk

import io.github.allen_s_projects_d.milauncher.plugin.PluginCompatibility
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class PluginCompatibilityTest {
    @Test
    fun pluginsWithoutRequirementsRemainCompatibleWithLegacyLaunchers() {
        assertNull(PluginCompatibility().incompatibility(0, emptySet()))
    }

    @Test
    fun minimumLauncherApiVersionIsEnforced() {
        val compatibility = PluginCompatibility(minimumLauncherApiVersion = 1)
        val issue = compatibility.incompatibility(0, emptySet())

        assertEquals(1, issue?.minimumLauncherApiVersion)
        assertEquals(0, issue?.currentLauncherApiVersion)
        assertEquals(emptyList<String>(), issue?.missingCapabilities)
        assertNull(compatibility.incompatibility(1, emptySet()))
    }

    @Test
    fun requiredCapabilitiesAreEnforcedIndependentlyOfApiVersion() {
        val compatibility = PluginCompatibility(
            minimumLauncherApiVersion = 0,
            requiredLauncherCapabilities = setOf("plugin.contacts.v1"),
        )
        val issue = compatibility.incompatibility(1, emptySet())

        assertEquals(listOf("plugin.contacts.v1"), issue?.missingCapabilities)
        assertNull(compatibility.incompatibility(1, setOf("plugin.contacts.v1")))
    }

    @Test
    fun bothVersionAndCapabilityRequirementsMustBeSatisfied() {
        val compatibility = PluginCompatibility(
            minimumLauncherApiVersion = 2,
            requiredLauncherCapabilities = setOf("plugin.contacts.v1", "plugin.search.v1"),
        )
        val issue = compatibility.incompatibility(1, setOf("plugin.contacts.v1"))

        assertEquals(2, issue?.minimumLauncherApiVersion)
        assertEquals(1, issue?.currentLauncherApiVersion)
        assertEquals(listOf("plugin.search.v1"), issue?.missingCapabilities)
    }
}
