import Foundation
import CloudKit
import MachO

/// Production CloudKit mirror. Requires an Apple Developer team, the
/// `iCloud.com.jianwang.portfolio.syncnotes` container, and a signed-in iCloud account.
actor CloudKitNoteSyncService: NoteSyncing {
    nonisolated var mode: SyncMode { .cloudKit }

    private let container: CKContainer?
    private let database: CKDatabase?
    private let recordType = "Note"

    init(containerIdentifier: String = "iCloud.com.jianwang.portfolio.syncnotes") {
        // CKContainer(identifier:) traps when the process lacks CloudKit
        // entitlements. Unsigned simulator screenshot builds strip those
        // entitlements so the app can install; skip CloudKit in that case
        // and let NoteRepository use the local fallback.
        if Self.processHasCloudKitEntitlement() {
            let container = CKContainer(identifier: containerIdentifier)
            self.container = container
            self.database = container.privateCloudDatabase
        } else {
            self.container = nil
            self.database = nil
        }
    }

    func accountStatus() async -> AccountSyncStatus {
        guard let container else { return .couldNotDetermine }
        do {
            let status = try await container.accountStatus()
            switch status {
            case .available: return .available
            case .noAccount: return .noAccount
            case .restricted: return .restricted
            case .couldNotDetermine: return .couldNotDetermine
            case .temporarilyUnavailable: return .temporarilyUnavailable
            @unknown default: return .couldNotDetermine
            }
        } catch {
            return .failed(error.localizedDescription)
        }
    }

    private enum SyncError: Error { case malformedRecord, retryLimit }

    func push(_ note: CloudNotePayload) async throws -> CloudNotePayload {
        guard let database else { throw CloudKitUnavailableError() }
        let id = CKRecord.ID(recordName: note.recordName)
        for attempt in 0..<3 {
            try Task.checkCancellation()
            let record: CKRecord
            do {
                let fetched = try await database.record(for: id)
                guard let existing = Self.payload(from: fetched), existing.id == note.id else {
                    throw SyncError.malformedRecord
                }
                if !NoteConflictPolicy.shouldPreferRemote(note.version, over: existing.version) {
                    return existing
                }
                record = fetched
            } catch let error as CKError where error.code == .unknownItem {
                record = CKRecord(recordType: recordType, recordID: id)
            }

            record["id"] = note.id.uuidString as CKRecordValue
            record["title"] = note.title as CKRecordValue
            record["body"] = note.body as CKRecordValue
            record["createdAt"] = note.createdAt as CKRecordValue
            record["updatedAt"] = note.updatedAt as CKRecordValue
            record["isPinned"] = (note.isPinned ? 1 : 0) as CKRecordValue
            record["revision"] = note.revision as CKRecordValue
            record["isDeleted"] = (note.isDeleted ? 1 : 0) as CKRecordValue
            record["mutationID"] = note.mutationID as CKRecordValue
            do {
                let result = try await database.modifyRecords(saving: [record], deleting: [],
                    savePolicy: .ifServerRecordUnchanged, atomically: false)
                guard let saved = result.saveResults[id] else { throw SyncError.malformedRecord }
                _ = try saved.get()
                return note
            } catch let error as CKError where error.code == .serverRecordChanged && attempt < 2 {
                continue
            }
        }
        throw SyncError.retryLimit
    }

    func fetchChanges() async throws -> [CloudNotePayload] {
        guard let database else { throw CloudKitUnavailableError() }
        let query = CKQuery(recordType: recordType, predicate: NSPredicate(value: true))
        var (page, cursor) = try await database.records(matching: query)
        var payloads: [CloudNotePayload] = []
        while true {
            try Task.checkCancellation()
            for (_, result) in page {
                guard let value = Self.payload(from: try result.get()) else { throw SyncError.malformedRecord }
                payloads.append(value)
            }
            guard let next = cursor else { return payloads }
            (page, cursor) = try await database.records(continuingMatchFrom: next)
        }
    }

    /// Unsigned simulator screenshot builds are linker-signed with no CloudKit
    /// entitlements blob. `CKContainer(identifier:)` traps in that case, so
    /// inspect the running image instead of calling into CloudKit first.
    private static func processHasCloudKitEntitlement() -> Bool {
        var urls: [URL] = []
        if let executable = Bundle.main.executableURL {
            urls.append(executable)
        }
        if let bundleURL = Bundle.main.bundleURL as URL? {
            let debugDylib = bundleURL.appendingPathComponent("\(Bundle.main.object(forInfoDictionaryKey: "CFBundleExecutable") as? String ?? "SyncNotes").debug.dylib")
            urls.append(debugDylib)
        }
        return urls.contains { entitlementsContainCloudKit(at: $0) }
    }

    private static func entitlementsContainCloudKit(at url: URL) -> Bool {
        guard let data = try? Data(contentsOf: url), data.count > 32 else { return false }
        return data.withUnsafeBytes { raw -> Bool in
            guard let base = raw.baseAddress else { return false }
            let magic = base.load(as: UInt32.self)
            guard magic == MH_MAGIC_64 else { return false }
            let ncmds = Int(base.load(fromByteOffset: 16, as: UInt32.self))
            var offset = 32
            for _ in 0..<ncmds {
                guard offset + 8 <= data.count else { return false }
                let cmd = base.load(fromByteOffset: offset, as: UInt32.self)
                let cmdsize = Int(base.load(fromByteOffset: offset + 4, as: UInt32.self))
                guard cmdsize >= 8, offset + cmdsize <= data.count else { return false }
                if cmd == LC_CODE_SIGNATURE, cmdsize >= 16 {
                    let sigOff = Int(base.load(fromByteOffset: offset + 8, as: UInt32.self))
                    let sigSize = Int(base.load(fromByteOffset: offset + 12, as: UInt32.self))
                    return signatureContainsCloudKit(data, offset: sigOff, size: sigSize)
                }
                offset += cmdsize
            }
            return false
        }
    }

    private static func signatureContainsCloudKit(_ data: Data, offset: Int, size: Int) -> Bool {
        guard offset >= 0, size >= 12, offset + size <= data.count else { return false }
        let blob = data.subdata(in: offset..<(offset + size))
        return blob.withUnsafeBytes { raw -> Bool in
            guard let base = raw.baseAddress else { return false }
            let magic = UInt32(bigEndian: base.load(as: UInt32.self))
            guard magic == 0xfade_0cc0 else { return false } // CSMAGIC_EMBEDDED_SIGNATURE
            let count = Int(UInt32(bigEndian: base.load(fromByteOffset: 8, as: UInt32.self)))
            for index in 0..<count {
                let entry = 12 + index * 8
                guard entry + 8 <= blob.count else { return false }
                let slotOffset = Int(UInt32(bigEndian: base.load(fromByteOffset: entry + 4, as: UInt32.self)))
                guard slotOffset + 8 <= blob.count else { continue }
                let slotMagic = UInt32(bigEndian: base.load(fromByteOffset: slotOffset, as: UInt32.self))
                let slotLength = Int(UInt32(bigEndian: base.load(fromByteOffset: slotOffset + 4, as: UInt32.self)))
                // XML entitlements or DER entitlements
                guard slotMagic == 0xfade_7171 || slotMagic == 0xfade_7172 else { continue }
                guard slotLength >= 8, slotOffset + slotLength <= blob.count else { continue }
                let payload = blob.subdata(in: (slotOffset + 8)..<(slotOffset + slotLength))
                if payload.range(of: Data("CloudKit".utf8)) != nil {
                    return true
                }
            }
            return false
        }
    }

    private static func payload(from record: CKRecord) -> CloudNotePayload? {
        guard
            let idString = record["id"] as? String,
            let id = UUID(uuidString: idString),
            let title = record["title"] as? String,
            let body = record["body"] as? String,
            let createdAt = record["createdAt"] as? Date,
            let updatedAt = record["updatedAt"] as? Date
        else { return nil }

        let isPinned = ((record["isPinned"] as? Int) ?? 0) == 1
        let revision = (record["revision"] as? Int) ?? 1
        let isDeleted = ((record["isDeleted"] as? Int) ?? 0) == 1

        return CloudNotePayload(
            id: id,
            title: title,
            body: body,
            createdAt: createdAt,
            updatedAt: updatedAt,
            isPinned: isPinned,
            revision: revision,
            isDeleted: isDeleted,
            recordName: record.recordID.recordName,
            mutationID: record["mutationID"] as? String ?? ""
        )
    }
}

private struct CloudKitUnavailableError: LocalizedError {
    var errorDescription: String? { "CloudKit is unavailable without the iCloud entitlement." }
}
