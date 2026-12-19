package io.github.allen_s_projects_d.milauncher.badges.providers

import io.github.allen_s_projects_d.milauncher.badges.Badge
import io.github.allen_s_projects_d.milauncher.search.Searchable
import kotlinx.coroutines.flow.Flow

interface BadgeProvider {
    /**
     * This must emit a value as soon as possible because the
     * BadgeRepository is waiting for values from every provider.
     * null must be emitted if no badge should be shown.
     */
    fun getBadge(searchable: Searchable): Flow<Badge?>
}