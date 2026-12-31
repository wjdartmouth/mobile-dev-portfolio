# Architecture notes

Shared patterns for [mobile-dev-portfolio](https://github.com/wjdartmouth/mobile-dev-portfolio).  
Hiring context and timeline: [../ROADMAP.md](../ROADMAP.md).

## Shared patterns (iOS)

Typical iOS layout, with folders varying by app

```
Sources/
  App/           # @main entry, root scene, dependency wiring
  Domain/        # pure policies (timer, ledger, note merge) — no SwiftData
  Models/        # Codable / @Model types
  Services/      # persistence, networking, notifications, location
  ViewModels/    # @Observable / ObservableObject
  Views/         # SwiftUI screens + reusable components
  Utilities/     # formatters, constants, helpers
```

Widget extensions (Focus Timer) live under `Widgets/` with a shared App Group–friendly model layer.

## Shared patterns (Android)

```
app/src/main/java/.../
  ui/            # Compose screens, theme and view models
  data/          # Room, DataStore, repositories
  domain/        # pure policies and data types
  widget/        # Glance (Focus Timer)
```

Each Android app is a **standalone Gradle project** (not a single multi-module monorepo yet). Modularization (`:core:ui`, `:core:data`) is a Phase 2 roadmap item if a 6th app lands.

## State & concurrency

| Platform | Approach |
|----------|----------|
| iOS | Prefer `@Observable` (Observation) on iOS 17+; `async/await`; avoid blocking the main actor on network/disk |
| Android | `ViewModel` + coroutines / `StateFlow`; Room and network off the main thread |

## Persistence choices

| App | iOS store | Android store | Why |
|-----|-----------|---------------|-----|
| Focus Timer | SwiftData + settings | Room history, DataStore settings and SharedPreferences checkpoints | Sessions queryable; settings are simple keys |
| Spot Journal | SwiftData | Room | Photos metadata + coordinates + notes |
| Pulse Weather | File cache (JSON) + memory | File / memory cache | Ephemeral forecast; no need for full DB |
| Ledger Lite | SwiftData | Room | Relational expenses + categories |
| Sync Notes | SwiftData + CloudKit protocol | Room + optional Firestore | Local-first; cloud when configured |

## Sync strategies

- **Local-first:** Sync Notes always works offline; cloud is an optional mirror.
- **Conflict policy:** Compare revision, update time and mutation ID in order. A winning deletion remains as a tombstone.
- CloudKit uses an Apple private database. The Android Firestore option requires authentication and account-scoped rules. These independent providers do not exchange notes.

## Testing mindset (interview talking point)

Services stay protocol- / interface-backed (`WeatherServing`, `NoteSyncing`, `LocationProviding`, repositories) so fakes inject cleanly in previews and UI tests.

The rules unit tests actually call are pure and free of SwiftData, Room, and view types:

| Policy | What it owns |
|--------|----------------|
| `FocusCyclePolicy` / `TimerMath` | Next phase after focus or break, minute-to-second durations, duration copy |
| `OpenMeteoDecoding` | Forecast and geocoding JSON, including missing optional fields |
| `LedgerAnalytics` / `LedgerCSV` | Date or category filters, search, totals, category buckets, CSV text |
| `NoteConflictPolicy` | Last-write-wins by revision, then `updatedAt`, then mutation ID |
| Spot Journal save / search / pin rules | Platform-specific save rules, search matching, and pin coordinates |

View models and repositories call those types instead of keeping a second copy of the rule. XCTest targets are logic tests (no host app, so Focus Timer’s widget extension is not required to run them). Separate UI suites cover simulator and emulator interactions. Android also has JVM tests. Commands: [testing.md](testing.md).

## Copy and locale

User-visible strings live in `Localizable.xcstrings` (and `InfoPlist.xcstrings` for permission and display names) on iOS, and in `res/values/strings.xml` (English default) plus `res/values-ja/strings.xml` on Android. XcodeGen 2.42+ puts `.xcstrings` on the resources build phase. Each Android app sets `resourceConfigurations` to `en` and `ja` and ships `xml/locales_config.xml`.

Dates and numbers that the UI already shows use the device locale (`DateFormatter` / `formatted`, `DateFormat`, `NumberFormat`). Ledger Lite stores the currency with each new amount and keeps USD cents and JPY units separate on both platforms. CSV text and the timer’s `1:05` / `1h 01m` tokens stay stable so the domain tests keep their assertions. Weather condition *words* are localized in the UI; the Android `weatherLabel()` function stays English because the unit test calls it.

The complete Sync Notes conflict policy and cloud enablement guide is [sync-notes-sync.md](sync-notes-sync.md).

## Related

- Root [README.md](../README.md)
- [testing.md](testing.md)
- [accessibility.md](accessibility.md)
- [sync-notes-sync.md](sync-notes-sync.md)
- [ios-screenshot-evidence.md](ios-screenshot-evidence.md)
- [Android/README.md](../Android/README.md)
- Per-app READMEs under `Apps/*` and `Android/*`
