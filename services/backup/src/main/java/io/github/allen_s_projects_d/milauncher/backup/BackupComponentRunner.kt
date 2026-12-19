package io.github.allen_s_projects_d.milauncher.backup

import kotlinx.coroutines.CancellationException

/**
 * Run backup components independently. A broken component is reported and skipped, while
 * cancellation is always propagated so callers can stop a backup or restore promptly.
 */
internal suspend fun runBackupableComponents(
    components: List<Backupable>,
    action: suspend (Backupable) -> Unit,
    onFailure: (Backupable, Exception) -> Unit,
) {
    for (component in components) {
        try {
            action(component)
        } catch (error: CancellationException) {
            throw error
        } catch (error: Exception) {
            onFailure(component, error)
        }
    }
}
