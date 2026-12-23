import SwiftUI
import UniformTypeIdentifiers

struct ConvertView: View {
    let onToggleSidebar: () -> Void

    @EnvironmentObject private var manager: ConversionManager
    @State private var showImporter = false
    @State private var showSourcePicker = false
    @State private var showTargetPicker = false
    @State private var showExporter = false
    @State private var exportDocument: BinaryFileDocument?

    var body: some View {
        Form {
            Section {
                HStack(spacing: 10) {
                    FormatSelectionButton(
                        title: "源格式",
                        value: manager.sourceFormat
                    ) {
                        showSourcePicker = true
                    }

                    Button(action: manager.swapFormats) {
                        Image(systemName: "arrow.left.arrow.right")
                            .font(.headline)
                            .frame(width: 44, height: 44)
                    }
                    .buttonStyle(.bordered)
                    .accessibilityLabel("交换源格式和目标格式")

                    FormatSelectionButton(
                        title: "目标格式",
                        value: manager.targetFormat
                    ) {
                        showTargetPicker = true
                    }
                }
                .listRowInsets(EdgeInsets(top: 14, leading: 16, bottom: 14, trailing: 16))
            }

            Section("当前文件") {
                Text(manager.importedName)
                    .font(.body.weight(.medium))
                Text(manager.statusMessage)
                    .font(.footnote)
                    .foregroundStyle(.secondary)
            }

            Section {
                HStack(spacing: 10) {
                    ActionButton(
                        title: "导入",
                        systemImage: "folder",
                        enabled: !manager.isBusy
                    ) {
                        showImporter = true
                    }

                    ActionButton(
                        title: manager.isBusy ? "转换中" : "转换",
                        systemImage: "arrow.triangle.2.circlepath",
                        enabled: manager.importedURL != nil && !manager.isBusy
                    ) {
                        Task { await manager.convert() }
                    }

                    ActionButton(
                        title: "导出",
                        systemImage: "square.and.arrow.down",
                        enabled: manager.output != nil && !manager.isBusy
                    ) {
                        prepareExport()
                    }

                    if let output = manager.output {
                        ShareLink(item: output.url) {
                            ActionLabel(title: "分享", systemImage: "square.and.arrow.up")
                        }
                        .buttonStyle(.borderedProminent)
                        .frame(maxWidth: .infinity)
                    } else {
                        ActionButton(
                            title: "分享",
                            systemImage: "square.and.arrow.up",
                            enabled: false
                        ) {}
                    }
                }
                .listRowInsets(EdgeInsets(top: 14, leading: 12, bottom: 14, trailing: 12))
            }

            Section {
                Text("图片模块已支持 JPG、PNG、HEIC 本地编码；视频、音频、文档等格式可在 ConverterRegistry 中接入 AVFoundation、FFmpeg 或服务端转换引擎。")
                    .font(.footnote)
                    .foregroundStyle(.secondary)
            }
        }
        .navigationTitle(manager.category.title)
        .navigationBarTitleDisplayMode(.inline)
        .toolbar {
            ToolbarItem(placement: .navigation) {
                Button(action: onToggleSidebar) {
                    Image(systemName: "sidebar.leading")
                }
                .accessibilityLabel("展开分类边栏")
            }
        }
        .fileImporter(
            isPresented: $showImporter,
            allowedContentTypes: manager.category.contentTypes,
            allowsMultipleSelection: false,
            onCompletion: manager.handleImport
        )
        .sheet(isPresented: $showSourcePicker) {
            FormatPickerSheet(
                category: manager.category,
                selectedFormat: manager.sourceFormat,
                onSelect: manager.selectSource
            )
        }
        .sheet(isPresented: $showTargetPicker) {
            FormatPickerSheet(
                category: manager.category,
                selectedFormat: manager.targetFormat,
                onSelect: manager.selectTarget
            )
        }
        .fileExporter(
            isPresented: $showExporter,
            document: exportDocument,
            contentType: manager.output?.contentType ?? .item,
            defaultFilename: manager.output?.fileName ?? "converted"
        ) { result in
            switch result {
            case .success:
                manager.statusMessage = "已导出到所选位置。"
            case .failure(let error):
                manager.statusMessage = "导出失败：\(error.localizedDescription)"
            }
        }
    }

    private func prepareExport() {
        guard let output = manager.output else { return }
        do {
            exportDocument = try BinaryFileDocument(output: output)
            showExporter = true
        } catch {
            manager.statusMessage = "导出失败：\(error.localizedDescription)"
        }
    }
}

private struct FormatSelectionButton: View {
    let title: String
    let value: String
    let action: () -> Void

    var body: some View {
        Button(action: action) {
            VStack(spacing: 5) {
                Text(title)
                    .font(.caption)
                    .foregroundStyle(.secondary)
                Text(value)
                    .font(.headline)
                    .foregroundStyle(.primary)
                    .lineLimit(1)
                    .minimumScaleFactor(0.7)
            }
            .frame(maxWidth: .infinity)
            .padding(.vertical, 14)
        }
        .buttonStyle(.bordered)
    }
}

private struct ActionButton: View {
    let title: String
    let systemImage: String
    let enabled: Bool
    let action: () -> Void

    var body: some View {
        Button(action: action) {
            ActionLabel(title: title, systemImage: systemImage)
        }
        .buttonStyle(.borderedProminent)
        .frame(maxWidth: .infinity)
        .disabled(!enabled)
    }
}

private struct ActionLabel: View {
    let title: String
    let systemImage: String

    var body: some View {
        VStack(spacing: 6) {
            Image(systemName: systemImage)
                .font(.subheadline.weight(.semibold))
            Text(title)
                .font(.caption.weight(.semibold))
                .lineLimit(1)
        }
        .frame(maxWidth: .infinity)
        .padding(.vertical, 8)
    }
}
