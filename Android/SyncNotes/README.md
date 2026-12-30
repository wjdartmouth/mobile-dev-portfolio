# Sync Notes (Android)

See the full [Sync Notes sync guide](../../docs/sync-notes-sync.md) for the conflict diagram, CloudKit/Firebase setup, and local-first behavior.

Notes app with **Room always on**, last-write-wins by revision, and an optional Firestore sync layer.

## Default behavior
- Fully functional **local-only** mode — no `google-services.json` required.
- Sync mode toggle in the UI; selecting Firestore without Firebase enabled shows a snackbar and stays local.

## Optional Firebase build

Use `./gradlew -PfirebaseEmulator=true :app:assembleDebug` for the demo project.
Follow the [setup and two-client walkthrough](../../docs/sync-notes-sync.md) for Auth, rules, transactions and private project settings.
