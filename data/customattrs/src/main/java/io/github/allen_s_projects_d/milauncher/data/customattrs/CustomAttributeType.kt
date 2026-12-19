package io.github.allen_s_projects_d.milauncher.data.customattrs

enum class CustomAttributeType(val value: String) {
    Icon("icon"),
    Label("label"),
    Tag("tag");

    companion object {
        internal fun fromValue(value: String): CustomAttributeType {
            return values().first { it.value == value }
        }
    }
}