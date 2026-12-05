# Sync Notes: local-first sync guide

Sync Notes is deliberately usable without a cloud account. SwiftData on iOS and Room on Android are the source of truth; CloudKit and Firestore are optional mirrors.

## Runtime flow

~~~mermaid
flowchart TD
    A["Edit note locally"] --> B["Persist local store"]
    B --> C["Increase revision and updatedAt"]
    C --> D{"Cloud backend available?"}
    D -->|No| E["Remain local-only"]
    D -->|Yes| F["Push local changes"]
    F --> G["Fetch remote changes"]
    G --> H["Apply conflict policy"]
    H --> B
~~~

A failed push never removes the local note. The next explicit sync retries the cloud operation.

## Conflict policy

The same deterministic policy is implemented and unit-tested on both platforms:

1. A remote note wins when its revision is higher.
2. If revisions are equal, the note with the later updatedAt wins.
3. An equal timestamp keeps the local value.
4. A winning remote tombstone applies the deletion locally.
5. A losing remote tombstone is ignored; local data is not deleted.

This is last-write-wins at the note level. It is intentionally simple to explain and safe to retry. A production evolution could add field-level merge or a conflict-review screen for simultaneous title/body edits.

## iOS CloudKit: five-minute setup

CloudKit is optional and the local fallback remains the default.

1. Use a Mac with Xcode 16+ and an Apple Developer Program team.
2. Open Apps/SyncNotes/project.yml through XcodeGen:
   brew install xcodegen && cd Apps/SyncNotes && xcodegen generate
3. Open the generated project and select the SyncNotes target.
4. In Signing & Capabilities, add iCloud and enable CloudKit.
5. Use container identifier iCloud.com.jianwang.portfolio.syncnotes.
6. Sign in to iCloud on the simulator or device.
7. Run the app and use the sync control. Without a team, container, or account, the app stays in local-only mode.

The production service is CloudKitNoteSyncService; LocalNoteSyncService is the offline fallback.

## Android Firebase: five-minute setup

Firebase is also optional; Room remains the source of truth.

1. Create a Firebase project and register application ID com.jianwang.portfolio.syncnotes.
2. Download google-services.json into Android/SyncNotes/app/. Never commit this file.
3. Add the Google Services plugin and Firebase BOM, Auth, and Firestore dependencies as described in Android/SyncNotes/README.md.
4. Set FIREBASE_SYNC_ENABLED to true only in your local build configuration.
5. Implement or enable the marked FirestoreNoteSyncService calls.
6. Add Firestore security rules that restrict reads and writes to the authenticated user's data.
7. Build locally with:
   cd Android/SyncNotes && ./gradlew :app:assembleDebug :app:testDebugUnitTest

Without Firebase configuration, selecting cloud sync reports the unavailable backend and keeps the local mode active.

## Interview talking points

- Why local-first? Notes remain usable offline and cloud availability does not block editing.
- Why revision plus timestamp? It is deterministic, idempotent, testable, and easy to migrate.
- CloudKit versus Firestore? CloudKit is natural for an Apple-first app; Firestore supports a shared cross-platform backend and explicit security rules.
- What is not claimed? This portfolio does not claim production cloud credentials, multi-device deployment, or field-level conflict merging.
