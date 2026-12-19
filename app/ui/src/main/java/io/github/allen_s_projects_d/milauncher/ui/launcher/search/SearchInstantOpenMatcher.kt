package io.github.allen_s_projects_d.milauncher.ui.launcher.search

/**
 * Returns an app only when the query is an exact match for one unique candidate.
 *
 * Search terms and the query are trimmed and compared without case sensitivity. Candidates with
 * the same stable key are treated as one app, while two different apps matching the same query
 * are considered ambiguous and do not trigger an automatic launch.
 */
internal fun <T, K> findUniqueInstantOpenMatch(
    query: String,
    candidates: Iterable<T>,
    keyOf: (T) -> K,
    searchTermsOf: (T) -> Iterable<String?>,
): T? {
    val normalizedQuery = query.trim()
    if (normalizedQuery.isEmpty()) return null

    return candidates.asSequence()
        .filter { candidate ->
            searchTermsOf(candidate).any { term ->
                term?.trim()?.equals(normalizedQuery, ignoreCase = true) == true
            }
        }
        .distinctBy(keyOf)
        .singleOrNull()
}

/**
 * Re-checks a pending instant-open candidate against the latest result set. This prevents an
 * early provider emission from launching an app when a second app with the same exact label
 * arrives before the confirmation delay expires.
 */
internal fun <T, K> findStillUniqueInstantOpenMatch(
    query: String,
    expectedKey: K,
    candidates: Iterable<T>,
    keyOf: (T) -> K,
    searchTermsOf: (T) -> Iterable<String?>,
    isEligible: (T) -> Boolean,
): T? {
    val match = findUniqueInstantOpenMatch(
        query = query,
        candidates = candidates,
        keyOf = keyOf,
        searchTermsOf = searchTermsOf,
    ) ?: return null

    return match.takeIf { keyOf(it) == expectedKey && isEligible(it) }
}

/** Wait for a short pause so normal typing does not launch an intermediate exact match. */
internal const val INSTANT_OPEN_CONFIRMATION_DELAY_MILLIS = 650L
