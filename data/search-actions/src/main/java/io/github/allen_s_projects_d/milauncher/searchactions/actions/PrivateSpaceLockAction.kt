package io.github.allen_s_projects_d.milauncher.searchactions.actions

import android.content.Context
import io.github.allen_s_projects_d.milauncher.ktx.isAtLeastApiLevel
import io.github.allen_s_projects_d.milauncher.profiles.Profile
import io.github.allen_s_projects_d.milauncher.profiles.ProfileManager

data class PrivateSpaceLockAction(
    override val label: String,
    val isLocked: Boolean,
    val profile: Profile,
    val profileManager: ProfileManager,
) : SearchAction {
    override val icon = SearchActionIcon.PrivateSpace
    override val iconColor = 0
    override val customIcon = null

    override fun start(context: Context) {
        if (isAtLeastApiLevel(28)) {
            if (isLocked) {
                profileManager.unlockProfile(profile)
            } else {
                profileManager.lockProfile(profile)
            }
        }
    }
}
