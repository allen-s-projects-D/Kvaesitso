package io.github.allen_s_projects_d.milauncher.calendar.providers

import io.github.allen_s_projects_d.milauncher.search.CalendarEvent

internal interface CalendarProvider {
    suspend fun search(
        query: String? = null,
        from: Long = System.currentTimeMillis(),
        to: Long = from + 14 * 24 * 60 * 60 * 1000L,
        excludedCalendars: List<String> = emptyList(),
        excludeAllDayEvents: Boolean = false,
        allowNetwork: Boolean = false,
    ): List<CalendarEvent>

    suspend fun getCalendarLists(): List<CalendarList>

    val namespace: String
}