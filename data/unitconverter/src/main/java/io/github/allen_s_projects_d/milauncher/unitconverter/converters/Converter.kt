package io.github.allen_s_projects_d.milauncher.unitconverter.converters

import android.content.Context
import io.github.allen_s_projects_d.milauncher.search.data.UnitConverter
import io.github.allen_s_projects_d.milauncher.unitconverter.Dimension
import io.github.allen_s_projects_d.milauncher.unitconverter.MeasureUnit

interface Converter {
    val dimension: Dimension

    suspend fun isValidUnit(symbol: String): Boolean

    suspend fun convert(
        context: Context,
        fromUnit: String,
        value: Double,
        toUnit: String?
    ): UnitConverter

    suspend fun getSupportedUnits(): List<MeasureUnit>
}

