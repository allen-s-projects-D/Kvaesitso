package io.github.allen_s_projects_d.milauncher.backup

import java.io.File
import java.io.IOException
import java.io.InputStream
import java.io.OutputStream
import java.nio.file.Files
import java.util.zip.ZipEntry
import java.util.zip.ZipInputStream
import java.util.zip.ZipOutputStream

/**
 * ZIP handling shared by backup and restore. Extraction validates every entry before opening a
 * file, preventing absolute paths, traversal segments, and paths redirected outside the target
 * directory by pre-existing symbolic links.
 */
internal object BackupArchive {

    fun create(sourceDirectory: File, outputStream: OutputStream) {
        val root = sourceDirectory.canonicalFile
        if (!root.isDirectory) {
            throw IOException("Backup source is not a directory")
        }

        ZipOutputStream(outputStream).use { zip ->
            val files = root.walkTopDown()
                .drop(1)
                .toList()
                .sortedBy { it.relativeTo(root).path.replace(File.separatorChar, '/') }

            for (file in files) {
                if (Files.isSymbolicLink(file.toPath())) {
                    throw IOException("Symbolic links cannot be included in a backup")
                }

                val canonical = file.canonicalFile
                if (!canonical.toPath().startsWith(root.toPath())) {
                    throw IOException("Backup source contains a path outside its root")
                }

                val relativePath = file.relativeTo(root).path.replace(File.separatorChar, '/')
                if (relativePath.isBlank()) continue

                if (file.isDirectory) {
                    zip.putNextEntry(ZipEntry("$relativePath/"))
                    zip.closeEntry()
                } else if (file.isFile) {
                    zip.putNextEntry(ZipEntry(relativePath))
                    file.inputStream().use { input -> input.copyTo(zip) }
                    zip.closeEntry()
                } else {
                    throw IOException("Unsupported file type in backup: $relativePath")
                }
            }
        }
    }

    fun extract(inputStream: InputStream, destinationDirectory: File) {
        if (destinationDirectory.exists() && !destinationDirectory.isDirectory) {
            throw IOException("Restore destination is not a directory")
        }
        if (!destinationDirectory.exists() && !destinationDirectory.mkdirs()) {
            throw IOException("Unable to create restore destination")
        }

        val root = destinationDirectory.canonicalFile
        val rootPath = root.toPath()
        val extractedPaths = mutableSetOf<String>()

        ZipInputStream(inputStream).use { zip ->
            while (true) {
                val entry = zip.nextEntry ?: break
                val target = resolveEntry(root, rootPath, entry.name)
                val relativePath = root.toPath().relativize(target.canonicalFile.toPath())
                    .toString()
                    .replace(File.separatorChar, '/')

                if (!extractedPaths.add(relativePath)) {
                    throw IOException("Duplicate path in backup archive: ${entry.name}")
                }

                if (entry.isDirectory || entry.name.endsWith("/")) {
                    if (target.exists() && !target.isDirectory) {
                        throw IOException("Archive directory conflicts with an existing file")
                    }
                    if (!target.exists() && !target.mkdirs()) {
                        throw IOException("Unable to create restore directory")
                    }
                } else {
                    val parent = target.parentFile
                        ?: throw IOException("Archive entry has no parent directory")
                    if (!parent.exists() && !parent.mkdirs()) {
                        throw IOException("Unable to create restore directory")
                    }
                    if (target.exists() && target.isDirectory) {
                        throw IOException("Archive file conflicts with an existing directory")
                    }
                    target.outputStream().use { output -> zip.copyTo(output) }
                }

                zip.closeEntry()
            }
        }
    }

    private fun resolveEntry(root: File, rootPath: java.nio.file.Path, entryName: String): File {
        val normalized = entryName.replace('\\', '/')
        if (
            normalized.isBlank() ||
            normalized.startsWith("/") ||
            Regex("^[A-Za-z]:").containsMatchIn(normalized)
        ) {
            throw IOException("Absolute or empty path in backup archive")
        }

        val segments = normalized.split('/').filter { it.isNotEmpty() }
        if (segments.isEmpty() || segments.any { it == ".." || it == "." }) {
            throw IOException("Path traversal in backup archive")
        }

        val target = File(root, segments.joinToString(File.separator)).canonicalFile
        val targetPath = target.toPath()
        if (!targetPath.startsWith(rootPath) || targetPath == rootPath) {
            throw IOException("Archive entry escapes restore directory")
        }
        return target
    }
}
