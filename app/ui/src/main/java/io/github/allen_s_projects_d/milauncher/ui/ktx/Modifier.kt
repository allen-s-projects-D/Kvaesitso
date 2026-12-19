package io.github.allen_s_projects_d.milauncher.ui.ktx

import androidx.compose.ui.Modifier

fun Modifier.conditional(condition: Boolean, other: Modifier): Modifier {
    if (condition) {
        return this then other
    }
    return this
}
