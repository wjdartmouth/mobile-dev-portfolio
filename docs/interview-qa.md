# Interview Q&A

This is a rehearsal guide for a 30–45 minute walkthrough of the portfolio.
Answers are intentionally tied to code and documentation in this repository.
Where a capability has not been device-verified, the answer says so.

## Product and architecture

### 1. What does this portfolio demonstrate?

**Answer.** Five product-shaped apps are implemented twice: SwiftUI on iOS and
Jetpack Compose on Android. The shared product intent is deliberate, but each
platform uses its native persistence, networking, widget, and background-work
choices. The pillars are timer/background-adjacent UX, media and location,
networking and caching, structured data/export, and local-first sync.

**日本語の要点:** 5つのアプリをiOSとAndroidで実装し、共通の要件と各OSらしい設計の
両方を示しています。

### 2. Why use MVVM and protocol-backed services here?

**Answer.** Views render state; view models coordinate user actions; services
own networking, location, persistence, or sync. Protocols make the boundary
replaceable for tests and previews. This keeps pure policies—such as weather
decoding, ledger totals, timer transitions, and note merging—independent of
SwiftData, Room, or a live network.

**日本語の要点:** UIと副作用を分離し、プロトコルでテスト用の偽物を注入できる構成です。

### 3. Why are there separate iOS and Android implementations?

**Answer.** A cross-platform abstraction would hide the platform tradeoffs this
portfolio is meant to discuss. SwiftData and Room, WidgetKit and Glance, and
CloudKit and Firestore have different lifecycle and operational models. The
repository keeps the user-facing concept aligned while letting the code be
idiomatic.

### 4. What is the testing strategy?

**Answer.** Pure domain rules are tested on both platforms: timer cadence and
formatting, Spot Journal save/search/pin rules, Open-Meteo decoding, Ledger
Lite filtering/totals/CSV, and Sync Notes conflict resolution. GitHub Actions
runs Android debug assembly plus JVM tests for all five apps, and iOS XCTest
jobs on an unsigned simulator. Ledger Lite and Pulse Weather also have iOS UI
smoke schemes.

**Evidence boundary.** CI is not a signed-device test. The Focus Timer Android
instrumentation test was run on the documented emulator but is not part of CI.

## Offline, networking, and sync

### 5. How does Pulse Weather behave when the network fails?

**Answer.** It uses Open-Meteo without an API key, decodes the response through a
testable service, and keeps a local file cache. The UI can present cached data
and an error/retry state instead of treating the network as the source of
truth. The next hardening step is to record measured retry/backoff behavior
and a connectivity-banner pass.

**日本語の要点:** ネットワーク障害時もキャッシュを表示し、再試行できる設計です。
APIキーはリポジトリに置きません。

### 6. Why is Pulse Weather's cache not SwiftData or Room?

**Answer.** The payload is a small replaceable snapshot rather than a relational
domain that needs queries, migrations, or relationships. A file cache keeps
the example focused and makes stale-while-revalidate behavior visible. I
would move to a database if the product needed history, multiple cities, or
fine-grained invalidation.

### 7. Explain Sync Notes' conflict policy.

**Answer.** The local-first path remains usable with cloud disabled. When two
versions meet, the higher revision wins; equal revisions use `updatedAt`; an
equal timestamp keeps the local value deterministically. The policy is
documented and unit-tested, so it is explainable rather than an accidental
side effect of transport order.

**Trade-off.** Last-write-wins is simple but can overwrite independent field
edits. Field-level merge would preserve more work but needs per-field clocks,
deletion semantics, and a clearer conflict UI.

### 8. How would you enable cloud sync safely?

**Answer.** iOS uses a CloudKit-ready layer and requires the developer to add
their own container and signing capabilities. Android keeps Room as the source
of truth and documents Firestore as an optional path. No Firebase config,
production credential, or live cloud data belongs in this repository.

### 9. How would you demonstrate multi-device sync in an interview?

**Answer.** Start with local mode on two simulators/emulators, create edits with
known revision/timestamp values, then enable the optional provider only in a
developer-owned project. Show the local record first, the transport boundary,
the conflict decision, and the resulting UI. Record the exact environment and
do not call an unsigned simulator run a real-device demonstration.

