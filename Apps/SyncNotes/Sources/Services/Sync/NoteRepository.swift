import Foundation
import SwiftData
import Observation

@MainActor
@Observable
final class NoteRepository {
    private(set) var accountStatus: AccountSyncStatus = .checking
    private(set) var activeMode: SyncMode = .localOnly
    private(set) var lastSyncAt: Date?
    private(set) var syncMessage: String?
    private let cloud: any NoteSyncing
    private var context: ModelContext?
    private var syncing = false
    private var retry = false
    private var localOnly = false

    init(cloud: any NoteSyncing = CloudKitNoteSyncService()) { self.cloud = cloud }

    func attach(context: ModelContext) {
        self.context = context
        do {
            let notes = try context.fetch(FetchDescriptor<Note>())
            for note in notes where note.mutationID.isEmpty {
                note.mutationID = UUID().uuidString
                note.pending = true
            }
            if context.hasChanges { try context.save() }
        } catch { report(error) }
    }

    func refreshAccountAndMode() async {
        #if DEBUG
        if ProcessInfo.processInfo.arguments.contains("-UITestLocalOnly") {
            forceLocalMode()
            return
        }
        #endif
        localOnly = false
        accountStatus = await cloud.accountStatus()
        activeMode = accountStatus.isCloudUsable && !localOnly ? .cloudKit : .localOnly
    }

    func forceLocalMode() {
        localOnly = true
        activeMode = .localOnly
        accountStatus = .localOnly
        syncMessage = nil
    }

    func create() -> Note? {
        guard let context else { return nil }
        let note = Note()
        note.mutationID = UUID().uuidString
        context.insert(note)
        do { try context.save(); return note }
        catch { report(error); return nil }
    }

    func save(_ note: Note) {
        guard let context else { return }
        note.updatedAt = Date(timeIntervalSince1970: floor(Date().timeIntervalSince1970 * 1000) / 1000)
        note.revision += 1
        note.mutationID = UUID().uuidString
        note.pending = true
        do { try context.save() }
        catch { report(error); return }
        syncMessage = String(localized: "Changes pending")
        if !localOnly { Task { await self.syncNow() } }
    }

    func softDelete(_ note: Note) {
        note.isDeleted = true
        note.title = ""
        note.body = ""
        save(note)
    }

    func syncNow() async {
        guard let context, !localOnly else { return }
        if syncing { retry = true; return }
        syncing = true
        defer { syncing = false }
        repeat {
            retry = false
            await refreshAccountAndMode()
            guard activeMode == .cloudKit else {
                if localOnly { return }
                syncMessage = String(localized: "CloudKit unavailable — working in local fallback mode.")
                return
            }
            do {
                let pending = FetchDescriptor<Note>(predicate: #Predicate { $0.pending == true })
                try await NoteSyncCycle.run(fetch: { try await self.cloud.fetchChanges() }, pending: {
                    try context.fetch(pending).map { self.payload($0) }
                }, push: { value in
                    guard !self.localOnly else { throw CancellationError() }
                    return try await self.cloud.push(value)
                }, merge: { winner in
                    guard !self.localOnly else { throw CancellationError() }
                    try self.merge(winner, into: context)
                })
                if try context.fetchCount(pending) == 0 {
                    lastSyncAt = .now
                    syncMessage = String(localized: "Synced")
                } else { syncMessage = String(localized: "Changes pending") }
            } catch {
                if !localOnly { report(error) }
                return
            }
        } while retry && !localOnly
    }

    private func report(_ error: Error) {
        context?.rollback()
        syncMessage = String(format: String(localized: "Sync failed: %@"), error.localizedDescription)
    }

    private func payload(_ note: Note) -> CloudNotePayload {
        CloudNotePayload(id: note.id, title: note.title, body: note.body, createdAt: note.createdAt,
            updatedAt: note.updatedAt, isPinned: note.isPinned, revision: note.revision,
            isDeleted: note.isDeleted, recordName: note.cloudRecordName ?? note.id.uuidString,
            mutationID: note.mutationID)
    }

    private func merge(_ value: CloudNotePayload, into context: ModelContext) throws {
        let id = value.id
        let descriptor = FetchDescriptor<Note>(predicate: #Predicate { $0.id == id })
        let note: Note
        if let existing = try context.fetch(descriptor).first {
            let local = payload(existing)
            if local.mutationID == value.mutationID && !value.mutationID.isEmpty {
                guard existing.pending else { return }
                existing.pending = false
                existing.cloudRecordName = value.recordName
                try context.save()
                return
            }
            guard NoteConflictPolicy.shouldPreferRemote(value.version, over: local.version) else { return }
            note = existing
        } else {
            note = Note()
            note.id = id
            context.insert(note)
        }
        note.createdAt = value.createdAt
        note.updatedAt = value.updatedAt
        note.title = value.title
        note.body = value.body
        note.revision = value.revision
        note.isPinned = value.isPinned
        note.isDeleted = value.isDeleted
        note.cloudRecordName = value.recordName
        note.mutationID = value.mutationID
        note.pending = false
        try context.save()
    }
}
