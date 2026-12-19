package io.github.allen_s_projects_d.milauncher.search

import io.github.allen_s_projects_d.milauncher.search.fuzzy.FzfMatcher
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class SearchCatalogRegressionTest {

    @Test
    fun fuzzyRankingFindsTheExactEntryNearTheEndOfALargeCatalog() {
        val labels = buildList {
            repeat(12_000) { index -> add("system utility $index") }
            add("settings")
            add("set-tings")
            add("settimgs")
        }

        val best = labels.asSequence()
            .map { label ->
                label to ResultScore.from("settings", primaryFields = listOf(label))
            }
            .filter { (_, score) -> score.score >= ResultScore.MatchThreshold }
            .maxByOrNull { (_, score) -> score.score }

        assertEquals("settings", best?.first)
    }

    @Test
    fun repeatedCharactersAndSeparatorsKeepTheirMatchingContract() {
        assertFalse(FzfMatcher.matches("aa", "a"))
        assertTrue(FzfMatcher.matches("aaa", "banana"))
        assertTrue(FzfMatcher.matches("g2m", "google-2-maps"))
        assertTrue(FzfMatcher.matches("ps", "play/store"))
        assertFalse(FzfMatcher.matches("mpas", "maps"))
    }

    @Test
    fun typoMatchesRemainBelowLiteralSubsequenceMatches() {
        val typo = ResultScore.from("settimgs", primaryFields = listOf("settings"))
        val scatteredLiteral = ResultScore.from(
            "stg",
            primaryFields = listOf("settings"),
        )

        assertTrue(typo.score >= ResultScore.MatchThreshold)
        assertTrue(typo < scatteredLiteral)
    }
}
