package io.github.allen_s_projects_d.milauncher.ktx

inline fun <T> Result<T>.orRunCatching(block: () -> T): Result<T> = this.fold(
    onSuccess = { this },
    onFailure = { runCatching { block() } }
)
