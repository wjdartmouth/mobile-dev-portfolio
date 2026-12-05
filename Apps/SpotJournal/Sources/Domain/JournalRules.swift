import Foundation

/// Save rules for a Spot Journal entry on iOS.
/// A title is required. Leading and trailing whitespace is not part of the saved text.
enum JournalDraft {
    static func canSave(title: String) -> Bool {
        !normalizedTitle(title).isEmpty
    }

    static func normalizedTitle(_ title: String) -> String {
        title.trimmingCharacters(in: .whitespacesAndNewlines)
    }

    static func normalizedNote(_ note: String) -> String {
        note.trimmingCharacters(in: .whitespacesAndNewlines)
    }
}

enum JournalSort: String, CaseIterable, Identifiable {
    case newest
    case oldest
    case title

    var id: String { rawValue }

    var label: String {
        switch self {
        case .newest: return String(localized: "Newest")
        case .oldest: return String(localized: "Oldest")
        case .title: return String(localized: "Title")
        }
    }
}

/// List search and ordering. Search matches title, note, or place name, case-insensitively.
/// A blank query keeps every entry. Title order is Unicode scalar order (`String.<`).
enum JournalQuery {
    static func matches(title: String, note: String, placeName: String?, query: String) -> Bool {
        let q = query.trimmingCharacters(in: .whitespacesAndNewlines).lowercased()
        if q.isEmpty { return true }
        if title.lowercased().contains(q) { return true }
        if note.lowercased().contains(q) { return true }
        if let placeName, placeName.lowercased().contains(q) { return true }
        return false
    }

    static func ordered<T>(
        _ items: [T],
        by sort: JournalSort,
        createdAt: KeyPath<T, Date>,
        title: KeyPath<T, String>
    ) -> [T] {
        switch sort {
        case .newest:
            return items.sorted { $0[keyPath: createdAt] > $1[keyPath: createdAt] }
        case .oldest:
            return items.sorted { $0[keyPath: createdAt] < $1[keyPath: createdAt] }
        case .title:
            return items.sorted { $0[keyPath: title] < $1[keyPath: title] }
        }
    }
}

/// A pin exists only when both latitude and longitude are stored. Zero is a real coordinate.
enum JournalPin {
    static func hasCoordinate(latitude: Double?, longitude: Double?) -> Bool {
        latitude != nil && longitude != nil
    }
}
