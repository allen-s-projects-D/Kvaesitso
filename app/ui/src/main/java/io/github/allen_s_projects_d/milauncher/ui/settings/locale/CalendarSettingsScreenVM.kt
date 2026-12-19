package io.github.allen_s_projects_d.milauncher.ui.settings.locale

import androidx.lifecycle.ViewModel
import io.github.allen_s_projects_d.milauncher.preferences.MeasurementSystem
import io.github.allen_s_projects_d.milauncher.preferences.TimeFormat
import io.github.allen_s_projects_d.milauncher.preferences.ui.LocaleSettings
import org.koin.core.component.KoinComponent
import org.koin.core.component.inject

class CalendarSettingsScreenVM: ViewModel(), KoinComponent {
    private val localeSettings: LocaleSettings by inject()

    val primaryCalendar = localeSettings.primaryCalendar
    fun setPrimaryCalendar(calendar: String?) {
        localeSettings.setPrimaryCalendar(calendar)
    }

    val secondaryCalendar = localeSettings.secondaryCalendar
    fun setSecondaryCalendar(calendar: String?) {
        localeSettings.setSecondaryCalendar(calendar)
    }
}