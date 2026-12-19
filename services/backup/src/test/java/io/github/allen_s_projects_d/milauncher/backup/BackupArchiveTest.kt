package io.github.allen_s_projects_d.milauncher.backup

import org.junit.Assert
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import java.io.ByteArrayInputStream
import java.io.ByteArrayOutputStream
import java.io.File
import java.io.IOException
import java.util.zip.ZipEntry
import java.util.zip.ZipOutputStream

class BackupArchiveTest {

    @get:Rule
    val temporaryFolder = TemporaryFolder()

    @Test
    fun createsAndExtractsNestedFilesAndEmptyDirectories() {
        val source = temporaryFolder.newFolder("source")
        val nested = source.resolve("settings/themes")
        Assert.assertTrue(nested.mkdirs())
        source.resolve("settings/search.json").writeText("{\"enabled\":true}")
        nested.resolve("empty.marker").writeText("theme")
        source.resolve("empty-folder").mkdir()

        val bytes = ByteArrayOutputStream()
        BackupArchive.create(source, bytes)

        val restored = temporaryFolder.newFolder("restored")
        BackupArchive.extract(ByteArrayInputStream(bytes.toByteArray()), restored)

        Assert.assertEquals("{\"enabled\":true}", restored.resolve("settings/search.json").readText())
        Assert.assertEquals("theme", restored.resolve("settings/themes/empty.marker").readText())
        Assert.assertTrue(restored.resolve("empty-folder").isDirectory)
    }

    @Test
    fun rejectsParentDirectoryTraversal() {
        val destination = temporaryFolder.newFolder("restore-parent")
        val outside = File(destination.parentFile, "escaped.txt")

        Assert.assertThrows(IOException::class.java) {
            BackupArchive.extract(zipWithEntry("../escaped.txt", "owned"), destination)
        }
        Assert.assertFalse(outside.exists())
    }

    @Test
    fun rejectsAbsolutePaths() {
        val destination = temporaryFolder.newFolder("restore-absolute")
        Assert.assertThrows(IOException::class.java) {
            BackupArchive.extract(zipWithEntry("/tmp/escaped.txt", "owned"), destination)
        }
    }

    @Test
    fun rejectsWindowsStyleTraversal() {
        val destination = temporaryFolder.newFolder("restore-windows")
        Assert.assertThrows(IOException::class.java) {
            BackupArchive.extract(zipWithEntry("..\\escaped.txt", "owned"), destination)
        }
    }

    @Test
    fun rejectsEntriesThatResolveThroughAnExistingSymlink() {
        val destination = temporaryFolder.newFolder("restore-symlink")
        val outside = temporaryFolder.newFolder("outside")
        val link = destination.resolve("redirect")
        try {
            java.nio.file.Files.createSymbolicLink(link.toPath(), outside.toPath())
        } catch (_: UnsupportedOperationException) {
            return
        } catch (_: SecurityException) {
            return
        }

        Assert.assertThrows(IOException::class.java) {
            BackupArchive.extract(zipWithEntry("redirect/escaped.txt", "owned"), destination)
        }
        Assert.assertFalse(outside.resolve("escaped.txt").exists())
    }

    @Test
    fun emptyArchiveRestoresAsAnEmptyDirectory() {
        val bytes = ByteArrayOutputStream()
        BackupArchive.create(temporaryFolder.newFolder("empty-source"), bytes)
        val restored = temporaryFolder.newFolder("empty-restore")

        BackupArchive.extract(ByteArrayInputStream(bytes.toByteArray()), restored)

        Assert.assertEquals(0, restored.listFiles()?.size ?: -1)
    }

    private fun zipWithEntry(name: String, content: String): ByteArrayInputStream {
        val bytes = ByteArrayOutputStream()
        ZipOutputStream(bytes).use { zip ->
            zip.putNextEntry(ZipEntry(name))
            zip.write(content.toByteArray())
            zip.closeEntry()
        }
        return ByteArrayInputStream(bytes.toByteArray())
    }
}
