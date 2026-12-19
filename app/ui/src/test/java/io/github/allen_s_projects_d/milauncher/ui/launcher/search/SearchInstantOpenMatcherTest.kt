package io.github.allen_s_projects_d.milauncher.ui.launcher.search

import org.junit.Assert
import org.junit.Test

class SearchInstantOpenMatcherTest {

    private data class App(
        val key: String,
        val label: String,
        val override: String? = null,
        val packageName: String,
    )

    private fun match(query: String, apps: List<App>): App? =
        findUniqueInstantOpenMatch(
            query = query,
            candidates = apps,
            keyOf = { it.key },
            searchTermsOf = { listOf(it.label, it.override, it.packageName) },
        )

    @Test
    fun matchesVisibleLabelExactly() {
        val app = App("maps", "Google Maps", packageName = "com.google.android.apps.maps")
        Assert.assertSame(app, match("Google Maps", listOf(app)))
    }

    @Test
    fun matchesOverriddenLabelAndPackageName() {
        val renamed = App("maps", "Google Maps", override = "Maps", packageName = "com.google.android.apps.maps")
        val byOverride = match("maps", listOf(renamed))
        val byPackage = match("com.google.android.apps.maps", listOf(renamed))

        Assert.assertSame(renamed, byOverride)
        Assert.assertSame(renamed, byPackage)
    }

    @Test
    fun trimsAndIgnoresCaseButDoesNotUseFuzzyOrPartialMatching() {
        val app = App("settings", "Settings", packageName = "com.android.settings")
        Assert.assertSame(app, match("  SETTINGS ", listOf(app)))
        Assert.assertNull(match("setting", listOf(app)))
        Assert.assertNull(match("settngs", listOf(app)))
    }

    @Test
    fun ambiguousMatchesAcrossDifferentAppsDoNotAutoOpen() {
        val first = App("one", "Calendar", packageName = "com.example.one")
        val second = App("two", "Calendar", packageName = "com.example.two")
        Assert.assertNull(match("calendar", listOf(first, second)))
    }

    @Test
    fun duplicateEntriesForTheSameAppRemainUnique() {
        val first = App("same", "Clock", packageName = "com.example.clock")
        val duplicate = first.copy()
        Assert.assertSame(first, match("clock", listOf(first, duplicate)))
    }

    @Test
    fun blankQueriesNeverAutoOpen() {
        val app = App("clock", "Clock", packageName = "com.example.clock")
        Assert.assertNull(match("", listOf(app)))
        Assert.assertNull(match("   ", listOf(app)))
    }

    @Test
    fun confirmationRejectsNewAmbiguousMatches() {
        val first = App("calendar-personal", "Calendar", packageName = "com.example.calendar")
        val second = App("calendar-work", "Calendar", packageName = "com.example.calendar.work")

        val result = findStillUniqueInstantOpenMatch(
            query = "Calendar",
            expectedKey = first.key,
            candidates = listOf(first, second),
            keyOf = { it.key },
            searchTermsOf = { listOf(it.label, it.override, it.packageName) },
            isEligible = { true },
        )

        Assert.assertNull(result)
    }

    @Test
    fun confirmationRejectsIneligibleApps() {
        val app = App("clock", "Clock", packageName = "com.example.clock")

        val result = findStillUniqueInstantOpenMatch(
            query = "Clock",
            expectedKey = app.key,
            candidates = listOf(app),
            keyOf = { it.key },
            searchTermsOf = { listOf(it.label, it.override, it.packageName) },
            isEligible = { false },
        )

        Assert.assertNull(result)
    }

    @Test
    fun confirmationRejectsAResultThatNoLongerMatches() {
        val renamed = App("clock", "Clock renamed", packageName = "com.example.clock")

        val result = findStillUniqueInstantOpenMatch(
            query = "Clock",
            expectedKey = "clock",
            candidates = listOf(renamed),
            keyOf = { it.key },
            searchTermsOf = { listOf(it.label, it.override, it.packageName) },
            isEligible = { true },
        )

        Assert.assertNull(result)
    }

}