import SwiftUI

struct JournalThumbnailView: View {
    let data: Data?
    let side: CGFloat
    @Environment(\.displayScale) private var scale
    @State private var preview: UIImage?

    var body: some View {
        Group {
            if let preview {
                Image(uiImage: preview)
                    .resizable()
                    .scaledToFill()
                    .accessibilityLabel(String(localized: "Journal photo"))
            } else {
                ZStack {
                    Color.secondary.opacity(0.15)
                    Image(systemName: "photo")
                }
                .accessibilityHidden(true)
            }
        }
        .frame(width: side, height: side)
        .clipped()
        .task(id: data) {
            preview = nil
            guard let data else { return }
            let pixels = Int((side * scale).rounded(.up))
            let result = await Task.detached(priority: .utility) {
                JournalThumbnail.decode(data, maxPixels: pixels)
            }.value
            if !Task.isCancelled { preview = result }
        }
    }
}
