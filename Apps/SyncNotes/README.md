# Sync Notes

A notes app with a **CloudKit-ready sync layer** and a **local fallback** that uses the same protocol. Demonstrates account status UI, soft deletes, revision-based conflict handling, search, and list/detail editing.

## Features

- SwiftData local store (source of truth on device)
- `NoteSyncing` protocol with:
  - `CloudKitNoteSyncService` — private CloudKit database
  - `LocalNoteSyncService` — in-memory stand-in when iCloud is unavailable
- Account status UI (available / no account / restricted / …)
- Autosave editor with revision bump + deferred push
- Pin / search / soft-delete
- Documented last-writer-wins conflict policy

## Architecture

```
Sources/
  App/                 SyncNotesApp
  Models/              Note (@Model)
  Services/Sync/       NoteSyncing, CloudKitNoteSyncService,
                       LocalNoteSyncService, NoteRepository
  ViewModels/          NotesListViewModel
  Views/               Root list, Editor, AccountStatusView
```

`NoteRepository` decides the active backend after checking `CKContainer.accountStatus()`.

## CloudKit setup (device / TestFlight)

1. Apple Developer Program membership required.
2. In Xcode → Signing & Capabilities → add **iCloud** with CloudKit.
3. Ensure container `iCloud.com.jianwang.portfolio.syncnotes` exists (entitlements file already references it).
4. Sign in to iCloud on the simulator/device.
5. Tap the sync button — status banner should show **iCloud Ready**.

Without a team / container / account, the app **fully works** in local fallback mode.

## Conflict handling

| Situation | Resolution |
|-----------|------------|
| Remote `revision` > local | Apply remote fields |
| Revisions equal | Prefer later `updatedAt` |
| Remote `isDeleted` | Delete local copy |
| Push fails | Keep local; surface message; retry on next sync |

This is intentional LWW (last-writer-wins) — simple to explain in interviews. For production you might add merge UI for title/body conflicts.

See the full [Sync Notes sync guide](../../docs/sync-notes-sync.md) for the conflict diagram, CloudKit setup, and local-first behavior.

## Requirements

- iOS 17.0+
- CloudKit optional (local fallback always works)
- Xcode signing team for real iCloud sync

## Run

```bash
brew install xcodegen
cd Apps/SyncNotes
xcodegen generate
open SyncNotes.xcodeproj
xcodebuild test -scheme SyncNotes -destination 'platform=iOS Simulator,name=iPhone 16' CODE_SIGNING_ALLOWED=NO
```

`NoteConflictPolicy.shouldPreferRemote` is the last-write-wins rule the repository calls. XCTest covers equal-revision older remotes and deleted remotes that win on revision.

## Screenshots

Android frames from AVD `portfolio_api34` and the iOS simulator frame are in [`docs/screenshots/sync-notes/`](../../docs/screenshots/sync-notes/). The iOS frame is `ios.png`, captured on 29 Dec 2026 from iPhone 27.2 / iOS 27.2 with Xcode 27.2 on macOS 26.6.2.
