package io.github.allen_s_projects_d.milauncher.calendar.providers

import android.content.Context
import android.content.Intent
import android.graphics.drawable.Drawable
import android.net.Uri
import android.os.Bundle
import io.github.allen_s_projects_d.milauncher.calendar.PluginCalendarEventSerializer
import io.github.allen_s_projects_d.milauncher.ktx.tryStartActivity
import io.github.allen_s_projects_d.milauncher.plugin.config.StorageStrategy
import io.github.allen_s_projects_d.milauncher.search.CalendarEvent
import io.github.allen_s_projects_d.milauncher.search.File
import io.github.allen_s_projects_d.milauncher.search.SavableSearchable
import io.github.allen_s_projects_d.milauncher.search.SearchableSerializer
import io.github.allen_s_projects_d.milauncher.search.UpdatableSearchable
import io.github.allen_s_projects_d.milauncher.search.UpdateResult
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

data class PluginCalendarEvent(
    val id: String,
    val authority: String,
    override val color: Int?,
    override val startTime: Long?,
    override val endTime: Long,
    override val allDay: Boolean,
    override val description: String?,
    override val calendarName: String?,
    override val location: String?,
    override val attendees: List<String>,
    val uri: Uri,
    override val isCompleted: Boolean?,
    override val label: String,
    override val labelOverride: String? = null,
    override val timestamp: Long,
    internal val storageStrategy: StorageStrategy,
    override val updatedSelf: (suspend (SavableSearchable) -> UpdateResult<CalendarEvent>)?,
) : CalendarEvent, UpdatableSearchable<CalendarEvent> {
    override val domain: String = Domain

    override val key: String
        get() = "$domain://$authority:$id"

    override fun overrideLabel(label: String): SavableSearchable {
        return copy(
            labelOverride = label
        )
    }

    override fun launch(context: Context, options: Bundle?): Boolean {
        return context.tryStartActivity(
            Intent(
                Intent.ACTION_VIEW
            ).apply {
                data = uri
                flags = Intent.FLAG_ACTIVITY_NEW_TASK
            }, options
        )
    }

    override fun getSerializer(): SearchableSerializer {
        return PluginCalendarEventSerializer()
    }

    override suspend fun getProviderIcon(context: Context): Drawable? {
        return withContext(Dispatchers.IO) {
            context.packageManager.resolveContentProvider(authority, 0)?.loadIcon(context.packageManager)
        }
    }

    companion object {
        const val Domain = "plugin.calendar"
    }
}