package io.github.allen_s_projects_d.milauncher.badges.providers

import io.github.allen_s_projects_d.milauncher.badges.Badge
import io.github.allen_s_projects_d.milauncher.badges.BadgeIcon
import io.github.allen_s_projects_d.milauncher.badges.MutableBadge
import io.github.allen_s_projects_d.milauncher.badges.R
import io.github.allen_s_projects_d.milauncher.search.Application
import io.github.allen_s_projects_d.milauncher.search.Searchable
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf
import org.koin.core.component.KoinComponent

class SuspendedAppsBadgeProvider : BadgeProvider, KoinComponent {

    override fun getBadge(searchable: Searchable): Flow<Badge?> {
        return if (searchable is Application && searchable.isSuspended) {
            flowOf(MutableBadge(icon = BadgeIcon(R.drawable.hourglass_bottom_20px)))
        } else {
            flowOf(null)
        }
    }
}