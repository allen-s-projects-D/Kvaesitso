package io.github.allen_s_projects_d.milauncher.ktx

inline fun <T> T?.or(block: () -> T?): T? = this ?: block()
