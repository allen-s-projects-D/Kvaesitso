package io.github.allen_s_projects_d.milauncher.preferences

import android.content.Context
import androidx.datastore.core.handlers.ReplaceFileCorruptionHandler
import io.github.allen_s_projects_d.milauncher.preferences.migrations.Migration2
import io.github.allen_s_projects_d.milauncher.preferences.migrations.Migration3
import io.github.allen_s_projects_d.milauncher.preferences.migrations.Migration4
import io.github.allen_s_projects_d.milauncher.preferences.migrations.Migration5
import io.github.allen_s_projects_d.milauncher.preferences.migrations.Migration6
import io.github.allen_s_projects_d.milauncher.settings.BaseSettings

internal class LauncherDataStore(
    private val context: Context,
): BaseSettings<LauncherSettingsData>(
    context,
    fileName = "settings.json",
    serializer = LauncherSettingsDataSerializer(context),
    migrations = listOf(
        Migration2(),
        Migration3(),
        Migration4(),
        Migration5(),
        Migration6(),
    ),
    corruptionHandler = ReplaceFileCorruptionHandler { LauncherSettingsData() }
) {

    val data
        get() = context.dataStore.data

    fun update(block: (LauncherSettingsData) -> LauncherSettingsData) {
        updateData(block)
    }
}
