package io.github.allen_s_projects_d.milauncher.ui.launcher.sheets

import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import io.github.allen_s_projects_d.milauncher.search.SavableSearchable
import io.github.allen_s_projects_d.milauncher.ui.component.DismissableBottomSheet
import io.github.allen_s_projects_d.milauncher.ui.launcher.search.common.grid.SearchResultGrid

@Composable
fun HiddenItemsSheet(
    expanded: Boolean,
    items: List<SavableSearchable>,
    onDismiss: () -> Unit
) {
    DismissableBottomSheet(expanded = expanded, onDismissRequest = onDismiss) {
        SearchResultGrid(
            items,
            modifier = Modifier
                .verticalScroll(rememberScrollState())
                .padding(16.dp)
                .navigationBarsPadding()
        )
    }
}
