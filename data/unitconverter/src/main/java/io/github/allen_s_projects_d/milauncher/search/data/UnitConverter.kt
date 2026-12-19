package io.github.allen_s_projects_d.milauncher.search.data

import io.github.allen_s_projects_d.milauncher.search.Searchable
import io.github.allen_s_projects_d.milauncher.unitconverter.Dimension
import io.github.allen_s_projects_d.milauncher.unitconverter.UnitValue

open class UnitConverter(
    val dimension: Dimension,
    val inputValue: UnitValue,
    val values: List<UnitValue>
): Searchable
