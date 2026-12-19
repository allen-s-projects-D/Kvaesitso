package io.github.allen_s_projects_d.milauncher.searchactions.builders

import android.content.Context
import io.github.allen_s_projects_d.milauncher.ktx.isAtLeastApiLevel
import io.github.allen_s_projects_d.milauncher.profiles.Profile
import io.github.allen_s_projects_d.milauncher.profiles.ProfileManager
import io.github.allen_s_projects_d.milauncher.search.ResultScore
import io.github.allen_s_projects_d.milauncher.searchactions.R
import io.github.allen_s_projects_d.milauncher.searchactions.TextClassificationResult
import io.github.allen_s_projects_d.milauncher.searchactions.actions.PrivateSpaceLockAction
import io.github.allen_s_projects_d.milauncher.searchactions.actions.SearchAction
import io.github.allen_s_projects_d.milauncher.searchactions.actions.SearchActionIcon
import org.koin.core.component.KoinComponent
import org.koin.core.component.inject

class PrivateSpaceLockActionBuilder(
    override val label: String,
) : SearchActionBuilder, KoinComponent {

    private val profileManager: ProfileManager by inject()

    constructor(context: Context) : this(context.getString(R.string.search_query_private_space))

    override val key = "private_space"
    override val icon = SearchActionIcon.PrivateSpace

    override fun build(context: Context, classifiedQuery: TextClassificationResult): SearchAction? {
        if (!isAtLeastApiLevel(35)) return null

        val privateProfile = profileManager.getProfile(Profile.Type.Private) ?: return null
        val profileState = profileManager.getCurrentProfileState(privateProfile) ?: return null

        val keyword = context.getString(R.string.search_query_private_space).lowercase()
        if (keyword != classifiedQuery.text.trim().lowercase()) return null

        return PrivateSpaceLockAction(
            label = context.getString(
                if (profileState.locked) R.string.search_action_private_space_unlock
                else R.string.search_action_private_space_lock
            ),
            isLocked = profileState.locked,
            profile = privateProfile,
            profileManager = profileManager,
        )
    }
}
