import Foundation

struct NoteVersion: Equatable {
    var revision: Int
    var updatedAt: Date
    var isDeleted: Bool
    var mutationID: String = ""
}

enum NoteConflictPolicy {
    /// Last-writer-wins. A higher revision wins. When revisions match, the later
    /// `updatedAt` wins. Break ties by mutation ID.
    ///
    /// `isDeleted` does not override that order. A deleted remote is applied
    /// only when this returns true; the repository retains a tombstone.
    static func shouldPreferRemote(_ remote: NoteVersion, over local: NoteVersion) -> Bool {
        if remote.revision != local.revision {
            return remote.revision > local.revision
        }
        if remote.updatedAt != local.updatedAt { return remote.updatedAt > local.updatedAt }
        return remote.mutationID > local.mutationID
    }
}
