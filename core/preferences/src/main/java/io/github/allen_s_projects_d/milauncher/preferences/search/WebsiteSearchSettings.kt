package io.github.allen_s_projects_d.milauncher.preferences.search

import io.github.allen_s_projects_d.milauncher.preferences.LauncherDataStore
import kotlinx.coroutines.flow.map

class WebsiteSearchSettings internal constructor(
    private val dataStore: LauncherDataStore,
){
    val enabled
        get() = dataStore.data.map { it.websiteSearchEnabled }

    fun setEnabled(enabled: Boolean) {
        dataStore.update {
            it.copy(websiteSearchEnabled = enabled)
        }
    }
}