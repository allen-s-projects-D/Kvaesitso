package io.github.allen_s_projects_d.milauncher.ui.launcher.search

import io.github.allen_s_projects_d.milauncher.search.ResultScore
import io.github.allen_s_projects_d.milauncher.search.Searchable
import org.junit.Assert
import org.junit.Test

class GlobalSearchRankingTest {

    private data class StubResult(
        override val score: ResultScore,
    ) : Searchable

    @Test
    fun selectsTheBestResultAcrossDifferentCategories() {
        val app = StubResult(ResultScore(0.92f))
        val contact = StubResult(ResultScore(0.88f))

        val selected = selectGlobalBestMatch(
            query = "alex",
            candidates = listOf(
                GlobalSearchRankingCandidate(app, "app:calendar", "Calendar"),
                GlobalSearchRankingCandidate(contact, "contact:alex", "Alex Morgan"),
            ),
            usageWeights = mapOf("app:calendar" to 0.0, "contact:alex" to 0.2),
        )

        Assert.assertSame(contact, selected)
    }

    @Test
    fun relevanceAndUsageBothInfluenceGlobalRanking() {
        val exact = StubResult(ResultScore(1f))
        val frequentlyUsed = StubResult(ResultScore(0.72f))

        val selected = selectGlobalBestMatch(
            query = "settings",
            candidates = listOf(
                GlobalSearchRankingCandidate(exact, "exact", "Settings"),
                GlobalSearchRankingCandidate(frequentlyUsed, "frequent", "Settings shortcut"),
            ),
            usageWeights = mapOf("exact" to 0.0, "frequent" to 1.0),
        )

        Assert.assertSame(frequentlyUsed, selected)
    }

    @Test
    fun unspecifiedScoresAreComputedFromTheDisplayLabel() {
        val exact = StubResult(ResultScore.Unspecified)
        val unrelated = StubResult(ResultScore.Unspecified)

        val selected = selectGlobalBestMatch(
            query = "calendar",
            candidates = listOf(
                GlobalSearchRankingCandidate(exact, "calendar", "Calendar"),
                GlobalSearchRankingCandidate(unrelated, "camera", "Camera"),
            ),
            usageWeights = emptyMap(),
        )

        Assert.assertSame(exact, selected)
    }

    @Test
    fun tiesKeepTheExistingCategoryPriority() {
        val first = StubResult(ResultScore(0.9f))
        val second = StubResult(ResultScore(0.9f))

        val selected = selectGlobalBestMatch(
            query = "same",
            candidates = listOf(
                GlobalSearchRankingCandidate(first, "first", "Same"),
                GlobalSearchRankingCandidate(second, "second", "Same"),
            ),
            usageWeights = emptyMap(),
        )

        Assert.assertSame(first, selected)
    }

    @Test
    fun emptyCandidateListHasNoBestMatch() {
        Assert.assertNull(selectGlobalBestMatch("anything", emptyList(), emptyMap()))
    }

    @Test
    fun largeCatalogSelectsTheStrongestCandidateNearTheEnd() {
        val exact = StubResult(ResultScore.Unspecified)
        val candidates = buildList {
            repeat(15_000) { index ->
                add(
                    GlobalSearchRankingCandidate(
                        StubResult(ResultScore.Unspecified),
                        "utility:$index",
                        "System utility $index",
                    ),
                )
            }
            add(GlobalSearchRankingCandidate(exact, "app:settings", "Settings"))
        }

        val selected = selectGlobalBestMatch(
            query = "settings",
            candidates = candidates,
            usageWeights = emptyMap(),
        )

        Assert.assertSame(exact, selected)
    }

    @Test
    fun nonFiniteAndNegativeUsageWeightsCannotCorruptRanking() {
        val exact = StubResult(ResultScore(0.98f))
        val unrelated = StubResult(ResultScore(0.1f))

        val selected = selectGlobalBestMatch(
            query = "settings",
            candidates = listOf(
                GlobalSearchRankingCandidate(exact, "exact", "Settings"),
                GlobalSearchRankingCandidate(unrelated, "unrelated", "System"),
            ),
            usageWeights = mapOf(
                "exact" to Double.NaN,
                "unrelated" to Double.POSITIVE_INFINITY,
            ),
        )

        Assert.assertSame(exact, selected)
    }
}
