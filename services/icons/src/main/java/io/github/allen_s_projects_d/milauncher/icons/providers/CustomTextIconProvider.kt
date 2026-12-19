package io.github.allen_s_projects_d.milauncher.icons.providers

import io.github.allen_s_projects_d.milauncher.data.customattrs.CustomIconPackIcon
import io.github.allen_s_projects_d.milauncher.data.customattrs.CustomTextIcon
import io.github.allen_s_projects_d.milauncher.icons.ColorLayer
import io.github.allen_s_projects_d.milauncher.icons.LauncherIcon
import io.github.allen_s_projects_d.milauncher.icons.StaticLauncherIcon
import io.github.allen_s_projects_d.milauncher.icons.TextLayer
import io.github.allen_s_projects_d.milauncher.search.SavableSearchable

class CustomTextIconProvider(
    private val customIcon: CustomTextIcon,
): IconProvider {
    override suspend fun getIcon(
        searchable: SavableSearchable,
        size: Int
    ): LauncherIcon? {
        return StaticLauncherIcon(
            foregroundLayer = TextLayer(
                text = customIcon.text,
                color = customIcon.color,
            ),
            backgroundLayer = ColorLayer(
                color = customIcon.color,
            ),
        )
    }

}