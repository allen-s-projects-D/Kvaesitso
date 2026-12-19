package io.github.allen_s_projects_d.milauncher.search

import android.content.Context

interface Website: SavableSearchable {

    val url: String
    val description: String?
    val imageUrl: String?
    val faviconUrl: String?
    val color: Int?

    override val preferDetailsOverLaunch: Boolean
        get() = false

    val canShare: Boolean
    fun share(context: Context) {}
}