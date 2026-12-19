package io.github.allen_s_projects_d.milauncher.ktx

import kotlin.math.ceil

fun Double.ceilToInt(): Int {
    return ceil(this).toInt()
}
