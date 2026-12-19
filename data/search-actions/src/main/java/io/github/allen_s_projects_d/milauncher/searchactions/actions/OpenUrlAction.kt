package io.github.allen_s_projects_d.milauncher.searchactions.actions

import android.content.Context
import android.content.Intent
import android.net.Uri
import io.github.allen_s_projects_d.milauncher.ktx.tryStartActivity
import java.net.URL

data class OpenUrlAction(
    override val label: String,
    val url: Uri,
    override val icon: SearchActionIcon = SearchActionIcon.Website,
    override val iconColor: Int = 0,
    override val customIcon: String? = null,
) : SearchAction {


    override fun start(context: Context) {
        val intent = Intent(Intent.ACTION_VIEW).apply {
            data = url
            flags = Intent.FLAG_ACTIVITY_NEW_TASK
        }
        context.tryStartActivity(intent)
    }
}