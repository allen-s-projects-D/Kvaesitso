package io.github.allen_s_projects_d.milauncher.calendar.providers

import io.github.allen_s_projects_d.milauncher.search.calendar.CalendarListType

data class CalendarList(
    val id: String,
    val name: String,
    val owner: String?,
    val color: Int,
    val types: List<CalendarListType>,
    val providerId: String,
)