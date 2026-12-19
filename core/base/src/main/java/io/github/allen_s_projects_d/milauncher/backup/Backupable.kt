package io.github.allen_s_projects_d.milauncher.backup

import java.io.File

interface Backupable {
    suspend fun backup(toDir: File)
    suspend fun restore(fromDir: File)
}