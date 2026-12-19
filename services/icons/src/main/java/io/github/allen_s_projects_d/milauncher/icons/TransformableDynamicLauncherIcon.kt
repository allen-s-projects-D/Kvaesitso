package io.github.allen_s_projects_d.milauncher.icons

import io.github.allen_s_projects_d.milauncher.icons.transformations.LauncherIconTransformation

internal interface TransformableDynamicLauncherIcon {
    fun setTransformations(transformations: List<LauncherIconTransformation>)
}