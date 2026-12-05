import Foundation
import SwiftData

@MainActor
@Observable
final class JournalListViewModel {
    var searchText = ""
    var sort: JournalSort = .newest
    private(set) var entries: [JournalEntry] = []

    private var modelContext: ModelContext?

    func attach(context: ModelContext) {
        modelContext = context
        reload()
    }

    func reload() {
        guard let modelContext else { return }
        let descriptor = FetchDescriptor<JournalEntry>()
        let all = (try? modelContext.fetch(descriptor)) ?? []
        let matched = all.filter {
            JournalQuery.matches(title: $0.title, note: $0.note, placeName: $0.placeName, query: searchText)
        }
        entries = JournalQuery.ordered(matched, by: sort, createdAt: \.createdAt, title: \.title)
    }

    func delete(_ entry: JournalEntry) {
        guard let modelContext else { return }
        modelContext.delete(entry)
        try? modelContext.save()
        reload()
    }
}
