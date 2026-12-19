package io.github.allen_s_projects_d.milauncher.backup

import android.content.Context
import android.net.Uri
import android.os.Build
import android.util.Log
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.IOException
import java.util.zip.ZipInputStream

class BackupManager(
    private val context: Context,
    private val components: List<Backupable>,
) {

    /**
     * Create a backup archive. Component failures are isolated so a damaged optional component
     * cannot prevent the rest of the launcher's data from being saved.
     */
    suspend fun backup(uri: Uri) = withContext(Dispatchers.IO) {
        val packageInfo = context.packageManager.getPackageInfo(context.packageName, 0)
        val outputStream = context.contentResolver.openOutputStream(uri)
            ?: throw IOException("Unable to open backup destination")

        outputStream.use { output ->
            val backupDir = File(context.cacheDir, "backup")
            resetDirectory(backupDir)

            BackupMetadata(
                appVersionName = packageInfo.versionName ?: "",
                timestamp = System.currentTimeMillis(),
                deviceName = Build.MODEL,
                format = BackupFormat,
            ).writeToFile(File(backupDir, "meta"))

            runBackupableComponents(
                components = components,
                action = { component -> component.backup(backupDir) },
                onFailure = { component, error ->
                    Log.e(TAG, "Failed to back up ${component::class.java.name}", error)
                },
            )

            BackupArchive.create(backupDir, output)
        }
    }

    /**
     * Restore an archive. Extraction and cancellation errors are propagated to the caller;
     * individual component restore failures are logged and do not block other components.
     */
    suspend fun restore(uri: Uri) = withContext(Dispatchers.IO) {
        val inputStream = context.contentResolver.openInputStream(uri)
            ?: throw IOException("Unable to open backup source")

        val restoreDir = File(context.cacheDir, "restore")
        resetDirectory(restoreDir)
        inputStream.use { BackupArchive.extract(it, restoreDir) }

        runBackupableComponents(
            components = components,
            action = { component -> component.restore(restoreDir) },
            onFailure = { component, error ->
                Log.e(TAG, "Failed to restore ${component::class.java.name}", error)
            },
        )
    }

    suspend fun readBackupMeta(uri: Uri): BackupMetadata? = withContext(Dispatchers.IO) {
        try {
            val inputStream = context.contentResolver.openInputStream(uri)
                ?: return@withContext null
            ZipInputStream(inputStream).use { zipStream ->
                var entry = zipStream.nextEntry
                while (entry != null) {
                    if (entry.name == "meta" && !entry.isDirectory) {
                        return@withContext BackupMetadata.fromInputStream(zipStream)
                    }
                    zipStream.closeEntry()
                    entry = zipStream.nextEntry
                }
            }
        } catch (error: IOException) {
            Log.e(TAG, "Failed to read backup metadata", error)
        } catch (error: SecurityException) {
            Log.e(TAG, "Failed to read backup metadata", error)
        }
        null
    }

    fun checkCompatibility(meta: BackupMetadata): BackupCompatibility =
        checkBackupCompatibility(meta.format, BackupFormat)

    private fun resetDirectory(directory: File) {
        if (directory.exists() && !directory.deleteRecursively()) {
            throw IOException("Unable to clear backup working directory")
        }
        if (!directory.mkdirs() && !directory.isDirectory) {
            throw IOException("Unable to create backup working directory")
        }
    }

    companion object {
        private const val TAG = "BackupManager"

        /**
         * Format changelog:
         * - 1.5: added `weight` to favorites
         * - 1.9: migrate from proto to json data store
         */
        internal const val BackupFormat = "1.9"
    }
}

enum class BackupCompatibility {
    /** Fully compatible and can be fully restored. */
    Compatible,

    /** The major schema version is incompatible. */
    Incompatible,

    /** The major version is compatible, but some components may use a different format. */
    PartiallyCompatible,
}

/**
 * Compare two strict major.minor format versions without requiring an Android Context.
 */
internal fun checkBackupCompatibility(
    backupFormat: String,
    currentFormat: String,
): BackupCompatibility {
    val versionPattern = Regex("^(\\d+)\\.(\\d+)$")
    val backupVersion = versionPattern.matchEntire(backupFormat) ?: return BackupCompatibility.Incompatible
    val currentVersion = versionPattern.matchEntire(currentFormat) ?: return BackupCompatibility.Incompatible

    val backupMajor = backupVersion.groupValues[1].toIntOrNull()
        ?: return BackupCompatibility.Incompatible
    val backupMinor = backupVersion.groupValues[2].toIntOrNull()
        ?: return BackupCompatibility.Incompatible
    val currentMajor = currentVersion.groupValues[1].toIntOrNull()
        ?: return BackupCompatibility.Incompatible
    val currentMinor = currentVersion.groupValues[2].toIntOrNull()
        ?: return BackupCompatibility.Incompatible

    if (backupMajor != currentMajor) return BackupCompatibility.Incompatible
    return if (backupMinor == currentMinor) {
        BackupCompatibility.Compatible
    } else {
        BackupCompatibility.PartiallyCompatible
    }
}
