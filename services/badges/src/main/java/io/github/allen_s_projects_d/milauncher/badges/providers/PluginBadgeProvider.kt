package io.github.allen_s_projects_d.milauncher.badges.providers

import android.content.Context
import io.github.allen_s_projects_d.milauncher.badges.Badge
import io.github.allen_s_projects_d.milauncher.badges.BadgeIcon
import io.github.allen_s_projects_d.milauncher.badges.MutableBadge
import io.github.allen_s_projects_d.milauncher.search.SavableSearchable
import io.github.allen_s_projects_d.milauncher.search.Searchable
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOf

class PluginBadgeProvider(private val context: Context): BadgeProvider {
    override fun getBadge(searchable: Searchable): Flow<Badge?> {
        if (searchable !is SavableSearchable) return flowOf(null)
        return flow {
            emit(null)
            val icon = searchable.getProviderIcon(context)
            if (icon != null) {
                emit(MutableBadge(icon = BadgeIcon(icon)))
            }
        }
    }
}