package io.github.allen_s_projects_d.milauncher.ui.launcher.search

import io.github.allen_s_projects_d.milauncher.search.ResultScore
import io.github.allen_s_projects_d.milauncher.search.Searchable
import io.github.allen_s_projects_d.milauncher.search.isUnspecified

internal data class GlobalSearchRankingCandidate(
    val result: Searchable,
    val key: String?,
    val label: String,
)

/**
 * Selects the strongest result across all visible categories using the same 60/40 relevance and
 * usage-history blend used to order results inside each category. Equal scores retain category
 * insertion order, preserving a deterministic preference for the launcher's existing order.
 */
internal fun selectGlobalBestMatch(
    query: String,
    candidates: List<GlobalSearchRankingCandidate>,
    usageWeights: Map<String, Double>,
): Searchable? {
    var bestResult: Searchable? = null
    var bestScore = Float.NEGATIVE_INFINITY

    for (candidate in candidates) {
        val matchScore = if (candidate.result.score.isUnspecified) {
            ResultScore.from(query, primaryFields = listOf(candidate.label)).score
        } else {
            candidate.result.score.score
        }.takeIf { it.isFinite() }?.coerceIn(0f, 1f) ?: 0f

        val usageWeight = candidate.key
            ?.let { usageWeights[it] }
            ?.takeIf { it.isFinite() }
            ?.toFloat()
            ?.coerceAtLeast(0f)
            ?: 0f

        val totalScore = matchScore * 0.6f + usageWeight * 0.4f
        if (totalScore > bestScore) {
            bestScore = totalScore
            bestResult = candidate.result
        }
    }

    return bestResult
}
