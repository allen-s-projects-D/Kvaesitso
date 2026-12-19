package io.github.allen_s_projects_d.milauncher.icons.transformations

import io.github.allen_s_projects_d.milauncher.icons.LauncherIcon
import io.github.allen_s_projects_d.milauncher.icons.StaticLauncherIcon
import io.github.allen_s_projects_d.milauncher.icons.TransformableDynamicLauncherIcon

internal interface LauncherIconTransformation {
    suspend fun transform(icon: StaticLauncherIcon): StaticLauncherIcon
}

internal suspend fun LauncherIcon.transform(transformations: Iterable<LauncherIconTransformation>): LauncherIcon {
    if (this is StaticLauncherIcon) {
        var transformedIcon = this
        for (transformation in transformations) {
            transformedIcon = transformation.transform(transformedIcon as StaticLauncherIcon)
        }
        return transformedIcon
    }
    if (this is TransformableDynamicLauncherIcon) {
        this.setTransformations(transformations.toList())
        return this
    }
    return this
}