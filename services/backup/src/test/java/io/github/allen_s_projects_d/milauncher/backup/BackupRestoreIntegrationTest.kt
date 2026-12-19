package io.github.allen_s_projects_d.milauncher.backup

import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import java.io.ByteArrayInputStream
import java.io.ByteArrayOutputStream
import java.io.File
import java.io.IOException
import java.util.zip.CRC32
import java.util.zip.ZipEntry
import java.util.zip.ZipOutputStream

class BackupRestoreIntegrationTest {

    @get:Rule
    val temporaryFolder = TemporaryFolder()

    @Test
    fun multipleBackupComponentsRoundTripThroughTheArchive() = runBlocking {
        val components = listOf(
            SnapshotComponent("colors", "dark"),
            SnapshotComponent("gestures", "swipe-up=widgets"),
            SnapshotComponent("widgets", "clock,weather,notes"),
        )
        val source = temporaryFolder.newFolder("backup-source")
        val errors = mutableListOf<String>()

        runBackupableComponents(
            components = components,
            action = { it.backup(source) },
            onFailure = { _, _ -> errors += "failed" },
        )

        val archiveBytes = ByteArrayOutputStream().also {
            BackupArchive.create(source, it)
        }.toByteArray()

        val restoreDirectory = temporaryFolder.newFolder("restore-destination")
        BackupArchive.extract(ByteArrayInputStream(archiveBytes), restoreDirectory)

        val restoredComponents = listOf(
            SnapshotComponent("colors", "default"),
            SnapshotComponent("gestures", "default"),
            SnapshotComponent("widgets", "default"),
        )
        runBackupableComponents(
            components = restoredComponents,
            action = { it.restore(restoreDirectory) },
            onFailure = { _, _ -> errors += "failed" },
        )

        assertTrue("No component should fail: $errors", errors.isEmpty())
        assertEquals(
            listOf("dark", "swipe-up=widgets", "clock,weather,notes"),
            restoredComponents.map { it.value },
        )
    }

    @Test
    fun interruptedArchiveDoesNotStartAnyComponentRestore() {
        val destination = temporaryFolder.newFolder("interrupted-restore")
        val restored = mutableListOf<String>()
        val components = listOf(
            SnapshotComponent("colors", "unchanged", restored),
            SnapshotComponent("widgets", "unchanged", restored),
        )
        val interruptedArchive = truncatedStoredArchive()

        assertThrows(IOException::class.java) {
            BackupArchive.extract(ByteArrayInputStream(interruptedArchive), destination)
            runBlocking {
                runBackupableComponents(
                    components = components,
                    action = { it.restore(destination) },
                    onFailure = { _, _ -> },
                )
            }
        }

        assertTrue("Components must not run after an incomplete extraction", restored.isEmpty())
    }

    private fun truncatedStoredArchive(): ByteArray {
        val contents = ByteArray(32 * 1024) { (it % 251).toByte() }
        val crc = CRC32().apply { update(contents) }
        val bytes = ByteArrayOutputStream()

        ZipOutputStream(bytes).use { zip ->
            val entry = ZipEntry("partial-state").apply {
                method = ZipEntry.STORED
                size = contents.size.toLong()
                compressedSize = contents.size.toLong()
                this.crc = crc.value
            }
            zip.putNextEntry(entry)
            zip.write(contents)
            zip.closeEntry()
        }

        val completeArchive = bytes.toByteArray()
        return completeArchive.copyOf(completeArchive.size - contents.size / 2)
    }

    private class SnapshotComponent(
        val name: String,
        var value: String,
        private val restored: MutableList<String> = mutableListOf(),
    ) : Backupable {
        override suspend fun backup(toDir: File) {
            File(toDir, "$name.snapshot").writeText(value)
        }

        override suspend fun restore(fromDir: File) {
            value = File(fromDir, "$name.snapshot").readText()
            restored += name
        }
    }
}
