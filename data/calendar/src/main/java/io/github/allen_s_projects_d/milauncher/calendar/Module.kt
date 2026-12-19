package io.github.allen_s_projects_d.milauncher.calendar

import io.github.allen_s_projects_d.milauncher.calendar.providers.AndroidCalendarEvent
import io.github.allen_s_projects_d.milauncher.calendar.providers.PluginCalendarEvent
import io.github.allen_s_projects_d.milauncher.calendar.providers.TasksCalendarEvent
import io.github.allen_s_projects_d.milauncher.search.CalendarEvent
import io.github.allen_s_projects_d.milauncher.search.SearchableDeserializer
import io.github.allen_s_projects_d.milauncher.search.SearchableRepository
import org.koin.android.ext.koin.androidContext
import org.koin.core.qualifier.named
import org.koin.dsl.module

val calendarModule = module {
    factory<SearchableRepository<CalendarEvent>>(named<CalendarEvent>()) { get<CalendarRepository>() }
    factory<CalendarRepository> { CalendarRepositoryImpl(androidContext(), get(), get(), get()) }
    factory<SearchableDeserializer>(named(AndroidCalendarEvent.Domain)) { AndroidCalendarEventDeserializer(androidContext()) }
    factory<SearchableDeserializer>(named(TasksCalendarEvent.Domain)) { TasksCalendarEventDeserializer(androidContext()) }
    factory<SearchableDeserializer>(named(PluginCalendarEvent.Domain)) { PluginCalendarEventDeserializer(androidContext(), get()) }
}