package io.github.allen_s_projects_d.milauncher.searchactions.actions

import android.content.Context
import android.content.Intent
import android.net.Uri
import io.github.allen_s_projects_d.milauncher.ktx.tryStartActivity
import io.github.allen_s_projects_d.milauncher.searchactions.R

data class CallAction(
    override val label: String,
    val number: String,
): SearchAction {

    override val icon: SearchActionIcon = SearchActionIcon.Phone
    override val iconColor: Int = 0
    override val customIcon: String? = null

    override fun start(context: Context) {
        val intent = Intent(Intent.ACTION_DIAL).apply {
            data = Uri.parse("tel:$number")
        }
        context.tryStartActivity(intent)
    }
}