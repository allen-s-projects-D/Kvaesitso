package io.github.allen_s_projects_d.milauncher.icons.providers

import io.github.allen_s_projects_d.milauncher.data.customattrs.CustomIconPackIcon
import io.github.allen_s_projects_d.milauncher.database.entities.IconEntity
import io.github.allen_s_projects_d.milauncher.icons.IconPackAppIcon
import io.github.allen_s_projects_d.milauncher.icons.IconPackManager
import io.github.allen_s_projects_d.milauncher.icons.LauncherIcon
import io.github.allen_s_projects_d.milauncher.search.SavableSearchable

class CustomIconPackIconProvider(
    private val customIcon: CustomIconPackIcon,
    private val iconPackManager: IconPackManager,
) : IconProvider {
    override suspend fun getIcon(searchable: SavableSearchable, size: Int): LauncherIcon? {
        val ent = IconEntity(
            type = customIcon.type,
            drawable = customIcon.drawable,
            extras = customIcon.extras,
            iconPack = customIcon.iconPackPackage,
            themed = customIcon.allowThemed,
        )
        val icon = IconPackAppIcon(ent) ?: return null
        return iconPackManager.getIcon(
            customIcon.iconPackPackage,
            icon,
            customIcon.allowThemed,
        )
    }
}