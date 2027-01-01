# Jian Wang · iOS & Android Developer

**English** · [日本語](README.ja.md) · [GitHub profile](https://github.com/wjdartmouth) · [Interview guide](docs/interview-qa.md)

[![Android CI](https://github.com/wjdartmouth/mobile-dev-portfolio/actions/workflows/android.yml/badge.svg)](https://github.com/wjdartmouth/mobile-dev-portfolio/actions/workflows/android.yml)
[![iOS CI](https://github.com/wjdartmouth/mobile-dev-portfolio/actions/workflows/ios.yml/badge.svg)](https://github.com/wjdartmouth/mobile-dev-portfolio/actions/workflows/ios.yml)
![iOS 17+](https://img.shields.io/badge/iOS-17%2B-303745)
![Android 8+](https://img.shields.io/badge/Android-8%2B-18664b)
[![MIT license](https://img.shields.io/badge/license-MIT-455a91)](LICENSE)

I build native apps in SwiftUI and Jetpack Compose. These five apps support English and Japanese. Three short recordings show what happens when a process stops, two devices edit the same note, or a forecast request fails.

| Focus Timer | Sync Notes | Pulse Weather |
| :---: | :---: | :---: |
| [<img src="docs/screenshots/focus-timer/android-ja-light.png" alt="Focus Timer countdown on Android" width="140">](docs/demos/README.md#focus-timer) | [<img src="docs/screenshots/sync-notes/android-ja-light.png" alt="Sync Notes showing the saved meeting place" width="140">](docs/demos/README.md#sync-notes) | [<img src="docs/screenshots/pulse-weather/android-ja-light.png" alt="Pulse Weather forecast for Osaka" width="140">](docs/demos/README.md#pulse-weather) |
| [Watch recovery](docs/demos/README.md#focus-timer) · [Run](docs/run.md#focus-timer) | [Watch a conflict](docs/demos/README.md#sync-notes) · [Run](docs/run.md#sync-notes) | [Watch retry](docs/demos/README.md#pulse-weather) · [Run](docs/run.md#pulse-weather) |

**Start here** — [Launch Focus Timer on Android](docs/run.md#android) or [use an iPhone simulator](docs/run.md#ios). No cloud account required. [Browse all five apps in light and dark mode](docs/screenshots/README.md).

**Last verified 1 January 2027** · [Release notes](docs/release-notes.md) · [Builds and open checks](docs/readiness.md)

## Three failures worth testing

| User problem | Engineering decision | Observed behavior and test |
| --- | --- | --- |
| **Focus Timer** may stop getting callbacks while a session is running. | Calculate remaining time from elapsed time. Save a deadline on state changes and a fixed remainder on pause. | After a forced stop and relaunch, the 25-minute session paused at 24:44. A paused session kept its value in the [iOS UI test](Apps/FocusTimer/UITests/TimerTests.swift). [Clock tests](Android/FocusTimer/app/src/test/java/com/jianwang/portfolio/focustimer/domain/TimerSessionTest.kt) |
| **Sync Notes** can receive an old write after a new edit. | Store pending changes locally. Compare revision, timestamp and mutation ID before accepting a result. | In the [simulated conflict](scripts/demos/NoteConflictDemo.kt), two Room stores agreed on revision 3 after retry. [Failed delete and stale acknowledgement tests](Android/SyncNotes/app/src/test/java/com/jianwang/portfolio/syncnotes/domain/SyncRecoveryTest.kt) |
| **Pulse Weather** users need to know which forecast is stale when an update fails. | Key the cache by requested coordinates and keep retry tied to the selected city. | A [fake forecast service](Android/PulseWeather/app/src/androidTest/java/com/jianwang/portfolio/pulseweather/OfflineRetryTest.kt) failed once. Osaka stayed visible at 11°C until retry returned 19°C. |

## Two more apps

- **[Ledger Lite](docs/run.md#ledger-lite)** keeps spending totals separate by currency. [Android entry test](Android/LedgerLite/app/src/androidTest/java/com/jianwang/portfolio/ledgerlite/EntryFlowTest.kt) checks that USD 1.15 survives as 115 cents. [iOS amount tests](Apps/LedgerLite/Tests/MoneyTests.swift)
- **[Spot Journal](docs/run.md#spot-journal)** lets people save a photo without a location. The [iOS test](Apps/SpotJournal/UITests/JournalTests.swift) reopens a bundled photo after simulated location denial. [Android recovery test](Android/SpotJournal/app/src/androidTest/java/com/jianwang/portfolio/spotjournal/EntryFlowTest.kt)

## Review the work

[Japanese timer case study](docs/timer-case-study.ja.md) · [Architecture](docs/architecture.md) · [Testing](docs/testing.md) · [Timing samples](docs/performance.md) · [Accessibility findings](docs/accessibility.md) · [Evidence index](docs/readiness.md)

The [recordings and transcripts](docs/demos/README.md) use synthetic data. Sync Notes works locally by default on Android and falls back to local storage on unsigned iOS. [CloudKit and Firestore setup](docs/sync-notes-sync.md) describes the remaining provider checks. CI covers virtual devices. Physical-device accessibility, signed capabilities and store distribution remain open.

[SwiftUI projects](Apps/) · [Android projects](Android/) · [Changelog](CHANGELOG.md) · [Roadmap](ROADMAP.md) · [MIT license](LICENSE)
