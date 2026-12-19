package io.github.allen_s_projects_d.milauncher.preferences.search

import io.github.allen_s_projects_d.milauncher.preferences.KeyboardFilterBarItem
import io.github.allen_s_projects_d.milauncher.preferences.LauncherDataStore
import io.github.allen_s_projects_d.milauncher.search.SearchFilters
import kotlinx.coroutines.flow.map

class SearchFilterSettings internal constructor(
    private val launcherDataStore: LauncherDataStore,
) {
    val defaultFilter
        get() = launcherDataStore.data.map { it.searchFilter }

    fun setDefaultFilter(filter: SearchFilters) {
        launcherDataStore.update {
            it.copy(searchFilter = filter)
        }
    }

    val filterBar
        get() = launcherDataStore.data.map { it.searchFilterBar }

    fun setFilterBar(filterBar: Boolean) {
        launcherDataStore.update {
            it.copy(searchFilterBar = filterBar)
        }
    }

    val filterBarItems
        get() = launcherDataStore.data.map { it.searchFilterBarItems.distinct() }

    fun setFilterBarItems(items: List<KeyboardFilterBarItem>) {
        launcherDataStore.update {
            it.copy(searchFilterBarItems = items)
        }
    }
}