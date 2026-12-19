package io.github.allen_s_projects_d.milauncher.ui.utils

import android.content.Context
import android.text.format.DateFormat
import io.github.allen_s_projects_d.milauncher.preferences.TimeFormat
import io.github.allen_s_projects_d.milauncher.preferences.TimeFormat.TwentyFourHour

fun TimeFormat.isTwentyFourHours(context: Context): Boolean {
    return this == TimeFormat.TwentyFourHour || this == TimeFormat.System && DateFormat.is24HourFormat(context)
}