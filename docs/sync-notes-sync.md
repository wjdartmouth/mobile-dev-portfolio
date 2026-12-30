# Sync Notes recovery and cloud setup

Room and SwiftData store the latest local mutation alongside each note. Saving,
pinning or deleting sets a pending flag and a new mutation ID in the same row.
Deleted rows stay hidden and retain the version needed to reject stale edits.
The app keeps these tombstones indefinitely for this small portfolio dataset.

Sync pulls the full remote set before sending pending rows. Higher revision wins,
then later update time, then lexicographically larger mutation ID. The last rule
breaks simultaneous new edits consistently. Original records without an ID are
backfilled locally on upgrade. Duplicate delivery is safe. Acknowledging an old
mutation cannot clear a newer pending edit. Reconnect, restart or Sync now retries
pending changes. Offline availability and a completed sync are distinct statuses.

## iOS

Generate Apps/SyncNotes with XcodeGen. For signed tests, enable CloudKit for
iCloud.com.jianwang.portfolio.syncnotes and use the same iCloud account on two
clients. Configure the private Note record fields used by CloudKitNoteSyncService
including the mutationID string and a queryable record name. SwiftData's automatic
CloudKit integration is disabled. The explicit service exhausts query cursors,
rejects partial pages and retries change-tag conflicts up to three attempts.
Only unknownItem permits record creation. Unsigned builds work locally.

## Android

From Android/SyncNotes, run the default local build without Firebase configuration.
The optional adapter uses email/password Auth and transactions under
users/{uid}/notes/{noteId}. The local store is bound to the first signed-in user.
Use separate emulator profiles to test other accounts. A local mode switch
stops sync and retains the on-device notes.

```sh
./gradlew :app:testDebugUnitTest :app:assembleDebug
./gradlew -PfirebaseEmulator=true :app:assembleDebug
firebase emulators:exec --project demo-notes --only auth,firestore 'python3 emulator_test.py'
```

The emulator variant targets the Android emulator host 10.0.2.2 on Auth port
9099 and Firestore port 8081. For an interactive test start the same emulators
with emulators:start, create a synthetic email/password user in the Auth
emulator and sign into both Android clients. Edit offline on one, reconnect,
delete from the other and sync twice. Verify the deletion survives relaunch.

For an isolated developer project, enable email/password sign-in, provision
a test user and review and deploy firestore.rules to that project. Provide
PROJECT_ID, FIREBASE_APP_ID and WEB_KEY in user-level Gradle properties and
build with -PfirebaseSync=true. The client configuration is bundled in the
app. Never supply a service credential or commit account data.

## Verification scope

Firebase CLI 14.22.0 with Firestore emulator 1.19.8 and the Auth emulator
passed the REST walkthrough in emulator_test.py. Two sessions for the same
synthetic account saw the tombstone, stale updates were denied and another
account could neither read nor write. This exercises the rules and emulators.
The JVM repository tests separately use two independent in-memory stores to
exercise pending writes and retry. The signed CloudKit and installed Android
two-device paths still need device verification.
