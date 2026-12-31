import Foundation
import CloudKit

enum SyncMode: String, Codable {
    case localOnly
    case cloudKit
}

enum AccountSyncStatus: Equatable {
    case localOnly
    case checking
    case available
    case noAccount
    case restricted
    case couldNotDetermine
    case temporarilyUnavailable
    case failed(String)

    var title: String {
        switch self {
        case .localOnly: return String(localized: "Local only")
        case .checking: return String(localized: "Checking iCloud…")
        case .available: return String(localized: "iCloud Ready")
        case .noAccount: return String(localized: "No iCloud Account")
        case .restricted: return String(localized: "iCloud Restricted")
        case .couldNotDetermine: return String(localized: "Status Unknown")
        case .temporarilyUnavailable: return String(localized: "Temporarily Unavailable")
        case .failed(let message): return message
        }
    }

    var systemImage: String {
        switch self {
        case .available: return "checkmark.icloud.fill"
        case .localOnly: return "internaldrive"
        case .checking: return "icloud"
        default: return "xmark.icloud.fill"
        }
    }

    var isCloudUsable: Bool {
        if case .available = self { return true }
        return false
    }
}

protocol NoteSyncing: AnyObject, Sendable {
    var mode: SyncMode { get }
    func accountStatus() async -> AccountSyncStatus
    func push(_ note: CloudNotePayload) async throws -> CloudNotePayload
    func fetchChanges() async throws -> [CloudNotePayload]
}
