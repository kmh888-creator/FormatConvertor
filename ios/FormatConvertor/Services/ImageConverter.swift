import Foundation
import UIKit
import ImageIO
import UniformTypeIdentifiers

enum ImageConverter {
    private static let supportedTargets: Set<String> = ["JPG", "JPEG", "PNG", "HEIC"]

    static func convert(input: URL, target: String) async throws -> ConversionOutput {
        let targetUppercased = target.uppercased()
        guard supportedTargets.contains(targetUppercased) else {
            throw ConversionError.unsupported(
                "当前 iOS 内置图片引擎支持导出 JPG、PNG、HEIC；\(target) 编码可通过扩展转换器接入。"
            )
        }

        return try await Task.detached(priority: .userInitiated) {
            guard let image = UIImage(contentsOfFile: input.path) else {
                throw ConversionError.readFailed
            }

            let data: Data?
            let fileExtension: String
            let contentType: UTType

            switch targetUppercased {
            case "JPG", "JPEG":
                data = flattenedOnWhite(image).jpegData(compressionQuality: 0.92)
                fileExtension = "jpg"
                contentType = .jpeg
            case "PNG":
                data = image.pngData()
                fileExtension = "png"
                contentType = .png
            case "HEIC":
                data = try heicData(from: image)
                fileExtension = "heic"
                contentType = .heic
            default:
                throw ConversionError.writeFailed
            }

            guard let data, !data.isEmpty else {
                throw ConversionError.writeFailed
            }

            let directory = FileManager.default.temporaryDirectory
                .appendingPathComponent("Converted", isDirectory: true)
            try FileManager.default.createDirectory(at: directory, withIntermediateDirectories: true)

            let outputURL = directory
                .appendingPathComponent("format_convertor_\(Int(Date().timeIntervalSince1970))")
                .appendingPathExtension(fileExtension)

            try data.write(to: outputURL, options: .atomic)
            return ConversionOutput(url: outputURL, contentType: contentType)
        }.value
    }

    private static func flattenedOnWhite(_ image: UIImage) -> UIImage {
        guard image.cgImage?.alphaInfo != .none else { return image }
        let renderer = UIGraphicsImageRenderer(size: image.size)
        return renderer.image { context in
            UIColor.white.setFill()
            context.fill(CGRect(origin: .zero, size: image.size))
            image.draw(in: CGRect(origin: .zero, size: image.size))
        }
    }

    private static func heicData(from image: UIImage) throws -> Data {
        guard let cgImage = image.cgImage else {
            throw ConversionError.readFailed
        }

        let mutableData = NSMutableData()
        guard let destination = CGImageDestinationCreateWithData(
            mutableData,
            UTType.heic.identifier as CFString,
            1,
            nil
        ) else {
            throw ConversionError.writeFailed
        }

        let options: [CFString: Any] = [
            kCGImageDestinationLossyCompressionQuality: 0.92
        ]
        CGImageDestinationAddImage(destination, cgImage, options as CFDictionary)

        guard CGImageDestinationFinalize(destination) else {
            throw ConversionError.writeFailed
        }
        return mutableData as Data
    }
}
