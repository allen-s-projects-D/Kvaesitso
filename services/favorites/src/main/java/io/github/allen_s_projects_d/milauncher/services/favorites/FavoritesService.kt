package io.github.allen_s_projects_d.milauncher.services.favorites

import io.github.allen_s_projects_d.milauncher.events.EmptyEvent
import io.github.allen_s_projects_d.milauncher.events.PackageInvalidationEvent
import io.github.allen_s_projects_d.milauncher.events.PackagesInvalidationEvent
import io.github.allen_s_projects_d.milauncher.events.SystemEventBus
import io.github.allen_s_projects_d.milauncher.search.SavableSearchable
import io.github.allen_s_projects_d.milauncher.searchable.PinnedLevel
import io.github.allen_s_projects_d.milauncher.searchable.SavableSearchableRepository
import io.github.allen_s_projects_d.milauncher.searchable.VisibilityLevel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.filter
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.onStart
import kotlin.time.Duration.Companion.seconds

class FavoritesService internal constructor(
    private val searchableRepository: SavableSearchableRepository,
    private val systemEventBus: SystemEventBus,
) {
    private var packageChangedEvents = systemEventBus.events
        .filter { it is PackageInvalidationEvent || it is PackagesInvalidationEvent }
        .debounce(1.seconds)
        .onStart { emit(EmptyEvent) }

    fun getFavorites(
        includeTypes: List<String>? = null,
        excludeTypes: List<String>? = null,
        minPinnedLevel: PinnedLevel = PinnedLevel.FrequentlyUsed,
        maxPinnedLevel: PinnedLevel = PinnedLevel.ManuallySorted,
        limit: Int = 100,
    ): Flow<List<SavableSearchable>> {
        return packageChangedEvents.flatMapLatest {
            searchableRepository.get(
                includeTypes = includeTypes,
                excludeTypes = excludeTypes,
                minPinnedLevel = minPinnedLevel,
                maxPinnedLevel = maxPinnedLevel,
                limit = limit,
                minVisibility = VisibilityLevel.SearchOnly,
            )
        }
    }

    fun isPinned(searchable: SavableSearchable): Flow<Boolean> {
        return searchableRepository.isPinned(searchable)
    }

    fun getVisibility(searchable: SavableSearchable): Flow<VisibilityLevel> {
        return searchableRepository.getVisibility(searchable)
    }

    fun pinItem(searchable: SavableSearchable) {
        searchableRepository.upsert(
            searchable,
            pinned = true,
        )
    }

    fun reset(searchable: SavableSearchable) {
        searchableRepository.update(
            searchable,
            pinned = false,
            visibility = VisibilityLevel.Default,
            weight = 0.0,
            launchCount = 0,
        )
    }

    fun unpinItem(searchable: SavableSearchable) {
        searchableRepository.upsert(
            searchable,
            pinned = false,
        )
    }

    fun setVisibility(searchable: SavableSearchable, visibility: VisibilityLevel) {
        searchableRepository.upsert(
            searchable,
            visibility = visibility,
        )
    }

    fun reportLaunch(searchable: SavableSearchable) {
        searchableRepository.touch(searchable)
    }

    fun updateFavorites(
        manuallySorted: List<SavableSearchable>,
        automaticallySorted: List<SavableSearchable>
    ) {
        searchableRepository.updateFavorites(
            manuallySorted = manuallySorted,
            automaticallySorted = automaticallySorted
        )
    }

    fun delete(searchable: SavableSearchable) {
        searchableRepository.delete(searchable)
    }

    fun upsert(searchable: SavableSearchable) {
        searchableRepository.upsert(searchable)
    }
}