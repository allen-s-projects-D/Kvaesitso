package io.github.allen_s_projects_d.milauncher.ui.settings.apps

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import io.github.allen_s_projects_d.milauncher.preferences.ui.SearchUiSettings
import io.github.allen_s_projects_d.milauncher.preferences.ui.UiSettings
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import org.koin.core.component.KoinComponent
import org.koin.core.component.inject

class AppSearchSettingsScreenVM: ViewModel(), KoinComponent {
    private val searchUiSettings: SearchUiSettings by inject()
    private val uiSettings: UiSettings by inject()

    val allApps = searchUiSettings.allApps
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(), null)

    val showAppDetails = searchUiSettings.showAppDetails
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(), null)

    fun setAllApps(allApps: Boolean) {
        searchUiSettings.setAllApps(allApps)
    }

    fun setHideAppDetails(hideAppDetails: Boolean) {
        searchUiSettings.setShowAppDetails(hideAppDetails)
    }

    val showList = uiSettings.gridSettings.map { it.showList }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(), null)

    fun setShowList(showList: Boolean) {
        uiSettings.setGridShowList(showList)
    }

    val showListIcons = uiSettings.gridSettings.map { it.showListIcons }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(), null)

    fun setShowListIcons(showIcons: Boolean) {
        uiSettings.setGridShowListIcons(showIcons)
    }
}