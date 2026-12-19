package io.github.allen_s_projects_d.milauncher.searchactions.builders

import android.content.Context
import io.github.allen_s_projects_d.milauncher.searchactions.R
import io.github.allen_s_projects_d.milauncher.searchactions.TextClassificationResult
import io.github.allen_s_projects_d.milauncher.searchactions.actions.SearchAction
import io.github.allen_s_projects_d.milauncher.searchactions.actions.SearchActionIcon
import io.github.allen_s_projects_d.milauncher.searchactions.actions.WebsearchAction

class WebsearchActionBuilder(
    override val label: String,
) : SearchActionBuilder {

    constructor(context: Context) : this(context.getString(R.string.search_action_websearch))

    override val icon: SearchActionIcon = SearchActionIcon.WebSearch
    override val key: String
        get() = "websearch"

    override fun build(context: Context, classifiedQuery: TextClassificationResult): SearchAction {
        return WebsearchAction(
            context.getString(R.string.search_action_websearch), classifiedQuery.text
        )
    }
}