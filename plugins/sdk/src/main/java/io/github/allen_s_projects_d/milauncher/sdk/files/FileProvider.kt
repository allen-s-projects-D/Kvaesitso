package io.github.allen_s_projects_d.milauncher.sdk.files

import android.database.Cursor
import android.net.Uri
import android.os.Bundle
import io.github.allen_s_projects_d.milauncher.plugin.PluginType
import io.github.allen_s_projects_d.milauncher.plugin.config.QueryPluginConfig
import io.github.allen_s_projects_d.milauncher.plugin.contracts.FilePluginContract.FileColumns
import io.github.allen_s_projects_d.milauncher.plugin.data.buildCursor
import io.github.allen_s_projects_d.milauncher.plugin.data.get
import io.github.allen_s_projects_d.milauncher.sdk.base.StringPluginProvider
import io.github.allen_s_projects_d.milauncher.search.file.FileMetadata
import io.github.allen_s_projects_d.milauncher.search.file.FileMetadata.Dimensions
import java.time.Instant
import java.time.Year
import java.time.ZonedDateTime
import kotlin.time.Duration.Companion.milliseconds

abstract class FileProvider(
    config: QueryPluginConfig,
) : StringPluginProvider<File>(config) {

    final override fun getPluginType(): PluginType {
        return PluginType.FileSearch
    }

    override fun List<File>.toCursor(): Cursor {
        return buildCursor(FileColumns, this) {
            put(FileColumns.Id, it.id)
            put(FileColumns.DisplayName, it.displayName)
            put(FileColumns.MimeType, it.mimeType)
            put(FileColumns.Size, it.size)
            put(FileColumns.Path, it.path)
            put(FileColumns.ContentUri, it.uri.toString())
            put(FileColumns.ThumbnailUri, it.thumbnailUri?.toString())
            put(FileColumns.IsDirectory, it.isDirectory)
            put(FileColumns.Owner, it.owner)
            put(FileColumns.MetaTitle, it.metadata.title)
            put(FileColumns.MetaArtist, it.metadata.artist)
            put(FileColumns.MetaAlbum, it.metadata.album)
            put(FileColumns.MetaDuration, it.metadata.duration?.inWholeMilliseconds)
            put(FileColumns.MetaYear, it.metadata.year?.value)
            put(FileColumns.MetaDate, it.metadata.date?.toEpochSecond())
            put(FileColumns.MetaWidth, it.metadata.dimensions?.width)
            put(FileColumns.MetaHeight, it.metadata.dimensions?.height)
            put(FileColumns.MetaLocation, it.metadata.location)
            put(FileColumns.MetaAppName, it.metadata.appName)
            put(FileColumns.MetaAppPackageName, it.metadata.appPackageName)
        }
    }

    override fun Bundle.toResult(): File? {
        return File(
            id = get(FileColumns.Id) ?: return null,
            displayName = get(FileColumns.DisplayName) ?: return null,
            mimeType = get(FileColumns.MimeType) ?: return null,
            size = get(FileColumns.Size) ?: 0L,
            path = get(FileColumns.Path),
            uri = get(FileColumns.ContentUri)?.let { Uri.parse(it) } ?: return null,
            thumbnailUri = get(FileColumns.ThumbnailUri)?.let { Uri.parse(it) },
            isDirectory = get(FileColumns.IsDirectory) == true,
            owner = get(FileColumns.Owner),
            metadata = FileMetadata(
                title = get(FileColumns.MetaTitle),
                artist = get(FileColumns.MetaArtist),
                album = get(FileColumns.MetaAlbum),
                duration = get(FileColumns.MetaDuration)?.milliseconds,
                year = get(FileColumns.MetaYear)?.let { Year.of(it) },
                date = get(FileColumns.MetaDate)?.let { ZonedDateTime.from(Instant.ofEpochSecond(it)) },
                dimensions = run {
                    val width = get(FileColumns.MetaWidth)
                    val height = get(FileColumns.MetaHeight)
                    if (width != null && height != null) {
                        Dimensions(width, height)
                    } else {
                        null
                    }
                },
                location = get(FileColumns.MetaLocation),
                appName = get(FileColumns.MetaAppName),
                appPackageName = get(FileColumns.MetaAppPackageName),
            ),
        )
    }
}