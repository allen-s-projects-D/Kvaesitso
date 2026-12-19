package io.github.allen_s_projects_d.milauncher.search.data

import io.github.allen_s_projects_d.milauncher.unitconverter.Dimension
import io.github.allen_s_projects_d.milauncher.unitconverter.UnitValue

class CurrencyUnitConverter(dimension: Dimension, inputValue: UnitValue, values: List<UnitValue>, val updateTimestamp: Long)
    : UnitConverter(dimension, inputValue, values)