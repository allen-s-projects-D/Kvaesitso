package io.github.allen_s_projects_d.milauncher.ui.launcher.widgets.clock.parts

import android.content.Context
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import io.github.allen_s_projects_d.milauncher.preferences.ui.DockSettings
import io.github.allen_s_projects_d.milauncher.preferences.ui.GridSettings
import io.github.allen_s_projects_d.milauncher.preferences.ui.UiSettings
import io.github.allen_s_projects_d.milauncher.searchable.PinnedLevel
import io.github.allen_s_projects_d.milauncher.services.favorites.FavoritesService
import io.github.allen_s_projects_d.milauncher.ui.launcher.search.common.grid.SearchResultGrid
import io.github.allen_s_projects_d.milauncher.ui.locals.LocalGridSettings
import io.github.allen_s_projects_d.milauncher.widgets.CalendarWidget
import io.github.allen_s_projects_d.milauncher.widgets.WidgetRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import org.koin.core.component.KoinComponent
import org.koin.core.component.inject

class FavoritesPartProvider : PartProvider, KoinComponent {

    private val favoritesService: FavoritesService by inject()
    private val widgetRepository: WidgetRepository by inject()
    private val uiSettings: UiSettings by inject()

    override fun getRanking(context: Context): Flow<Int> = flow {
        emit(Int.MAX_VALUE)
    }

    @Composable
    override fun Component(compactLayout: Boolean) {
        val dockSettings by remember { uiSettings.dockSettings }.collectAsState(DockSettings())
        val gridSettings by remember { uiSettings.gridSettings }.collectAsState(GridSettings())
        val dockRows by uiSettings.dockRows.collectAsState(1)
        val excludeCalendar by remember { widgetRepository.exists(CalendarWidget.Type) }.collectAsState(
            true
        )

        val favorites by remember(dockSettings.columnCount, dockRows, excludeCalendar) {
            favoritesService.getFavorites(
                excludeTypes = if (excludeCalendar) listOf("calendar", "tag") else listOf("tag"),
                minPinnedLevel = PinnedLevel.FrequentlyUsed,
                limit = dockSettings.columnCount * dockRows
            )
        }.collectAsState(emptyList())

        val dockGridSettings = gridSettings.copy(
            columnCount = dockSettings.columnCount,
            iconSize = dockSettings.iconSize,
            showLabels = dockSettings.showLabels,
            horizontalSpacing = dockSettings.horizontalSpacing,
            verticalSpacing = dockSettings.verticalSpacing,
        )

        CompositionLocalProvider(LocalGridSettings provides dockGridSettings) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .wrapContentHeight()
            ) {
                SearchResultGrid(
                    items = favorites,
                    showLabels = dockSettings.showLabels,
                    columns = dockSettings.columnCount.coerceAtMost(favorites.size.coerceAtLeast(1)),
                    transitionKey = null,
                )
            }
        }
    }
}