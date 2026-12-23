import Foundation
import UniformTypeIdentifiers

struct ConversionOutput: Equatable {
    let url: URL
    let contentType: UTType

    var fileName: String { url.lastPathComponent }
}

enum ConversionError: LocalizedError {
    case noInput
    case sameFormat
    case unsupported(String)
    case readFailed
    case writeFailed

    var errorDescription: String? {
        switch self {
        case .noInput:
            return "请先导入需要转换的文件。"
        case .sameFormat:
            return "源格式与目标格式相同，请选择不同格式。"
        case .unsupported(let detail):
            return detail
        case .readFailed:
            return "无法读取输入文件。"
        case .writeFailed:
            return "转换结果写出失败。"
        }
    }
}

enum ConverterRegistry {
    static func convert(
        category: FormatCategory,
        source: String,
        target: String,
        input: URL
    ) async throws -> ConversionOutput {
        guard source.caseInsensitiveCompare(target) != .orderedSame else {
            throw ConversionError.sameFormat
        }

        switch category.id {
        case "image":
            return try await ImageConverter.convert(input: input, target: target)
        default:
            throw ConversionError.unsupported(
                "当前开源版本已搭建 \(category.title)格式表与转换接口；\(source) → \(target) 可接入 AVFoundation、FFmpeg 或文档转换服务。"
            )
        }
    }
}
