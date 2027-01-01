# Roadmap — Mid-level mobile portfolio (Japan)

**Owner:** Jian Wang  
**Applications window:** ~May 2027 (mid-level mobile roles in Japan)  
**Hard readiness date:** **March 2027** (feature freeze + interview packet)  
**Repo:** [wjdartmouth/mobile-dev-portfolio](https://github.com/wjdartmouth/mobile-dev-portfolio)

This roadmap turns the current five paired apps (iOS + Android) into work that reads as **experienced mid-level ownership**: tests, CI, accessibility, offline/sync depth, localization, performance, and polished bilingual docs.

## Progress

Use the [changelog](CHANGELOG.md) for dated work and the [evidence index](docs/readiness.md) for verified scope. The November–January sections below preserve the original planning milestones. The implementation sequence prioritizes recovery and data integrity in Phase 1, device regressions and measurements in Phase 2, recruiting materials in Phase 3, and release verification in Phase 4. Optional feature ideas stay in the backlog.

## Success criteria (March 2027 checklist)

- [x] Generate all five Xcode projects and run unsigned app and UI schemes on a simulator.
- [x] Assemble all Android debug builds, run domain tests and exercise the five flows on API 34.
- [x] Check localized controls at larger text sizes. [Audit findings](docs/accessibility.md)
- [x] Ship icons, English and Japanese strings and example screens for all five apps.
- [x] Document the [local and cloud paths](docs/sync-notes-sync.md) with isolated emulator tests.
- [x] Publish bilingual introductions, interview material, observed timings and a replayable demo.
- [ ] Check physical-device signing, screen-reader navigation and supported widget capabilities.
- [ ] Repeat sync on installed clients with isolated accounts and verify recovery after reconnect.
- [x] Capture the final release-candidate manifest and write release notes.
- [ ] Maintain weekly updates through the freeze.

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

The baseline, domain suites and UI coverage have landed. Crash logging and Sync Notes periodic background work remain optional follow-ups. Screen-reader gestures require a device pass.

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

The current implementation keeps the five apps and adds [sync recovery](docs/sync-notes-sync.md), [device tests](docs/testing.md) and [measurements](docs/performance.md). The sixth app and shared-module proposals remain optional.

---

## Phase 3 — Polish & interview packet (Feb 2027)

| Work | Review |
| --- | --- |
| Entry points | [English](README.md) and [日本語](README.ja.md) with CI, platform and license badges, a [launch guide](docs/run.md) and [app gallery](docs/screenshots/README.md) |
| Recovery | [Three captioned clips and transcripts](docs/demos/README.md) plus a [Japanese timer case study](docs/timer-case-study.ja.md) |
| Interview | [18 questions with code and test references](docs/interview-qa.md) and [two timed bilingual walkthroughs](docs/walkthrough.md) |
| Performance | [List scrolling and trace notes](docs/performance.md) and [iOS thumbnail tests](Apps/SpotJournal/Tests/JournalThumbnailTests.swift) |
| Test fixtures | Synthetic notes and forecasts in [disposable test builds](scripts/demos/). The optional debug menu is deferred. |
| Security | [Signing and cloud exclusions](.gitignore) and [review scope](docs/readiness.md) |

The 45-minute interview agenda links each topic to a test or recording. Allow time for live questions and adjust the scripts to the speaker’s pace.

---

## Phase 4 — Freeze & ship the portfolio (March 2027)

Feature work is frozen for the March packet. The [release notes](docs/release-notes.md) describe the five app pairs. The [evidence index](docs/readiness.md) records the candidate, tested environments, remaining limitations and the checks to repeat after a fix.

| Milestone | Outcome or remaining work |
| --- | --- |
| Freeze | Keep changes to fixes, evidence and packaging. Reserve `portfolio-2027.03` for the reviewed release. |
| Evidence | [Verified iOS manifest](docs/screenshots/ios-manifest.md), [Android frames](docs/screenshots/README.md), bilingual introductions and per-app notes. |
| Interview | [Timed scripts and independent review exercise](docs/walkthrough.md). Live delivery and a fresh reviewer's timing still need people. |
| Distribution | [Focus Timer Android 16 preparation](docs/distribution.md). Play internal testing requires the owner's account, upload key and test phones. |
| April | Review beta feedback and decide whether to submit. Add a store link only after publication. |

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

- [ ] Profile photo-heavy lists and investigate scrolling on dedicated hardware.
- [ ] Verify VoiceOver and TalkBack gestures on devices.
- [ ] Consider periodic background work for Sync Notes and privacy-preserving crash reporting.
- [ ] Revisit a shared design system or sixth app after the release packet.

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

- [README.md](README.md) — English overview and [Japanese edition](README.ja.md)
- [docs/architecture.md](docs/architecture.md) — shared patterns
- [Android/README.md](Android/README.md) — Android matrix & Firebase notes
- Per-app READMEs under `Apps/*` and `Android/*`

---

*Living document. Update the checklist as work lands. See the changelog for revisions.*
