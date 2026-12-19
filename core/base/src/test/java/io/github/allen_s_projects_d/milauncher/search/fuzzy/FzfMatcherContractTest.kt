package io.github.allen_s_projects_d.milauncher.search.fuzzy

import org.junit.Assert
import org.junit.Test

class FzfMatcherContractTest {

    @Test
    fun repeatedCharactersMustExistInTheTarget() {
        Assert.assertFalse(FzfMatcher.matches("aa", "a"))
        Assert.assertTrue(FzfMatcher.matches("aa", "banana"))
    }

    @Test
    fun punctuationAndDigitsCanSeparateMatchedCharacters() {
        Assert.assertTrue(FzfMatcher.matches("g2m", "google-2-maps"))
        Assert.assertTrue(FzfMatcher.matches("ps", "play/store"))
    }

    @Test
    fun tighterLaterSubsequenceOutscoresAnEarlierScatteredSubsequence() {
        val scattered = FzfMatcher.normalizedScore("abc", "a---b---c")
        val tighter = FzfMatcher.normalizedScore("abc", "a---abc")
        Assert.assertTrue("Tighter score $tighter should exceed scattered score $scattered", tighter > scattered)
    }

    @Test
    fun everyNonEmptyMatchHasAPositiveBoundedScore() {
        val cases = listOf(
            "a" to "a",
            "cl" to "calendar",
            "ytm" to "yt music",
            "g2m" to "google-2-maps",
            "ps" to "play/store",
            "abc" to "a---abc",
            "xyz" to "calendar",
            "aa" to "a",
        )

        for ((query, target) in cases) {
            val matches = FzfMatcher.matches(query, target)
            val score = FzfMatcher.normalizedScore(query, target)
            Assert.assertEquals("Match result and score disagree for query '$query'", matches, score > 0f)
            Assert.assertTrue("Score $score is outside 0..1", score in 0f..1f)
        }
    }

    @Test
    fun exactSelfMatchNormalizesToOne() {
        for (query in listOf("a", "cl", "calendar", "yt music", "google-2-maps")) {
            Assert.assertEquals(1f, FzfMatcher.normalizedScore(query, query), 0f)
        }
    }
}