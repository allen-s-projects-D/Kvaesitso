package io.github.allen_s_projects_d.milauncher.searchactions.builders

import android.content.Context
import io.github.allen_s_projects_d.milauncher.searchactions.R
import io.github.allen_s_projects_d.milauncher.searchactions.TextClassificationResult
import io.github.allen_s_projects_d.milauncher.searchactions.actions.MessageAction
import io.github.allen_s_projects_d.milauncher.searchactions.actions.OpenUrlAction
import io.github.allen_s_projects_d.milauncher.searchactions.actions.SearchAction
import io.github.allen_s_projects_d.milauncher.searchactions.actions.SearchActionIcon

class OpenUrlActionBuilder(
    override val label: String
) : SearchActionBuilder {

    constructor(context: Context) : this(context.getString(R.string.search_action_open_url))

    override val key: String
        get() = "website"

    override val icon: SearchActionIcon = SearchActionIcon.Website

    override fun build(context: Context, classifiedQuery: TextClassificationResult): SearchAction? {
        if (classifiedQuery.url != null) {
            return OpenUrlAction(
                context.getString(R.string.search_action_open_url), classifiedQuery.url
            )
        }
        return null
    }
}