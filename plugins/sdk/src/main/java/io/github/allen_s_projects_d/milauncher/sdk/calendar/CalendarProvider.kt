package io.github.allen_s_projects_d.milauncher.sdk.calendar

import android.database.Cursor
import android.net.Uri
import android.os.Bundle
import android.os.CancellationSignal
import io.github.allen_s_projects_d.milauncher.plugin.PluginType
import io.github.allen_s_projects_d.milauncher.plugin.config.QueryPluginConfig
import io.github.allen_s_projects_d.milauncher.plugin.contracts.CalendarPluginContract
import io.github.allen_s_projects_d.milauncher.plugin.contracts.CalendarPluginContract.CalendarListColumns
import io.github.allen_s_projects_d.milauncher.plugin.contracts.CalendarPluginContract.EventColumns
import io.github.allen_s_projects_d.milauncher.plugin.contracts.SearchPluginContract
import io.github.allen_s_projects_d.milauncher.plugin.data.buildCursor
import io.github.allen_s_projects_d.milauncher.plugin.data.get
import io.github.allen_s_projects_d.milauncher.sdk.base.QueryPluginProvider
import io.github.allen_s_projects_d.milauncher.sdk.utils.launchWithCancellationSignal
import io.github.allen_s_projects_d.milauncher.search.calendar.CalendarQuery
import java.time.Instant
import java.time.ZoneId
import java.time.ZonedDateTime

abstract class CalendarProvider(
    config: QueryPluginConfig,
) : QueryPluginProvider<CalendarQuery, CalendarEvent>(
    config
) {
    override fun query(
        uri: Uri,
        projection: Array<out String>?,
        queryArgs: Bundle?,
        cancellationSignal: CancellationSignal?
    ): Cursor? {
        super.query(uri, projection, queryArgs, cancellationSignal)?.let {
            return it
        }

        if (uri.pathSegments.size == 1 && uri.pathSegments.first() == CalendarPluginContract.Paths.CalendarLists) {
            return getCalendarLists(cancellationSignal).toCursor()
        }
        return null
    }

    private fun getCalendarLists(cancellationSignal: CancellationSignal?): List<CalendarList> {
        return launchWithCancellationSignal(cancellationSignal) {
            getCalendarLists()
        }
    }

    abstract suspend fun getCalendarLists(): List<CalendarList>

    override fun getQuery(uri: Uri): CalendarQuery {
        val query = uri.getQueryParameter(CalendarPluginContract.Params.Query)
        val start = uri.getQueryParameter(CalendarPluginContract.Params.StartTime)?.toLongOrNull()
        val end = uri.getQueryParameter(CalendarPluginContract.Params.EndTime)?.toLongOrNull()
        val excludedCalendars = uri.getQueryParameter(CalendarPluginContract.Params.Exclude)?.split(",") ?: emptyList()

        return CalendarQuery(
            query = query,
            start = start,
            end = end,
            excludedCalendars = excludedCalendars,
        )
    }

    override fun Bundle.toResult(): CalendarEvent? {
        return CalendarEvent(
            id = get(EventColumns.Id) ?: return null,
            title = get(EventColumns.Title) ?: return null,
            description = get(EventColumns.Description),
            location = get(EventColumns.Location),
            color = get(EventColumns.Color),
            calendarName = get(EventColumns.CalendarName),
            startTime = get(EventColumns.StartTime),
            endTime = get(EventColumns.EndTime) ?: return null,
            includeTime = get(EventColumns.IncludeTime) ?: true,
            attendees = get(EventColumns.Attendees) ?: emptyList(),
            uri = Uri.parse(get(EventColumns.Uri) ?: return null),
            isCompleted = get(EventColumns.IsCompleted),
        )
    }

    override fun List<CalendarEvent>.toCursor(): Cursor {
        return buildCursor(EventColumns, this) {
            put(EventColumns.Id, it.id)
            put(EventColumns.Title, it.title)
            put(EventColumns.Description, it.description)
            put(EventColumns.Location, it.location)
            put(EventColumns.CalendarName, it.calendarName)
            put(EventColumns.Color, it.color)
            put(EventColumns.StartTime, it.startTime)
            put(EventColumns.EndTime, it.endTime)
            put(EventColumns.IncludeTime, it.includeTime)
            put(EventColumns.Attendees, it.attendees)
            put(EventColumns.Uri, it.uri.toString())
            put(EventColumns.IsCompleted, it.isCompleted)
        }
    }

    override fun getPluginType(): PluginType {
        return PluginType.Calendar
    }

    private fun List<CalendarList>.toCursor(): Cursor {
        return buildCursor(CalendarListColumns, this) {
            put(CalendarListColumns.Id, it.id)
            put(CalendarListColumns.Name, it.name)
            put(CalendarListColumns.Color, it.color)
            put(CalendarListColumns.AccountName, it.accountName)
            put(CalendarListColumns.ContentTypes, it.contentTypes)
        }
    }
}