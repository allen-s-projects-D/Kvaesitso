package io.github.allen_s_projects_d.milauncher.unitconverter

import android.content.Context

interface MeasureUnit {
    val symbol: String
    fun formatName(context: Context, value: Double): String
}
