package io.github.allen_s_projects_d.milauncher.appshortcuts

import android.content.Context
import android.content.Intent
import io.github.allen_s_projects_d.milauncher.search.AppShortcut


fun AppShortcut(context: Context, pinRequestIntent: Intent): AppShortcut? {
    return LauncherShortcut.fromPinRequestIntent(context, pinRequestIntent)
        ?: LegacyShortcut.fromPinRequestIntent(context, pinRequestIntent)
}