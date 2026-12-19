package io.github.allen_s_projects_d.milauncher.icons.providers

import io.github.allen_s_projects_d.milauncher.data.customattrs.LegacyCustomIconPackIcon
import io.github.allen_s_projects_d.milauncher.icons.IconPackManager
import io.github.allen_s_projects_d.milauncher.icons.LauncherIcon
import io.github.allen_s_projects_d.milauncher.search.SavableSearchable

@Deprecated("Use CustomIconPackIconProvider instead")
class LegacyCustomIconPackIconProvider(
    private val customIcon: LegacyCustomIconPackIcon,
    private val iconPackManager: IconPackManager,
) : IconProvider {
    override suspend fun getIcon(searchable: SavableSearchable, size: Int): LauncherIcon? {
        return iconPackManager.getIcon(
            customIcon.iconPackPackage,
            customIcon.iconPackageName,
            customIcon.iconActivityName,
            customIcon.allowThemed,
        )
    }
}