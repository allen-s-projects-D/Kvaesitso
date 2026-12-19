package io.github.allen_s_projects_d.milauncher.sdk.permissions

import kotlinx.serialization.Serializable

@Serializable
internal data class PermissionData(
    val granted: Set<String> = emptySet(),
)