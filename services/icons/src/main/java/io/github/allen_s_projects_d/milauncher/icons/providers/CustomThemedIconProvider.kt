package io.github.allen_s_projects_d.milauncher.icons.providers

import io.github.allen_s_projects_d.milauncher.data.customattrs.CustomThemedIcon
import io.github.allen_s_projects_d.milauncher.icons.IconPackManager
import io.github.allen_s_projects_d.milauncher.icons.LauncherIcon
import io.github.allen_s_projects_d.milauncher.search.SavableSearchable

class CustomThemedIconProvider(
    private val customIcon: CustomThemedIcon,
    private val iconPackManager: IconPackManager,
): IconProvider {
    override suspend fun getIcon(searchable: SavableSearchable, size: Int): LauncherIcon? {
        return null //iconPackManager.getThemedIcon(customIcon.iconPackageName)
    }
}