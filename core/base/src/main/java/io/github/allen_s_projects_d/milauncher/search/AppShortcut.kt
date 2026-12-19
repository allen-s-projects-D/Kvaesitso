package io.github.allen_s_projects_d.milauncher.search

import android.content.ComponentName
import android.content.Context
import android.os.Process
import android.os.UserHandle
import androidx.core.content.ContextCompat
import io.github.allen_s_projects_d.milauncher.base.R
import io.github.allen_s_projects_d.milauncher.icons.ColorLayer
import io.github.allen_s_projects_d.milauncher.icons.StaticLauncherIcon
import io.github.allen_s_projects_d.milauncher.icons.TintedIconLayer
import io.github.allen_s_projects_d.milauncher.profiles.Profile

interface AppShortcut : SavableSearchable {

    val appName: String?
    val componentName: ComponentName?
    val packageName: String?
    val user: UserHandle
        get() = Process.myUserHandle()

    override val preferDetailsOverLaunch: Boolean
        get() = false

    override fun getPlaceholderIcon(context: Context): StaticLauncherIcon {
        return StaticLauncherIcon(
            foregroundLayer = TintedIconLayer(
                color = 0xFF3DDA84.toInt(),
                icon = ContextCompat.getDrawable(context, R.drawable.android_24px)!!,
                scale = 0.65f,
            ),
            backgroundLayer = ColorLayer(0xFF3DDA84.toInt()),
        )
    }

    val canDelete: Boolean
        get() = false

    suspend fun delete(context: Context) {}

    val isUnavailable: Boolean
        get() = false
}