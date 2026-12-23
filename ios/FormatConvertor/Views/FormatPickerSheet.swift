import SwiftUI

struct FormatPickerSheet: View {
    let category: FormatCategory
    let selectedFormat: String
    let onSelect: (String) -> Void

    @Environment(\.dismiss) private var dismiss
    @State private var searchText = ""

    private var formats: [String] {
        let keyword = searchText.trimmingCharacters(in: .whitespacesAndNewlines)
        guard !keyword.isEmpty else { return category.formats }
        return category.formats.filter {
            $0.localizedCaseInsensitiveContains(keyword)
        }
    }

    var body: some View {
        NavigationStack {
            ScrollView {
                LazyVGrid(
                    columns: [GridItem(.adaptive(minimum: 92), spacing: 12)],
                    spacing: 12
                ) {
                    ForEach(formats, id: \.self) { format in
                        Button {
                            onSelect(format)
                            dismiss()
                        } label: {
                            HStack {
                                Text(format)
                                    .font(.subheadline.weight(.semibold))
                                if format == selectedFormat {
                                    Image(systemName: "checkmark")
                                        .font(.caption.weight(.bold))
                                }
                            }
                            .frame(maxWidth: .infinity)
                            .padding(.vertical, 12)
                        }
                        .buttonStyle(.bordered)
                        .tint(format == selectedFormat ? .accentColor : .secondary)
                    }
                }
                .padding()
            }
            .navigationTitle("选择格式")
            .navigationBarTitleDisplayMode(.inline)
            .searchable(text: $searchText, prompt: "搜索格式")
            .toolbar {
                ToolbarItem(placement: .cancellationAction) {
                    Button("关闭") { dismiss() }
                }
            }
        }
        .presentationDetents([.medium, .large])
        .presentationDragIndicator(.visible)
    }
}
