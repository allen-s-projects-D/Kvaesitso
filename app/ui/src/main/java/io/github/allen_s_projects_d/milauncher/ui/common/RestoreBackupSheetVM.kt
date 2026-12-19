package io.github.allen_s_projects_d.milauncher.ui.common

import android.net.Uri
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import io.github.allen_s_projects_d.milauncher.backup.BackupCompatibility
import io.github.allen_s_projects_d.milauncher.backup.BackupManager
import io.github.allen_s_projects_d.milauncher.backup.BackupMetadata
import kotlinx.coroutines.launch
import org.koin.core.component.KoinComponent
import org.koin.core.component.inject

class RestoreBackupSheetVM : ViewModel(), KoinComponent {

    private val backupManager: BackupManager by inject()

    private var restoreUri: Uri? = null

    val state = mutableStateOf(RestoreBackupState.Parsing)
    val metadata = mutableStateOf<BackupMetadata?>(null)
    val compatibility = mutableStateOf<BackupCompatibility?>(null)

    fun setInputUri(uri: Uri) {
        restoreUri = uri
        state.value = RestoreBackupState.Parsing
        viewModelScope.launch {
            val metadata = backupManager.readBackupMeta(uri)
            if (metadata == null) {
                state.value = RestoreBackupState.InvalidFile
            } else {
                state.value = RestoreBackupState.Ready
                compatibility.value = backupManager.checkCompatibility(metadata)
            }
            this@RestoreBackupSheetVM.metadata.value = metadata
        }
    }

    fun restore() {
        val uri = restoreUri ?: return

        viewModelScope.launch {
            state.value = RestoreBackupState.Restoring
            backupManager.restore(uri)
            state.value = RestoreBackupState.Restored
        }
    }
}

enum class RestoreBackupState {
    Parsing,
    InvalidFile,
    Ready,
    Restoring,
    Restored,
}