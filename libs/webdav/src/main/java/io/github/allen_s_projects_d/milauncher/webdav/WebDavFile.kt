package io.github.allen_s_projects_d.milauncher.webdav

data class WebDavFile(
        val name: String,
        val id: Long,
        val url: String,
        val isDirectory: Boolean,
        val mimeType: String,
        val size: Long,
        val owner: String?
)