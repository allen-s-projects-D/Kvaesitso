package io.github.allen_s_projects_d.milauncher.ui.base

import androidx.compose.runtime.Composable

@Composable
fun ProvideCompositionLocals(content: @Composable () -> Unit) {
    ProvideCurrentTime {
        ProvideSettings {
            ProvideAppWidgetHost {
                content()
            }
        }
    }
}