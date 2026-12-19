package io.github.allen_s_projects_d.milauncher.nextcloud

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

data class NcUser(
    val displayName: String,
    val username: String
)

