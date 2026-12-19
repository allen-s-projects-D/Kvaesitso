package io.github.allen_s_projects_d.milauncher.ui.settings.locale

import androidx.lifecycle.ViewModel
import io.github.allen_s_projects_d.milauncher.preferences.MeasurementSystem
import io.github.allen_s_projects_d.milauncher.preferences.TimeFormat
import io.github.allen_s_projects_d.milauncher.preferences.ui.LocaleSettings
import kotlinx.collections.immutable.toImmutableList
import kotlinx.coroutines.flow.combine
import org.koin.core.component.KoinComponent
import org.koin.core.component.inject

class LocaleSettingsScreenVM : ViewModel(), KoinComponent {
    private val localeSettings: LocaleSettings by inject()

    val timeFormat = localeSettings.timeFormat
    fun setTimeFormat(timeFormat: TimeFormat) {
        localeSettings.setTimeFormat(timeFormat)
    }

    val measurementSystem = localeSettings.measurementSystem
    fun setMeasurementSystem(measurementSystem: MeasurementSystem) {
        localeSettings.setMeasurementSystem(measurementSystem)
    }

    val transliterator = localeSettings.transliterator
    fun setTransliterator(transliterator: String?) {
        localeSettings.setTransliterator(transliterator)
    }

    val calendars = combine(localeSettings.primaryCalendar, localeSettings.secondaryCalendar) {
        it.toImmutableList()
    }

    val currencies = localeSettings.currencies
}