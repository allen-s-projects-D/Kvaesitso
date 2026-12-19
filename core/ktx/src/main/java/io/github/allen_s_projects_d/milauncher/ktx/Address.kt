package io.github.allen_s_projects_d.milauncher.ktx

import android.location.Address

fun Address.formatToString(
): String {
    val sb = StringBuilder()
    if (locality != null) sb.append(locality).append(", ")
    if (countryCode != null) sb.append(countryCode)
    return sb.toString()
}