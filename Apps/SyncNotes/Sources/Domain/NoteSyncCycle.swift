import Foundation

struct CloudNotePayload: Identifiable, Hashable, Sendable {
    var id: UUID
    var title: String
    var body: String
    var createdAt: Date
    var updatedAt: Date
    var isPinned: Bool
    var revision: Int
    var isDeleted: Bool
    var recordName: String
    var mutationID = ""

    var version: NoteVersion {
        NoteVersion(revision: revision, updatedAt: updatedAt, isDeleted: isDeleted, mutationID: mutationID)
    }
}

/// Fetch a complete snapshot before publishing pending changes. A conditional
/// write returns the actual winner, which may be newer than the fetched copy.
@MainActor
enum NoteSyncCycle {
    static func run(
        fetch: () async throws -> [CloudNotePayload],
        pending: () throws -> [CloudNotePayload],
        push: (CloudNotePayload) async throws -> CloudNotePayload,
        merge: (CloudNotePayload) throws -> Void
    ) async throws {
        for value in try await fetch() { try merge(value) }
        for value in try pending() {
            try Task.checkCancellation()
            try merge(try await push(value))
        }
    }
}
