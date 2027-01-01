# Changelog

## Phase 4 · Portfolio release candidate · 1 January 2027

- Published [notes for all five apps](docs/release-notes.md) and an [independent review exercise](docs/walkthrough.md).
- Updated Focus Timer for Android 16. Added checks for the unsigned bundle, installation over the prior build, and a fresh installation with notifications denied.
- Fixed tab parsing in the iOS screenshot manifest. Added an offline check for the five image digests and the portfolio links.
- Prepared [Google Play testing material](docs/distribution.md). Store submission remains separate.

## Phase 3 · Portfolio and interview materials

- Added English and Japanese entry points, recorded recovery scenarios and an interview guide.
- Added display-sized photo decoding for Spot Journal list rows and map pins on iOS.

## Phase 2 · Device regression tests

[PR #14](https://github.com/wjdartmouth/mobile-dev-portfolio/pull/14) extended coverage to five Android device flows and five iOS UI schemes with accessibility checks and paired Focus Timer measurements. See the [evidence index](docs/readiness.md).

## Phase 1 · Recovery and data integrity

[PR #12](https://github.com/wjdartmouth/mobile-dev-portfolio/pull/12) and [PR #13](https://github.com/wjdartmouth/mobile-dev-portfolio/pull/13) cover timer recovery, pending note mutations, exact accounting and forecast cache isolation.

## 2026 project log

These entries describe the state at the time of each change. For current verification see [readiness](docs/readiness.md).

**29 Dec 2026** · Added iOS frames for Pulse Weather and Sync Notes. See [capture provenance](docs/ios-screenshot-evidence.md).

**28 Dec 2026, Readiness packaging:** Added [docs/readiness.md](docs/readiness.md), an evidence index that separates CI-verified work from pending iOS screenshots, device accessibility, performance measurements, a sync walkthrough, and final release notes. No new test or screenshot success is claimed.

**21 Dec 2026, Performance evidence protocol:** Added [docs/performance.md](docs/performance.md) with repeatable iOS/Android scenarios, debug-only instrumentation examples, measurement rules, and an evidence table. No performance numbers are claimed until the scenarios are run.

**14 Dec 2026, Interview packet:** Added [docs/interview-qa.md](docs/interview-qa.md) with 18 app-specific questions, Japanese summaries, and explicit boundaries for CI, screenshots, accessibility, performance, offline behavior, and cloud credentials. The iOS screenshot workflow remains manual and has not been run.

**7–8 Dec 2026, iOS screenshot evidence:** Documented the manual [iOS Screenshots](.github/workflows/ios-screenshots.yml) workflow and its provenance manifest. The workflow still has not been run. At that date, committed iOS frames were Focus Timer, Spot Journal, and Ledger Lite only.

**5 Dec 2026, Polish and evidence:** Spot Journal domain tests on both platforms, Ledger Lite and Pulse Weather iOS UI smoke schemes, Pulse Weather Android WorkManager refresh, a Focus Timer Android instrumentation test, and [docs/sync-notes-sync.md](docs/sync-notes-sync.md). Android screenshots (English, Japanese, and font scale 1.3) came from emulator AVD `portfolio_api34`. iOS frames for Focus Timer, Spot Journal, and Ledger Lite were later committed from the `macos-15` screenshot job. Remaining hardcoded main-flow strings were localized. VoiceOver was not run. TalkBack 14.2.0 was enabled on the emulator and then turned off; there was no gesture walk. iOS was not compiled on this Linux VM. Widgets and Live Activities are still outside CI. A sixth app was not added.

**2 Dec 2026 (Asia/Hong_Kong), Week B — Product polish:** Japanese and English strings in all five apps (`Localizable.xcstrings` / `InfoPlist.xcstrings`, Android `values` + `values-ja`), an accessibility checklist that is also applied in the UIs ([docs/accessibility.md](docs/accessibility.md)), and original app icons on both platforms. Widgets and Live Activities are still outside CI. Device and App Store signing still need a Team ID.

**30 Nov 2026 (Asia/Hong_Kong), Week A — Quality, continued:** iOS GitHub Actions CI for all five apps (unsigned simulator, dynamic iPhone destination). XCTest for four apps; Spot Journal is compile-only.

**16 Nov 2026 (Asia/Hong_Kong), Week A — Quality:** domain policies extracted for the timer, weather decode, ledger aggregates, and note merge; unit tests on iOS and Android for those four apps; Android CI matrix for all five. Icons, Japanese strings, WorkManager, UI tests, and a sixth app were not part of that pass. How the repo is worked: [CONTRIBUTING.md](CONTRIBUTING.md).
