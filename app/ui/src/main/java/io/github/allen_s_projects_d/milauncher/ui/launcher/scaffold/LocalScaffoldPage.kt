package io.github.allen_s_projects_d.milauncher.ui.launcher.scaffold

import androidx.compose.runtime.compositionLocalOf

enum class ScaffoldPage {
    Home,
    Secondary,
}

val LocalScaffoldPage = compositionLocalOf<ScaffoldPage?> { null }