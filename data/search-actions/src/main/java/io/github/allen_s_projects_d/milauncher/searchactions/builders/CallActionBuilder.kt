package io.github.allen_s_projects_d.milauncher.searchactions.builders

import android.content.Context
import io.github.allen_s_projects_d.milauncher.searchactions.R
import io.github.allen_s_projects_d.milauncher.searchactions.actions.SearchAction
import io.github.allen_s_projects_d.milauncher.searchactions.TextClassificationResult
import io.github.allen_s_projects_d.milauncher.searchactions.actions.CallAction
import io.github.allen_s_projects_d.milauncher.searchactions.actions.SearchActionIcon

class CallActionBuilder(
    override val label: String
): SearchActionBuilder {

    constructor(context: Context): this(context.getString(R.string.search_action_call))

    override val key: String
        get() = "call"

    override val icon: SearchActionIcon = SearchActionIcon.Phone

    override fun build(context: Context, classifiedQuery: TextClassificationResult): SearchAction? {
        if (classifiedQuery.phoneNumber != null) {
            return CallAction(
                context.getString(R.string.search_action_call), classifiedQuery.phoneNumber
            )
        }
        return null
    }

}