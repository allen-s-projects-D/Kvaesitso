package io.github.allen_s_projects_d.milauncher.ui.launcher.search.wikipedia

import androidx.compose.foundation.lazy.LazyListScope
import io.github.allen_s_projects_d.milauncher.search.Article
import io.github.allen_s_projects_d.milauncher.ui.launcher.search.common.list.ListItem
import io.github.allen_s_projects_d.milauncher.ui.launcher.search.common.list.ListResults

fun LazyListScope.ArticleResults(
    articles: List<Article>,
    selectedIndex: Int,
    onSelect: (Int) -> Unit,
    highlightedItem: Article?,
    reverse: Boolean,
) {
    ListResults(
        key = "article",
        items = articles,
        itemContent = { article, showDetails, index ->
            ListItem(
                item = article,
                showDetails = showDetails,
                onShowDetails = { onSelect(if(it) index else -1) },
                highlight = article.key == highlightedItem?.key,
            )
        },
        selectedIndex = selectedIndex,
        reverse = reverse,
    )
}