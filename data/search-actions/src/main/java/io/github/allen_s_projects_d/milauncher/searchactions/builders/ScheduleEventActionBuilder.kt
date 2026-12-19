package io.github.allen_s_projects_d.milauncher.searchactions.builders

import android.content.Context
import io.github.allen_s_projects_d.milauncher.searchactions.R
import io.github.allen_s_projects_d.milauncher.searchactions.TextClassificationResult
import io.github.allen_s_projects_d.milauncher.searchactions.actions.ScheduleEventAction
import io.github.allen_s_projects_d.milauncher.searchactions.actions.SearchAction
import io.github.allen_s_projects_d.milauncher.searchactions.actions.SearchActionIcon
import java.time.LocalDateTime

class ScheduleEventActionBuilder(
    override val label: String
) : SearchActionBuilder {

    constructor(context: Context) : this(context.getString(R.string.search_action_event))

    override val key: String
        get() = "calendar"

    override val icon: SearchActionIcon = SearchActionIcon.Calendar

    override fun build(context: Context, classifiedQuery: TextClassificationResult): SearchAction? {
        if (classifiedQuery.date != null) {
            return ScheduleEventAction(
                context.getString(R.string.search_action_event),
                date = classifiedQuery.date,
                time = classifiedQuery.time
            )
        }
        // Time spans that are shorter than 24 hours are already handled by the TimerActionBuilder
        if (classifiedQuery.timespan != null && classifiedQuery.timespan.seconds > 86400
            && classifiedQuery.timespan.seconds < 3153600000
        ) {
            val datetime = LocalDateTime.now().plus(classifiedQuery.timespan)
            return ScheduleEventAction(
                context.getString(R.string.search_action_event),
                date = datetime.toLocalDate(),
                time = datetime.toLocalTime(),
            )
        }
        return null
    }
}