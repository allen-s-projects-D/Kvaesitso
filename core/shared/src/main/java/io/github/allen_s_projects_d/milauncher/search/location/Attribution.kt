package io.github.allen_s_projects_d.milauncher.search.location

import android.net.Uri
import io.github.allen_s_projects_d.milauncher.serialization.UriSerializer
import kotlinx.serialization.Serializable

@Serializable
data class Attribution(
    val text: String? = null,
    @Serializable(with = UriSerializer::class)
    val iconUrl: Uri? = null,
    val url: String? = null,
)