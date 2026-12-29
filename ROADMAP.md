# Roadmap — Mid-level mobile portfolio (Japan)

**Owner:** Jian Wang  
**Applications window:** ~May 2027 (mid-level mobile roles in Japan)  
**Hard readiness date:** **March 2027** (feature freeze + interview packet)  
**Repo:** [wjdartmouth/mobile-dev-portfolio](https://github.com/wjdartmouth/mobile-dev-portfolio)

This roadmap turns the current five paired apps (iOS + Android) into work that reads as **experienced mid-level ownership**: tests, CI, accessibility, offline/sync depth, localization, performance, and polished bilingual docs.

## Progress

- **28 Dec 2026 (Readiness packaging):** Added [docs/readiness.md](docs/readiness.md), an evidence index separating CI-verified work from pending iOS screenshots, device accessibility, performance measurements, sync walkthrough, and final release notes. No new test or screenshot success is claimed.

- **21 Dec 2026 (Performance evidence protocol):** Added [docs/performance.md](docs/performance.md) with repeatable iOS/Android scenarios, debug-only instrumentation examples, measurement rules, and an evidence table. No performance numbers are claimed until the scenarios are run.

- **14 Dec 2026 (Interview packet):** Added [docs/interview-qa.md](docs/interview-qa.md) with 18 app-specific questions, Japanese summaries, and explicit boundaries for CI, screenshots, accessibility, performance, offline behavior, and cloud credentials. The iOS screenshot workflow remains manual and has not been run.

- **5 Dec 2026 (Polish and evidence):** Spot Journal unit tests on iOS and Android. Ledger Lite and Pulse Weather iOS UI smoke schemes. Pulse Weather Android WorkManager refresh with retry. Focus Timer Android instrumentation test, run on emulator AVD `portfolio_api34` and kept out of CI. Android screenshots (en, ja, font scale 1.3) from that AVD. Later the same day, iOS frames for Focus Timer, Spot Journal, and Ledger Lite were committed from the `macos-15` screenshot job. Not done: VoiceOver, a TalkBack gesture pass, Dynamic Type, Pulse Weather and Sync Notes iOS screenshots, widget / Live Activity CI, a Team ID. A 6th app was not started.
- **2 Dec 2026 (Week B — Product polish):** English and Japanese copy for all five apps (`Apps/*/Resources/Localizable.xcstrings` and `InfoPlist.xcstrings`; Android `values/strings.xml` and `values-ja/strings.xml`, with `resourceConfigurations` and `locales_config.xml`). Accessibility labels, scalable type, and 44 pt / 48 dp targets landed with [docs/accessibility.md](docs/accessibility.md). Original icons replaced the empty iOS slots and the generic Android vectors. A 6th app was not started. Still Phase 1.
- **30 Nov 2026 (Week A — Quality, continued):** iOS GitHub Actions (`.github/workflows/ios.yml`) on `macos-15` with Xcode 16. The workflow picks an available iPhone simulator by UDID, uses no signing secrets, runs XCTest for Focus Timer, Pulse Weather, Ledger Lite, and Sync Notes, and runs `xcodebuild build` for Spot Journal. Spot Journal still has no unit tests. The Focus Timer test action does not build or sign the widget / Live Activity.
- **16 Nov 2026 (Week A — Quality):** Extracted pure domain policies for the focus cycle, Open-Meteo decode, ledger filter/totals/CSV, and note last-write-wins on iOS and Android. XCTest and JUnit cover Focus Timer, Pulse Weather, Ledger Lite, and Sync Notes. GitHub Actions runs `assembleDebug` and `testDebugUnitTest` for all five Android apps. iOS CI was still a Mac-local `xcodebuild test` at the end of that week. Icons, JA strings, WorkManager, UI tests, and a 6th app were unchanged.

---

## Success criteria (March 2027 checklist)

**5 Dec 2026 — Sync Notes sync documentation:** Added [docs/sync-notes-sync.md](docs/sync-notes-sync.md) with the local-first flow, deterministic revision/timestamp conflict policy, CloudKit setup, Firebase setup, and interview talking points.

- [ ] All five iOS apps open via XcodeGen, build, and run on simulator with your Team
- [x] All five Android apps `assembleDebug` green in CI (unsigned `assembleRelease` still open)
- [x] Unit tests for domain logic on both platforms for all 5 apps (Spot Journal added 5 Dec 2026)
- [x] UI smoke tests for ≥2 apps (Ledger Lite and Pulse Weather iOS schemes in CI; Focus Timer Android instrumentation test is outside CI)
- [x] GitHub Actions: Android Gradle CI (`assembleDebug` + unit tests, all five apps)
- [x] GitHub Actions: iOS on `macos-15` (unsigned simulator; device signing still needs a Team ID on a Mac)
- [x] Real app icons (iOS 1024 set + Android adaptive mipmaps). Android emulator screenshots are in `docs/screenshots/` (5 Dec 2026). iOS simulator frames for all five apps are committed. Focus Timer, Spot Journal, and Ledger Lite are the earlier `macos-15` frames. Pulse Weather and Sync Notes were captured on 29 Dec 2026 from iPhone 27.2 / iOS 27.2 with Xcode 27.2 on macOS 26.6.2. The manual screenshot workflow has not been run
- [x] Japanese + English strings for the user-visible copy in all five apps
- [x] Accessibility pass in code (labels, Dynamic Type / font scale, hit targets) plus [docs/accessibility.md](docs/accessibility.md). A device VoiceOver / TalkBack pass is still open
- [x] Sync Notes cloud path documented with a 5-minute enable guide (CloudKit / Firebase)
- [x] Root README + this roadmap + per-app READMEs current (29 Dec 2026 documentation pass)
- [x] Readiness evidence index added in [docs/readiness.md](docs/readiness.md)
- [x] Sample interview Q&A added in [docs/interview-qa.md](docs/interview-qa.md)
- [ ] Optional 6th “sophisticated” app (or major module) demonstrating senior-leaning depth
- [ ] Public repo looks actively maintained (weekly commits through the freeze)

---

## Phase 0 — Baseline (done as of Nov 2026)

| Item | Status |
|------|--------|
| Five SwiftUI apps under `Apps/` | ✅ |
| Five Compose apps under `Android/` | ✅ (`assembleDebug` verified) |
| Per-app feature READMEs | ✅ |
| Architecture notes | ✅ `docs/architecture.md` |
| Repo rename to `mobile-dev-portfolio` | ✅ |

---

## Phase 1 — Harden the five (Nov–Dec 2026)

**Theme:** Make existing apps look like someone who ships, not someone who demos.

### November 2026

| Work | Why mid-level JP hiring cares |
|------|-------------------------------|
| Replace placeholder app icons (iOS asset catalogs + Android mipmaps) | First visual signal in any screen share |
| Explicit empty / loading / error UI audit on every screen | Shows product sense, not only happy paths |
| Privacy / permission copy review (EN); draft JA strings file | Japan apps expect careful permission UX |
| Focus Timer: document App Group + widget / Glance setup end-to-end | Widgets are a common interview differentiator |
| Spot Journal: photo storage size limits + delete/export flows | Media apps fail interviews on edge cases |
| Add CONTRIBUTING-style “how I work in this repo” note (short) | Signals ownership habits |

### December 2026

| Work | Why |
|------|-----|
| **Unit tests**: timer math, weather decoding, ledger aggregates, note merge policy | Mid-level = tests without being asked |
| **Android**: WorkManager retry for weather refresh / note sync hooks | Background work is a classic Android interview topic |
| **iOS**: XCTest for services; Swift Testing where appropriate | Same bar on Apple stack |
| **GitHub Actions**: Android `assembleDebug` matrix for all five apps | Green badges on README |
| Accessibility: VoiceOver labels, TalkBack `contentDescription`, large text smoke | JP enterprise / consumer bars increasingly require a11y |
| Crash / non-fatal logging hooks (OSLog / Timber) behind a debug flag | Shows production instincts without adding Analytics PII |

Unit tests and both GitHub Actions matrices (Android `assembleDebug` + unit tests, iOS unsigned simulator XCTest) landed in November 2026. Spot Journal domain tests landed on 5 Dec 2026. Week B (2 Dec 2026) added Japanese and English strings, the accessibility checklist and the matching UI changes, and real icons. The same 5 Dec pass added Ledger Lite and Pulse Weather iOS UI smoke schemes and Pulse Weather Android WorkManager refresh.

**Exit criteria for Phase 1:** CI green for Android and an iOS macOS workflow in the repo; test suites exist for ≥3 apps; icons not placeholders; a11y checklist started. Those items are in. UI smoke tests for two iOS apps and Pulse Weather WorkManager refresh are also in. Still open inside Phase 1: crash logging, Sync Notes WorkManager hooks, broader UI coverage, and a device accessibility pass. Phase 1 is not a full exit until those move or are explicitly deferred.

---

## Phase 2 — Depth: networking, offline, sync (+ optional 6th app) (Jan 2027)

**Theme:** Sophistication that mid-level candidates are expected to discuss fluently.

### Networking & offline

- Pulse Weather: stale-while-revalidate cache, connectivity banner, retry with backoff
- Shared networking errors mapped to user-visible copy (EN/JA)
- Certificate / ATS notes; no plaintext secrets

### Sync depth (Sync Notes)

- Document conflict policy (last-write-wins vs field merge) with a diagram in `docs/`
- iOS: CloudKit zone + subscription sketch; keep local fallback default
- Android: optional Firestore enable guide; Room as source of truth
- Multi-device demo script for interviews (2 simulators / emulator + device)

### Optional 6th sophisticated app (pick one)

Choose **one** to add under `Apps/` + `Android/` if bandwidth allows:

| Candidate | Mid-level signal |
|-----------|------------------|
| **Habit Coach** | Notifications scheduling, widgets, streaks, local analytics charts |
| **Receipt Capture** | Camera pipeline, on-device ML (Vision / ML Kit), structured OCR → Ledger |
| **Team Pulse** | Lightweight chat or status board with auth + realtime (Firebase / AppSync style) |
| **Modular Design System sample** | Shared UI kit module consumed by 2+ apps (package modularization) |

Prefer depth on one new app over shallow clones of the existing five.

### Platform craft

- iOS: modularization via local Swift packages for Shared models (Focus Timer already hints at this)
- Android: extract `:core:ui` / `:core:data` modules if a 6th app lands
- Design tokens (color / type / spacing) documented once, reused

**Exit criteria for Phase 2:** Offline/sync story interview-ready; either a serious 6th app **or** equivalent modularization + sync depth PRs.

---

## Phase 3 — Polish & interview packet (Feb 2027)

**Theme:** Make the repo and your narrative bilingual and defensible.

| Work | Deliverable |
|------|-------------|
| Performance pass | Scroll jank check on journal/ledger lists; image downsampling; Instruments / Macrobenchmark notes |
| Instrumentation | Optional Debug menu: env banner, fake clock for timer, mock weather |
| Bilingual docs | Root README JP section kept current; app store–style JA blurbs |
| `docs/interview-qa.md` | 15–20 Q&As mapped to these apps (MVVM, sync, widgets, Room vs SwiftData, etc.) |
| Screenshot pack | Light + dark, JP device locale where possible → `docs/screenshots/` |
| README badges | CI status, platforms, license |
| Security hygiene | `.gitignore` audit; no keys; Sync Notes Firebase instructions only |

**Exit criteria for Phase 3:** You can run a 45-minute technical interview using only this repo + `interview-qa.md`.

---

## Phase 4 — Freeze & ship the portfolio (March 2027)

**Theme:** Stop adding features. Package for applications.

| Week focus | Actions |
|------------|---------|
| Early March | Feature freeze; bugfix only; tag `portfolio-2027.03` |
| Mid March | Final screenshots; short release notes per app; update root README “Last verified” dates |
| Late March | Readiness checklist (top of this file) all checked; practice walkthroughs in JP + EN |
| After freeze | Only CI fixes / typo fixes until applications start (~May 2027) |

**Do not** start a 7th app in March. Depth and clarity beat novelty.

---

## Weekly cadence (routine)

Target: **1 meaningful commit series per week** through March 2027.

Suggested rotation (repeat):

1. **Week A — Quality:** tests, CI, lint, a11y  
2. **Week B — Product polish:** empty states, icons, copy (EN/JA), screenshots  
3. **Week C — Sophistication:** offline, sync, widgets, WorkManager, modularization, or 6th-app slice  
4. **Week D — Narrative:** README/ROADMAP/interview-qa updates reflecting what shipped  

If a week slips, prefer closing a quality debt over starting a new feature.

---

## Sophistication backlog (pick from as capacity allows)

### Already partially in place
- Focus Timer widgets (WidgetKit / Glance)
- Live Activity path (iOS)
- Open-Meteo networking without API keys
- CloudKit-ready + local fallback (iOS Sync Notes)
- Optional Firestore (Android Sync Notes)

### High value next

**Next (still Phase 1):** crash logging, Sync Notes WorkManager hooks, broader UI coverage, and a device accessibility pass, not a 6th app. Strings, icons, and the accessibility checklist landed on 2 Dec 2026. Two iOS UI smoke schemes and Pulse Weather WorkManager refresh landed on 5 Dec 2026.

- [x] GitHub Actions Android matrix (16 Nov 2026)
- [x] XCTest / JUnit for domain logic (16 Nov 2026 for four apps; Spot Journal on 5 Dec 2026)
- [x] GitHub Actions iOS matrix (30 Nov 2026; unsigned simulator, dynamic iPhone UDID)
- [x] XCUITest smoke for Ledger Lite and Pulse Weather (5 Dec 2026). Compose UI tests are still open  
- [x] WorkManager scheduled refresh for Pulse Weather (5 Dec 2026). Sync Notes WorkManager hooks are still open  
- [x] Japanese `strings.xml` / `Localizable.xcstrings` (2 Dec 2026)
- [ ] Design system module  
- [x] Macrobenchmark / Instruments measurement protocol in [docs/performance.md](docs/performance.md); observed measurements remain open  
- [x] App icon set + adaptive icons (2 Dec 2026)
- [x] Accessibility checklist — code plus [docs/accessibility.md](docs/accessibility.md). 5 Dec 2026 added an emulator font-scale check and a TalkBack service bind. VoiceOver, Dynamic Type, and a TalkBack gesture pass are still open
- [x] Conflict-resolution diagram for Sync Notes  
- [ ] 6th sophisticated app (see Phase 2)

### Nice to have (post-freeze or stretch)
- [ ] Flutter or KMP experiment *as a separate folder* (only if it strengthens the story; not required for March)
- [ ] TestFlight / internal Play track links (private)
- [ ] Architecture Decision Records (ADRs) for persistence & sync choices

---

## Risks & mitigations

| Risk | Mitigation |
|------|------------|
| Mac/Xcode access gaps | XcodeGen `project.yml` stays the source of the project. iOS CI on `macos-15` is the unsigned compile/test proof. Device signing still needs a Team ID on a Mac. Record the last-verified date when that changes. |
| CloudKit/Firebase friction | Local-first demos by default; cloud as optional appendix |
| Scope creep past March | Freeze rule; park ideas in this backlog |
| Docs drift from code | Weekly narrative rotation (Week D) |

---

## Related docs

- [README.md](README.md) — hiring-facing overview (EN + JP summary)
- [docs/architecture.md](docs/architecture.md) — shared patterns
- [Android/README.md](Android/README.md) — Android matrix & Firebase notes
- Per-app READMEs under `Apps/*` and `Android/*`

---

*Living document. Update the checklist as work lands. Last plan revision: 29 December 2026.*
