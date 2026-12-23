import Foundation
import UniformTypeIdentifiers

struct FormatCategory: Identifiable, Hashable {
    let id: String
    let title: String
    let symbolName: String
    let formats: [String]
    let contentTypes: [UTType]
}

enum FormatCatalog {
    static let categories: [FormatCategory] = [
        FormatCategory(
            id: "image",
            title: "图片转换",
            symbolName: "photo",
            formats: ["PNG", "JPG", "JPEG", "WEBP", "BMP", "GIF", "TIFF", "HEIC", "AVIF"],
            contentTypes: [.image]
        ),
        FormatCategory(
            id: "video",
            title: "视频转换",
            symbolName: "film",
            formats: ["MP4", "MOV", "MKV", "AVI", "FLV", "WEBM", "M4V", "WMV", "3GP"],
            contentTypes: [.movie]
        ),
        FormatCategory(
            id: "audio",
            title: "音频转换",
            symbolName: "music.note",
            formats: ["MP3", "WAV", "FLAC", "AAC", "OGG", "M4A", "WMA", "AIFF"],
            contentTypes: [.audio]
        ),
        FormatCategory(
            id: "document",
            title: "文档转换",
            symbolName: "doc.text",
            formats: ["PDF", "DOC", "DOCX", "XLS", "XLSX", "PPT", "PPTX", "TXT", "MD", "HTML", "CSV"],
            contentTypes: [.item]
        ),
        FormatCategory(
            id: "ebook",
            title: "电子书转换",
            symbolName: "book",
            formats: ["EPUB", "MOBI", "AZW3", "PDF", "TXT", "FB2"],
            contentTypes: [.item]
        ),
        FormatCategory(
            id: "archive",
            title: "压缩包转换",
            symbolName: "archivebox",
            formats: ["ZIP", "RAR", "7Z", "TAR", "GZ", "BZ2", "XZ"],
            contentTypes: [.archive, .item]
        )
    ]

    static func category(id: String?) -> FormatCategory {
        categories.first { $0.id == id } ?? categories[0]
    }
}
