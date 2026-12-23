import Foundation
import SwiftUI
import UniformTypeIdentifiers

@MainActor
final class ConversionManager: ObservableObject {
    @Published var categoryID: String = FormatCatalog.categories[0].id
    @Published var sourceFormat: String = FormatCatalog.categories[0].formats[0]
    @Published var targetFormat: String = FormatCatalog.categories[0].formats[1]
    @Published var importedURL: URL?
    @Published var importedName = "尚未导入文件"
    @Published var output: ConversionOutput?
    @Published var statusMessage = "导入文件后选择目标格式，即可开始转换。"
    @Published var isBusy = false

    var category: FormatCategory {
        FormatCatalog.category(id: categoryID)
    }

    func selectCategory(_ category: FormatCategory) {
        categoryID = category.id
        sourceFormat = category.formats.first ?? ""
        targetFormat = category.formats.dropFirst().first ?? sourceFormat
        importedURL = nil
        output = nil
        importedName = "尚未导入文件"
        statusMessage = "已切换到\(category.title)。"
    }

    func swapFormats() {
        let oldSource = sourceFormat
        sourceFormat = targetFormat
        targetFormat = oldSource
    }

    func selectSource(_ format: String) {
        if format == targetFormat {
            targetFormat = sourceFormat
        }
        sourceFormat = format
    }

    func selectTarget(_ format: String) {
        if format == sourceFormat {
            sourceFormat = targetFormat
        }
        targetFormat = format
    }

    func handleImport(_ result: Result<[URL], Error>) {
        switch result {
        case .success(let urls):
            guard let originalURL = urls.first else { return }
            do {
                let didStart = originalURL.startAccessingSecurityScopedResource()
                defer {
                    if didStart {
                        originalURL.stopAccessingSecurityScopedResource()
                    }
                }

                let directory = FileManager.default.temporaryDirectory
                    .appendingPathComponent("Imports", isDirectory: true)
                try FileManager.default.createDirectory(at: directory, withIntermediateDirectories: true)

                let destination = directory.appendingPathComponent(originalURL.lastPathComponent)
                if FileManager.default.fileExists(atPath: destination.path) {
                    try FileManager.default.removeItem(at: destination)
                }
                try FileManager.default.copyItem(at: originalURL, to: destination)

                importedURL = destination
                output = nil
                importedName = originalURL.lastPathComponent
                statusMessage = "已导入：\(originalURL.lastPathComponent)"
            } catch {
                statusMessage = "导入失败：\(error.localizedDescription)"
            }

        case .failure(let error):
            statusMessage = "导入失败：\(error.localizedDescription)"
        }
    }

    func convert() async {
        guard let input = importedURL else {
            statusMessage = ConversionError.noInput.errorDescription ?? "请先导入文件。"
            return
        }
        guard sourceFormat != targetFormat else {
            statusMessage = ConversionError.sameFormat.errorDescription ?? "格式相同。"
            return
        }

        isBusy = true
        output = nil
        statusMessage = "正在转换，请稍候…"

        do {
            let result = try await ConverterRegistry.convert(
                category: category,
                source: sourceFormat,
                target: targetFormat,
                input: input
            )
            output = result
            statusMessage = "转换完成：\(result.fileName)"
        } catch {
            statusMessage = "转换失败：\(error.localizedDescription)"
        }

        isBusy = false
    }
}

struct BinaryFileDocument: FileDocument {
    static var readableContentTypes: [UTType] { [.item] }

    let data: Data
    let contentType: UTType

    init(output: ConversionOutput) throws {
        self.data = try Data(contentsOf: output.url)
        self.contentType = output.contentType
    }

    init(configuration: ReadConfiguration) throws {
        self.data = configuration.fileContents?.regularFileContents ?? Data()
        self.contentType = .item
    }

    func fileWrapper(configuration: WriteConfiguration) throws -> FileWrapper {
        FileWrapper(regularFileWithContents: data)
    }
}
