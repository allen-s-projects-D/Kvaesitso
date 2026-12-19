package io.github.allen_s_projects_d.milauncher.badges.providers

import android.content.Context
import io.github.allen_s_projects_d.milauncher.badges.Badge
import io.github.allen_s_projects_d.milauncher.badges.BadgeIcon
import io.github.allen_s_projects_d.milauncher.badges.MutableBadge
import io.github.allen_s_projects_d.milauncher.search.File
import io.github.allen_s_projects_d.milauncher.search.Searchable
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf

class CloudBadgeProvider(
    private val context: Context
) : BadgeProvider {
    override fun getBadge(searchable: Searchable): Flow<Badge?> {
        if (searchable is File) {
            val iconResId = searchable.providerIconRes
            if (iconResId != null) {
                return flowOf(MutableBadge(icon = BadgeIcon(context.getDrawable(iconResId)!!)))
            }
        }
        return flowOf(null)
    }
}