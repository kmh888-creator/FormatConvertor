package com.kmh.formatconvertor.model

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AudioFile
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.FolderZip
import androidx.compose.material.icons.rounded.Image
import androidx.compose.material.icons.rounded.Movie
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.ui.graphics.vector.ImageVector

data class FormatCategory(
    val id: String,
    val title: String,
    val formats: List<String>,
    val mimeTypes: Array<String>,
    val icon: ImageVector
) {
    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (other !is FormatCategory) return false
        return id == other.id
    }

    override fun hashCode(): Int = id.hashCode()
}

object FormatRepository {
    val categories: List<FormatCategory> = listOf(
        FormatCategory(
            id = "image",
            title = "图片转换",
            formats = listOf("PNG", "JPG", "JPEG", "WEBP", "BMP", "GIF", "TIFF", "HEIC", "AVIF"),
            mimeTypes = arrayOf("image/*"),
            icon = Icons.Rounded.Image
        ),
        FormatCategory(
            id = "video",
            title = "视频转换",
            formats = listOf("MP4", "MOV", "MKV", "AVI", "FLV", "WEBM", "M4V", "WMV", "3GP"),
            mimeTypes = arrayOf("video/*"),
            icon = Icons.Rounded.Movie
        ),
        FormatCategory(
            id = "audio",
            title = "音频转换",
            formats = listOf("MP3", "WAV", "FLAC", "AAC", "OGG", "M4A", "WMA", "AIFF"),
            mimeTypes = arrayOf("audio/*"),
            icon = Icons.Rounded.AudioFile
        ),
        FormatCategory(
            id = "document",
            title = "文档转换",
            formats = listOf("PDF", "DOC", "DOCX", "XLS", "XLSX", "PPT", "PPTX", "TXT", "MD", "HTML", "CSV"),
            mimeTypes = arrayOf("*/*"),
            icon = Icons.Rounded.Description
        ),
        FormatCategory(
            id = "ebook",
            title = "电子书转换",
            formats = listOf("EPUB", "MOBI", "AZW3", "PDF", "TXT", "FB2"),
            mimeTypes = arrayOf("*/*"),
            icon = Icons.Rounded.MenuBook
        ),
        FormatCategory(
            id = "archive",
            title = "压缩包转换",
            formats = listOf("ZIP", "RAR", "7Z", "TAR", "GZ", "BZ2", "XZ"),
            mimeTypes = arrayOf("*/*"),
            icon = Icons.Rounded.FolderZip
        )
    )
}
