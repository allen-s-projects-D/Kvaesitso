package io.github.allen_s_projects_d.milauncher.ui.launcher.search.calculator

import androidx.compose.foundation.lazy.LazyListScope
import io.github.allen_s_projects_d.milauncher.search.data.Calculator
import io.github.allen_s_projects_d.milauncher.ui.launcher.search.common.list.ListItemSurface

fun LazyListScope.CalculatorResults(
    calculator: List<Calculator>,
    reverse: Boolean,
) {
    if (calculator.isNotEmpty()) {
        item(key = "calculator") {
            ListItemSurface(
                isFirst = true,
                isLast = true,
                reverse = reverse,
            ) {
                CalculatorItem(calculator = calculator.first())
            }
        }
    }
}