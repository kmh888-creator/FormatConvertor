import SwiftUI

struct ContentView: View {
    @StateObject private var manager = ConversionManager()
    @State private var columnVisibility: NavigationSplitViewVisibility = .automatic

    private var categorySelection: Binding<String?> {
        Binding(
            get: { manager.categoryID },
            set: { newID in
                guard let newID,
                      let category = FormatCatalog.categories.first(where: { $0.id == newID }) else {
                    return
                }
                manager.selectCategory(category)
            }
        )
    }

    var body: some View {
        NavigationSplitView(columnVisibility: $columnVisibility) {
            List(FormatCatalog.categories, selection: categorySelection) { category in
                Label(category.title, systemImage: category.symbolName)
                    .tag(category.id)
            }
            .navigationTitle("格式转换")
        } detail: {
            NavigationStack {
                ConvertView(onToggleSidebar: {
                    columnVisibility = .all
                })
            }
            .environmentObject(manager)
        }
    }
}

#Preview {
    ContentView()
}
