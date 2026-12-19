package io.github.allen_s_projects_d.milauncher.icons.providers

import io.github.allen_s_projects_d.milauncher.icons.LauncherIcon
import io.github.allen_s_projects_d.milauncher.search.SavableSearchable

interface IconProvider {
    suspend fun getIcon(searchable: SavableSearchable, size: Int): LauncherIcon?
}

internal suspend fun Iterable<IconProvider>.getFirstIcon(
    searchable: SavableSearchable,
    size: Int
): LauncherIcon? {
    for (provider in this) {
        val icon = provider.getIcon(searchable, size)
        if (icon != null) {
            return icon
        }
    }
    return null
}