## Platform craft and accessibility

### 10. What is the strongest iOS-specific example?

**Answer.** Focus Timer combines SwiftUI state with local notifications,
WidgetKit/App Groups, and a Live Activity path. The main app remains usable
without the extension. The CI test action does not claim to sign or exercise
the widget and Live Activity; those need the appropriate entitlements and
Team ID.

### 11. What is the strongest Android-specific example?

**Answer.** Focus Timer uses Compose and a Glance widget, while Pulse Weather
and Sync Notes provide practical background-work and caching discussions.
Pulse Weather schedules a WorkManager refresh with exponential backoff and
retries a failed fetch. Android CI still runs `assembleDebug` and JVM unit
tests only, so that worker is not exercised as a background job in CI. Sync
Notes does not yet use WorkManager for note sync.

### 12. What accessibility work is complete?

**Answer.** The code includes labels/content descriptions, scalable text, and
44-point iOS / 48-dp Android target intent. Android font scale 1.3 screenshots
and a UI-automator content-description dump were recorded. The remaining gap
is an honest one: there has not yet been a complete screen-by-screen VoiceOver
run, Dynamic Type run, or TalkBack gesture walk.

**日本語の要点:** コード上の対応とAndroidのフォント拡大確認は済んでいますが、
VoiceOver/TalkBackの実機相当の通し確認は未完了です。

### 13. What would you verify before calling accessibility done?

**Answer.** On iOS, run VoiceOver and Dynamic Type across the primary flows,
including the map, editor, charts, and timer. On Android, run TalkBack through
the same flows, test font scale and display size, and inspect focus order.
Record device, OS, build, date, and known exceptions in
[docs/accessibility.md](accessibility.md).

## Performance, evidence, and security

### 14. How would you measure performance rather than guess?

**Answer.** Establish a repeatable scenario first: cold launch, weather refresh,
Ledger Lite list scroll, and Spot Journal image loading. Capture Instruments
signposts/time profiler data on iOS and a Macrobenchmark or equivalent timing
note on Android. Compare a baseline and a change, with device, OS, build, and
sample count recorded. Current repository status: this measurement pass is
still open; no performance number is claimed.

### 15. What evidence does the screenshot workflow provide?

**Answer.** The manual macOS workflow builds and installs unsigned simulator
apps, captures PNGs, and writes a manifest with commit, Xcode, simulator,
per-app status, dimensions, and SHA-256. A screenshot is evidence only when
its row is `status=ok` and the workflow succeeds. The workflow has not yet
been run after its provenance improvements. Committed `ios.png` frames now
exist for all five apps: the earlier three from `macos-15`, and Pulse Weather
plus Sync Notes from a 29 Dec 2026 macOS simulator capture on iPhone 27.2 /
iOS 27.2 with Xcode 27.2.

### 16. What is the security posture?

**Answer.** Network demos use no API key, Firebase is optional, and
`google-services.json`, local properties, signing material, and production
credentials are excluded. Cloud instructions describe setup without changing
live data. A final pre-freeze pass should still audit the ignore rules and
history for accidental secrets.

## Ownership and trade-offs

### 17. Why not build a sixth app now?

**Answer.** Five paired apps already cover the core interview surface. A sixth
app is lower value than closing evidence gaps: broader UI smoke coverage,
Sync Notes WorkManager hooks, performance measurements, accessibility
verification, bilingual docs, and a workflow-backed iOS screenshot pack. Ledger Lite
and Pulse Weather already have iOS UI smoke schemes, and Pulse Weather already
has WorkManager refresh. I would add a sixth app only if it demonstrates
depth that the existing five cannot.

### 18. What would you ship next?

**Answer.** First run and review the iOS screenshot workflow. Next document a
small, reproducible performance/instrumentation baseline. Then complete the
device accessibility pass and package release notes, verified dates, and a
final readiness checklist. The order reduces the risk of polishing claims
that have not been observed.

## Walkthrough close

A concise closing statement is:

> “The portfolio is intentionally honest about its evidence. CI proves
> unsigned simulator builds and domain tests; the screenshot manifest proves
> exactly which simulator images were captured; optional cloud paths are
> local-first and credential-free by default; the remaining work is measured
> device accessibility, performance evidence, and final packaging.”
