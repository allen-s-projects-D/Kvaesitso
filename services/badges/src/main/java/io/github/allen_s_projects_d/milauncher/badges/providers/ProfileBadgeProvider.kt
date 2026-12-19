package io.github.allen_s_projects_d.milauncher.badges.providers

import io.github.allen_s_projects_d.milauncher.badges.Badge
import io.github.allen_s_projects_d.milauncher.badges.BadgeIcon
import io.github.allen_s_projects_d.milauncher.badges.R
import io.github.allen_s_projects_d.milauncher.profiles.Profile
import io.github.allen_s_projects_d.milauncher.profiles.ProfileManager
import io.github.allen_s_projects_d.milauncher.search.AppShortcut
import io.github.allen_s_projects_d.milauncher.search.Application
import io.github.allen_s_projects_d.milauncher.search.Searchable
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import org.koin.core.component.KoinComponent
import org.koin.core.component.inject

class ProfileBadgeProvider : BadgeProvider, KoinComponent {
    private val profileManager: ProfileManager by inject()

    override fun getBadge(searchable: Searchable): Flow<Badge?> = flow {
        val userHandle = when (searchable) {
            is Application -> searchable.user
            is AppShortcut -> searchable.user
            else -> null
        }
        if (userHandle != null) {
            emitAll(
                profileManager.getProfileByUserHandle(userHandle).map {
                    when (it?.type) {
                        Profile.Type.Work -> WorkProfile
                        Profile.Type.Private -> PrivateProfile
                        else -> null
                    }
                }
            )
        } else {
            emit(null)
        }
    }

    companion object {
        private val WorkProfile = Badge(
            icon = BadgeIcon(R.drawable.enterprise_20px)
        )

        private val PrivateProfile = Badge(
            icon = BadgeIcon(R.drawable.encrypted_20px)
        )
    }
}