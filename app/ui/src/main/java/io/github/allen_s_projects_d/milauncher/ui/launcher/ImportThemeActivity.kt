package io.github.allen_s_projects_d.milauncher.ui.launcher

import android.os.Bundle
import androidx.activity.compose.setContent
import io.github.allen_s_projects_d.milauncher.ui.base.BaseActivity
import io.github.allen_s_projects_d.milauncher.ui.base.ProvideSettings
import io.github.allen_s_projects_d.milauncher.ui.overlays.OverlayHost
import io.github.allen_s_projects_d.milauncher.ui.settings.appearance.ImportThemeSettingsScreen
import io.github.allen_s_projects_d.milauncher.ui.theme.LauncherTheme

class ImportThemeActivity : BaseActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val uri = intent.data ?: return finish()

        setContent {
            LauncherTheme {
                ProvideSettings {
                    OverlayHost {
                        ImportThemeSettingsScreen(uri)
                    }
                }
            }
        }
    }
}