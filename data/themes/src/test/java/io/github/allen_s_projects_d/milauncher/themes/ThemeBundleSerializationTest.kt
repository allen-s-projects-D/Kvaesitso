package io.github.allen_s_projects_d.milauncher.themes

import kotlinx.serialization.decodeFromString
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ThemeBundleSerializationTest {

    @Test
    fun currentThemeBundlesRoundTripWithTheirMetadata() {
        val original = ThemeBundle(
            name = "Regression theme",
            author = "miLauncher tests",
            version = 2,
        )

        val restored = ThemeJson.decodeFromString<ThemeBundle>(original.toJson())

        assertEquals(original, restored)
    }

    @Test
    fun currentThemeFormatIgnoresFieldsAddedByNewerVersions() {
        val json = """{"name":"Forward compatible","version":2,"futureSetting":{"enabled":true}}"""

        val restored = ThemeJson.decodeFromString<ThemeBundle>(json)

        assertEquals("Forward compatible", restored.name)
        assertEquals(2, restored.version)
    }

    @Test
    fun legacyNameOnlyThemeMigratesToTheCurrentFormat() {
        val restored = ThemeBundle.fromJson("""{"name":"Legacy theme"}""")

        assertNotNull(restored)
        assertEquals("Legacy theme", restored?.name)
        assertEquals(2, restored?.version)
        assertTrue(restored?.colors != null)

        val current = ThemeJson.decodeFromString<ThemeBundle>(restored!!.toJson())
        assertEquals(2, current.version)
        assertEquals("Legacy theme", current.colors?.name)
    }
}
