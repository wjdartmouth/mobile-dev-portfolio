# Mobile Development Portfolio

[![Android CI](https://github.com/wjdartmouth/mobile-dev-portfolio/actions/workflows/android.yml/badge.svg)](https://github.com/wjdartmouth/mobile-dev-portfolio/actions/workflows/android.yml)
[![iOS CI](https://github.com/wjdartmouth/mobile-dev-portfolio/actions/workflows/ios.yml/badge.svg)](https://github.com/wjdartmouth/mobile-dev-portfolio/actions/workflows/ios.yml)

**Author:** Jian Wang  
**Goal:** Mid-level mobile developer roles in Japan (applications from ~May 2027)  
**Readiness target:** Interview-ready by **March 2027**  
**Repo:** [wjdartmouth/mobile-dev-portfolio](https://github.com/wjdartmouth/mobile-dev-portfolio)  
**License:** MIT

Five production-shaped apps, each implemented on **iOS (SwiftUI)** and **Android (Jetpack Compose)**. This is not a collection of weekend toys — it is a deliberate portfolio for hiring conversations: real persistence, real networking, explicit error/empty/loading states, widgets where they earn their place, and architecture you can defend in an interview.

---

## 採用担当向けサマリー（日本語）

| 項目 | 内容 |
|------|------|
| **目的** | 日本のミドルレベル向けモバイルエンジニア職（目安: 2027年5月頃から応募） |
| **準備完了目標** | **2027年3月**までに面接で語れる完成度 |
| **構成** | 同一コンセプトのアプリを **iOS 5本 + Android 5本**（計10プロジェクト） |
| **技術** | iOS: Swift / SwiftUI / SwiftData / WidgetKit など · Android: Kotlin / Compose / Room / Glance など |
| **方針** | デモ止まりではなく、永続化・同期・オフライン・日英の文言・アクセシビリティ・テスト／CI まで段階的に厚くする |
| **テスト / CI** | Android は 5 アプリの単体テスト + `assembleDebug`（Spot Journal を含む）。iOS は未署名シミュレータで XCTest（5 アプリのドメイン）と Ledger Lite / Pulse Weather の UI スモーク。実機署名は Mac 上の Team ID が必要 |
| **ロードマップ** | 詳細は [ROADMAP.md](ROADMAP.md)（2026年11月 → 2027年3月） |

コードをそのままクローンして Xcode / Android Studio で動かせます。CloudKit・Firebase・実機署名など環境依存の部分は各 README に正直に書いてあります。

---

## Who this is for / career goal

| | |
|--|--|
| **Audience** | Recruiters and hiring engineers evaluating mid-level mobile candidates in Japan |
| **Career target** | Mid-level iOS / Android / cross-platform mobile roles (May 2027 applications) |
| **Portfolio deadline** | Feature freeze + screenshots + interview notes by **March 2027** |
| **Languages** | Product UIs ship English and Japanese (`Localizable.xcstrings`, `values/strings.xml` + `values-ja`). Docs stay English-primary with a JP hiring summary |

This repo exists so a hiring manager can open it, run an app in under 15 minutes, and have a concrete technical conversation — not a slide deck of screenshots alone.

---

## Portfolio philosophy

1. **Depth over quantity** — Five paired apps beat fifteen half-finished demos. Each app owns a clear pillar (widgets, maps/media, networking, structured data, sync).
2. **Production patterns** — MVVM, protocol-backed services, offline-first where it matters, loading / empty / error UI, privacy strings, no hardcoded API secrets.
3. **Parity with intent** — iOS and Android share product intent; implementations use platform-idiomatic APIs (SwiftData vs Room, WidgetKit vs Glance, CloudKit vs optional Firestore).
4. **Honest limitations** — Signing, CloudKit containers, Firebase `google-services.json`, and what accessibility was not device-checked are documented instead of papered over.
5. **Continuous sophistication** — From Nov 2026 → Mar 2027 the weekly cadence hardens tests, CI, a11y, localization, and one additional sophisticated app (see [ROADMAP.md](ROADMAP.md)).

---

## Apps at a glance

| App | Product pitch | iOS (SwiftUI) | Android (Compose) |
|-----|---------------|---------------|-------------------|
| **Focus Timer** | Pomodoro timer with history charts, notifications, home/lock widgets | [`Apps/FocusTimer`](Apps/FocusTimer) | [`Android/FocusTimer`](Android/FocusTimer) |
| **Spot Journal** | Photo + short note + map pin journal | [`Apps/SpotJournal`](Apps/SpotJournal) | [`Android/SpotJournal`](Android/SpotJournal) |
| **Pulse Weather** | Current + forecast weather (Open-Meteo, no API key) | [`Apps/PulseWeather`](Apps/PulseWeather) | [`Android/PulseWeather`](Android/PulseWeather) |
| **Ledger Lite** | Personal expense tracker with filters, charts, CSV export | [`Apps/LedgerLite`](Apps/LedgerLite) | [`Android/LedgerLite`](Android/LedgerLite) |
| **Sync Notes** | Notes with cloud sync path + local-first fallback | [`Apps/SyncNotes`](Apps/SyncNotes) | [`Android/SyncNotes`](Android/SyncNotes) |

Per-app feature READMEs live next to the source (both platforms).

---

## Full tech matrix

### iOS (Swift 5.9+ · SwiftUI · iOS 17+)

| Capability | Focus Timer | Spot Journal | Pulse Weather | Ledger Lite | Sync Notes |
|------------|:-----------:|:------------:|:-------------:|:-----------:|:----------:|
| SwiftUI + MVVM | ✅ | ✅ | ✅ | ✅ | ✅ |
| SwiftData / local persistence | ✅ | ✅ | cache files | ✅ | ✅ |
| async/await networking | | | ✅ Open-Meteo | | |
| MapKit + CoreLocation | | ✅ | ✅ geocode | | |
| Camera / PhotosPicker | | ✅ | | | |
| WidgetKit (Home / Lock) | ✅ | | | | |
| ActivityKit Live Activity | ✅ | | | | |
| Local notifications | ✅ | | | | |
| Swift Charts | ✅ | | ✅ | ✅ | |
| CSV / share sheet export | | | | ✅ | |
| CloudKit sync layer | | | | | ✅ |
| Accessibility + Dark Mode | ✅ | ✅ | ✅ | ✅ | ✅ |
| Unit tests (domain) | ✅ cycle + duration | ✅ save, search, pin, photo scale | ✅ Open-Meteo decode | ✅ filter, totals, CSV | ✅ last-write-wins |

### Android (Kotlin · Jetpack Compose · minSdk 26 · targetSdk 34)

| Capability | Focus Timer | Spot Journal | Pulse Weather | Ledger Lite | Sync Notes |
|------------|:-----------:|:------------:|:-------------:|:-----------:|:----------:|
| Compose + MVVM (ViewModel) | ✅ | ✅ | ✅ | ✅ | ✅ |
| Room + DataStore | ✅ | ✅ | cache | ✅ | ✅ |
| OkHttp / kotlinx serialization networking | | | ✅ Open-Meteo | | |
| Location + OSM / Leaflet map (no Maps API key) | | ✅ | | | |
| Camera / photo picker | | ✅ | | | |
| Glance app widget | ✅ | | | | |
| Notifications | ✅ | | | | |
| Charts (Compose canvas / custom) | ✅ | | ✅ | ✅ | |
| CSV share via Intent | | | | ✅ | |
| Optional Firestore sync | | | | | ✅ (off by default) |
| Material 3 + contentDescriptions | ✅ | ✅ | ✅ | ✅ | ✅ |
| Unit tests (domain, JVM) | ✅ cycle + duration | ✅ save, search, pin | ✅ Open-Meteo decode | ✅ filter, totals, CSV | ✅ last-write-wins |

Cross-cutting details: [docs/architecture.md](docs/architecture.md). Final handoff status: [docs/readiness.md](docs/readiness.md).

---

## Architecture notes

Shared shape on both platforms:

```
App entry → ViewModels → Services (protocols) → Persistence / Network
                ↓
              Views (SwiftUI / Compose)
```

| Concern | iOS approach | Android approach |
|---------|--------------|------------------|
| UI state | `@Observable` / `ObservableObject` | `ViewModel` + `StateFlow` / Compose state |
| Persistence | SwiftData, JSON file cache, UserDefaults / App Group | Room, DataStore, file cache |
| Networking | `URLSession` + async/await | OkHttp + coroutines |
| Sync | CloudKit-ready protocol + local fallback (Sync Notes) | Room always; Firestore optional flag |
| Widgets | WidgetKit + ActivityKit (Focus Timer) | Glance (Focus Timer) |
| DI / testability | Protocol-backed services for fakes & previews | Interfaces + ViewModel injection |

Interview angle: explain *why* Pulse Weather uses a file cache instead of SwiftData/Room, and *why* Sync Notes stays usable with cloud disabled.

Domain rules that hiring loops like to probe now have direct tests on both platforms: Focus Timer’s phase cycle and duration formatting, Spot Journal’s save / search / pin rules (and the iOS photo longest-side fit), Pulse Weather’s Open-Meteo decoding and WMO copy, Ledger Lite’s filters / totals / category buckets / CSV, and Sync Notes’ revision-then-`updatedAt` merge. The two Spot Journal save rules are not the same: iOS requires a trimmed title, and Android accepts a title, a note, or a photo. Commands are in [docs/testing.md](docs/testing.md). Android CI runs `assembleDebug` and those unit tests for all five apps. iOS CI runs the five XCTest bundles on an unsigned simulator, plus separate Ledger Lite and Pulse Weather UI smoke schemes. This Linux checkout cannot run `xcodebuild`.

---

## How to open & run

### iOS (Mac + Xcode 15+)

Each iOS app ships a XcodeGen `project.yml` (no checked-in `.xcodeproj`).

```bash
brew install xcodegen
cd Apps/FocusTimer   # or SpotJournal / PulseWeather / LedgerLite / SyncNotes
xcodegen generate
open *.xcodeproj
```

1. Select the app scheme.
2. Set your **Signing Team**.
3. Run on simulator or device (iOS 17.0+).
4. Focus Timer widgets: add the Widget extension target to the Home Screen; Live Activities need a capable device/simulator.
5. Sync Notes CloudKit: enable iCloud + the container in Signing & Capabilities (local mode works without it).

Manual Xcode project creation is documented in each app README if you prefer not to use XcodeGen.

### Android (Android Studio Hedgehog+ · JDK 17 · SDK 34)

```bash
cd Android/FocusTimer   # or SpotJournal / PulseWeather / LedgerLite / SyncNotes
./gradlew :app:assembleDebug
# APK: app/build/outputs/apk/debug/app-debug.apk
```

Or **File → Open** the app folder in Android Studio and press Run.  
Do **not** commit `local.properties`, `google-services.json`, or APKs.  
All five Android apps have verified `assembleDebug` success on this portfolio’s CI workstation snapshot (Nov 2026).

See [Android/README.md](Android/README.md) for the Android matrix and Firebase enable steps.

---

## What each app proves in an interview

Use these as talking-point anchors (expand with code walkthroughs):

| App | Prove you can… |
|-----|----------------|
| **Focus Timer** | Ship background-adjacent UX: timers, notifications, App Group / widget timelines, Live Activity or Glance updates without blocking the UI thread. |
| **Spot Journal** | Combine media + location + persistence; explain permission flows, map choice (MapKit vs OSM), and photo storage strategy. |
| **Pulse Weather** | Own a networking stack: decode, caching, offline UX, units, and graceful API failure — with zero secret keys. |
| **Ledger Lite** | Model structured domain data (categories, filters, aggregates), charts, and CSV export / share. |
| **Sync Notes** | Design sync as a *layer*: local-first, conflict policy, cloud optional — defend CloudKit vs Firestore tradeoffs for JP product contexts. |

Deeper bullets live in each app’s README (`Interview talking points` sections on iOS). The rehearsal packet is [docs/interview-qa.md](docs/interview-qa.md), with 18 app-specific questions, Japanese summaries, and explicit evidence limits.

---

## Screenshots

Android frames below were taken with `adb exec-out screencap` from a running debug build. They are not mockups.

| | |
|--|--|
| **AVD** | `portfolio_api34` |
| **Device profile** | `pixel_6` (Google) |
| **System image** | `system-images;android-34;google_apis;x86_64` |
| **Reported model** | `sdk_gphone64_x86_64`, Android 14, API 34, ABI `x86_64` |
| **Host** | Linux cloud VM with KVM. Emulator 37.3.10.0, `-gpu swiftshader_indirect`, no window |
| **Size** | 1080×2400 |

English (`en-US` app locale) and Japanese (`ja-JP` app locale) are both in each folder. `android-en-font-1.3.png` is font scale 1.3, not a display-size change.

| App | English | Japanese |
|-----|---------|----------|
| Focus Timer | [android-en.png](docs/screenshots/focus-timer/android-en.png) | [android-ja.png](docs/screenshots/focus-timer/android-ja.png) |
| Spot Journal | [android-en.png](docs/screenshots/spot-journal/android-en.png) | [android-ja.png](docs/screenshots/spot-journal/android-ja.png) |
| Pulse Weather | [android-en.png](docs/screenshots/pulse-weather/android-en.png) | [android-ja.png](docs/screenshots/pulse-weather/android-ja.png) |
| Ledger Lite | [android-en.png](docs/screenshots/ledger-lite/android-en.png) | [android-ja.png](docs/screenshots/ledger-lite/android-ja.png) |
| Sync Notes | [android-en.png](docs/screenshots/sync-notes/android-en.png) | [android-ja.png](docs/screenshots/sync-notes/android-ja.png) |

![Focus Timer, English, AVD portfolio_api34](docs/screenshots/focus-timer/android-en.png)

![Ledger Lite, Japanese, AVD portfolio_api34](docs/screenshots/ledger-lite/android-ja.png)

iOS frames are committed at `docs/screenshots/<app>/ios.png` for all five apps. They are simulator screenshots, not mockups.

Focus Timer, Spot Journal, and Ledger Lite keep the earlier `macos-15` frames. Those two runs used the same simulator. They were not recaptured.

| | |
|--|--|
| **Runs** | [47464323373](https://github.com/wjdartmouth/mobile-dev-portfolio/actions/runs/47464323373) (cancelled after Focus Timer), [47466094132](https://github.com/wjdartmouth/mobile-dev-portfolio/actions/runs/47466094132) (Focus Timer, Spot Journal, Ledger Lite saved) |
| **Simulator** | iPhone 17 Pro Max, iOS 26.2, UDID `3E44926A-DE61-4F89-B5C6-C88573CF235E` |
| **Chosen by** | `.github/scripts/select-iphone-simulator.py` |
| **Xcode** | 16.4 (build 16F6) |
| **Size** | 1320×2868 |

Pulse Weather and Sync Notes were captured on 29 Dec 2026 from a macOS simulator host, because this Linux checkout cannot run `xcodebuild` and the manual workflow `.github/workflows/ios-screenshots.yml` was not dispatched.

| | |
|--|--|
| **Host** | macOS 26.6.2 (25G83), Apple Silicon |
| **Simulator** | iPhone 27.2, iOS 27.2, UDID `9F256545-D5C8-4211-A20D-E169D3D3E5D2` |
| **Xcode** | 27.2 (27B52) |
| **Capture** | `xcrun simctl io screenshot` after an unsigned simulator install |
| **Size** | 1206×2622 |
| **Source commit** | `8aac7707a6eb71f4f4767df6914d9a4f6baffe21` (`main`) |

The screenshot build passes `CODE_SIGN_ENTITLEMENTS` pointing at `.github/scripts/empty.entitlements` so an unsigned simulator can install the app. Product entitlements are unchanged. Focus Timer is launched with `-SkipNotificationPrompt`, so the notification alert is not in that frame. Pulse Weather was granted location and given simulator coordinates 35.681236, 139.767125. Sync Notes launched only after `CloudKitNoteSyncService` skipped `CKContainer` when the unsigned image had no CloudKit entitlement; otherwise that initializer traps and the documented local fallback never appears.

| App | iOS frame |
|-----|-----------|
| Focus Timer | [ios.png](docs/screenshots/focus-timer/ios.png) |
| Spot Journal | [ios.png](docs/screenshots/spot-journal/ios.png) |
| Pulse Weather | [ios.png](docs/screenshots/pulse-weather/ios.png) |
| Ledger Lite | [ios.png](docs/screenshots/ledger-lite/ios.png) |
| Sync Notes | [ios.png](docs/screenshots/sync-notes/ios.png) |

The earlier `macos-15` screenshot job failed to compile Pulse Weather and Sync Notes. Those app-target errors are fixed on `main` (`79f0cdc`, `6293f79`). Screenshot capture is no longer part of `ios.yml`. It is the manual workflow `.github/workflows/ios-screenshots.yml` (`workflow_dispatch` only). That workflow has not been run. The Pulse Weather and Sync Notes frames above were captured later on a macOS simulator host. No stand-in images were added. The green iOS CI run [52317870348](https://github.com/wjdartmouth/mobile-dev-portfolio/actions/runs/52317870348) on `main` (`8aac770`) is the seven test jobs: five domain schemes plus `LedgerLiteUI` and `PulseWeatherUI`.

![Focus Timer, iPhone 17 Pro Max, iOS 26.2](docs/screenshots/focus-timer/ios.png)

![Spot Journal, iPhone 17 Pro Max, iOS 26.2](docs/screenshots/spot-journal/ios.png)

![Pulse Weather, iPhone 27.2, iOS 27.2](docs/screenshots/pulse-weather/ios.png)

![Ledger Lite, iPhone 17 Pro Max, iOS 26.2](docs/screenshots/ledger-lite/ios.png)

![Sync Notes, iPhone 27.2, iOS 27.2](docs/screenshots/sync-notes/ios.png)

## Honest limitations

| Topic | Reality |
|-------|---------|
| **iOS build verification** | Run [47466094132](https://github.com/wjdartmouth/mobile-dev-portfolio/actions/runs/47466094132) and run [47467467552](https://github.com/wjdartmouth/mobile-dev-portfolio/actions/runs/47467467552) on `macos-15`, Xcode 16.4, iPhone 17 Pro Max, iOS 26.2 (UDID `3E44926A-DE61-4F89-B5C6-C88573CF235E`) completed the five domain-test jobs and the Ledger Lite UI smoke test. The second run did not include screenshot capture. Later `main` iOS CI, including [52317870348](https://github.com/wjdartmouth/mobile-dev-portfolio/actions/runs/52317870348) on `8aac770`, also ran `PulseWeatherUI`. Domain-test actions still do not install those apps or the Focus Timer widget. Device signing still needs a Team ID. This Linux VM did not run `xcodebuild`. |
| **Android build verification** | On 5 Dec 2026, `testDebugUnitTest` passed locally for all five apps (OpenJDK 17.0.21.1, compile SDK 34, build-tools 34.0.0). GitHub Actions runs the same `assembleDebug` and `testDebugUnitTest` tasks. Focus Timer’s instrumentation smoke test passed on the emulator below; it is not in that CI job. |
| **App icons** | Each app has a committed icon: iOS 1024 pt default, dark, and tinted PNGs, plus Android adaptive foreground / background / monochrome mipmaps. They are original geometric marks (timer arc, map pin, sun and pulse, ledger, overlapping notes), not a trademark. |
| **Widgets / Live Activities** | Need correct signing, App Groups, and (for Live Activities) capable hardware. |
| **CloudKit (Sync Notes iOS)** | Requires Apple Developer Program + iCloud container. Local fallback is the default demo path. |
| **Firebase (Sync Notes Android)** | Off by default. Enabling needs your own Firebase project + `google-services.json` (never commit secrets). |
| **Screenshots** | Android PNGs are from AVD `portfolio_api34`. iOS PNGs for Focus Timer, Spot Journal, and Ledger Lite are the earlier iPhone 17 Pro Max / iOS 26.2 frames. Pulse Weather and Sync Notes iOS PNGs are from iPhone 27.2 / iOS 27.2 on macOS 26.6.2 with Xcode 27.2. The manual workflow `.github/workflows/ios-screenshots.yml` has not been run. No mockups. |
| **Tests / CI** | Android unit tests and an `assembleDebug` matrix are on GitHub Actions, including Spot Journal. iOS XCTest for all five apps, plus the Ledger Lite and Pulse Weather UI smoke schemes, is on the same `macos-15` workflow (see [docs/testing.md](docs/testing.md)). The Focus Timer Android instrumentation test is in the project and was run on the emulator; it is not in CI. Domain-test actions still do not install those apps or the Focus Timer widget. Full signing and a device install still need a Team ID on a Mac. |

---

## Roadmap & weekly improvement

**Path:** November 2026 → March 2027 readiness → May 2027 applications.

| Phase | Theme |
|-------|--------|
| Nov–Dec 2026 | Harden the existing five (tests, CI, a11y, error states, icons) |
| Jan 2027 | Networking / offline / sync depth; optional 6th sophisticated app |
| Feb 2027 | Polish, instrumentation, performance, bilingual docs, sample interview Q&A |
| Mar 2027 | Feature freeze, screenshots, release notes, readiness checklist |

Full plan with concrete work items: **[ROADMAP.md](ROADMAP.md)**.

A recurring routine drives weekly commits (tests, polish, or a sophistication slice) so the repo keeps looking like active, experienced ownership — not a one-shot dump.

**28 Dec 2026, Readiness packaging:** Added [docs/readiness.md](docs/readiness.md), an evidence index that separates CI-verified work from pending iOS screenshots, device accessibility, performance measurements, a sync walkthrough, and final release notes. No new test or screenshot success is claimed.

**21 Dec 2026, Performance evidence protocol:** Added [docs/performance.md](docs/performance.md) with repeatable iOS/Android scenarios, debug-only instrumentation examples, measurement rules, and an evidence table. No performance numbers are claimed until the scenarios are run.

**14 Dec 2026, Interview packet:** Added [docs/interview-qa.md](docs/interview-qa.md) with 18 app-specific questions, Japanese summaries, and explicit boundaries for CI, screenshots, accessibility, performance, offline behavior, and cloud credentials. The iOS screenshot workflow remains manual and has not been run.

**7–8 Dec 2026, iOS screenshot evidence:** Documented the manual [iOS Screenshots](.github/workflows/ios-screenshots.yml) workflow and its provenance manifest. The workflow still has not been run. At that date, committed iOS frames were Focus Timer, Spot Journal, and Ledger Lite only.

**5 Dec 2026, Polish and evidence:** Spot Journal domain tests on both platforms, Ledger Lite and Pulse Weather iOS UI smoke schemes, Pulse Weather Android WorkManager refresh, a Focus Timer Android instrumentation test, and [docs/sync-notes-sync.md](docs/sync-notes-sync.md). Android screenshots (English, Japanese, and font scale 1.3) came from emulator AVD `portfolio_api34`. iOS frames for Focus Timer, Spot Journal, and Ledger Lite were later committed from the `macos-15` screenshot job. Remaining hardcoded main-flow strings were localized. VoiceOver was not run. TalkBack 14.2.0 was enabled on the emulator and then turned off; there was no gesture walk. iOS was not compiled on this Linux VM. Widgets and Live Activities are still outside CI. A sixth app was not added.

**2 Dec 2026 (Asia/Hong_Kong), Week B — Product polish:** Japanese and English strings in all five apps (`Localizable.xcstrings` / `InfoPlist.xcstrings`, Android `values` + `values-ja`), an accessibility checklist that is also applied in the UIs ([docs/accessibility.md](docs/accessibility.md)), and original app icons on both platforms. Widgets and Live Activities are still outside CI. Device and App Store signing still need a Team ID.

**30 Nov 2026 (Asia/Hong_Kong), Week A — Quality, continued:** iOS GitHub Actions CI for all five apps (unsigned simulator, dynamic iPhone destination). XCTest for four apps; Spot Journal is compile-only.

**16 Nov 2026 (Asia/Hong_Kong), Week A — Quality:** domain policies extracted for the timer, weather decode, ledger aggregates, and note merge; unit tests on iOS and Android for those four apps; Android CI matrix for all five. Icons, Japanese strings, WorkManager, UI tests, and a sixth app were not part of that pass. How the repo is worked: [CONTRIBUTING.md](CONTRIBUTING.md).

---

## Repository layout

```
Apps/                 # iOS SwiftUI — XcodeGen project.yml per app
  FocusTimer/
  SpotJournal/
  PulseWeather/
  LedgerLite/
  SyncNotes/
Android/              # Android Compose — standalone Gradle projects
  FocusTimer/
  SpotJournal/
  PulseWeather/
  LedgerLite/
  SyncNotes/
docs/
  architecture.md
  interview-qa.md       # bilingual interview rehearsal packet
  ios-screenshot-evidence.md  # manual iOS screenshot workflow and provenance
  performance.md        # measurement protocol and evidence template
  readiness.md          # final evidence index and January handoff checklist
  sync-notes-sync.md    # local-first sync, conflict policy, CloudKit / Firebase setup
  testing.md          # how to run XCTest and Gradle unit tests
  accessibility.md    # VoiceOver / TalkBack checklist and what is still unchecked
  screenshots/        # per-app folders for PNGs
.github/workflows/    # Android CI, iOS CI (unsigned simulator), manual iOS screenshots
CONTRIBUTING.md       # layout, generate, test, what not to commit
ROADMAP.md            # Nov 2026 → Mar 2027 plan
README.md             # this file
LICENSE
```

---

## License & contact

MIT — see [LICENSE](LICENSE). Code may be referenced in portfolios and interviews.

**Author:** Jian Wang  
**GitHub:** [wjdartmouth](https://github.com/wjdartmouth)  
**Contact:** _(add preferred email / LinkedIn before applications)_

---

*Last documentation pass: 29 December 2026 · Target handoff: 31 January 2027*
