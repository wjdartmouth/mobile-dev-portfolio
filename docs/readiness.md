# Portfolio readiness and evidence index

This index is the handoff checklist for an interview-ready portfolio. It
separates repository evidence from work that still requires a Mac, a simulator,
a physical device, or a developer-owned cloud project.

**Target handoff:** 31 January 2027  
**Index last reviewed:** 29 December 2026  
**Current main:** 8aac7707a6eb71f4f4767df6914d9a4f6baffe21

## Evidence status

| Area | Verified evidence | Status | Remaining proof |
| --- | --- | --- | --- |
| Android build and unit tests | Android CI matrix runs assembleDebug and testDebugUnitTest for all five apps | ✅ Repository/CI verified | Optional signed release build |
| iOS build and domain tests | iOS CI runs on macos-15 with generated projects and simulator XCTest | ✅ Repository/CI verified | Team ID and physical-device signing |
| iOS UI smoke | Ledger Lite and Pulse Weather UI schemes are in iOS CI | ✅ CI configuration verified | Broader UI smoke coverage |
| iOS screenshots | Committed frames exist for all five apps. Focus Timer, Spot Journal, and Ledger Lite are the earlier `macos-15` frames. Pulse Weather and Sync Notes are iPhone 27.2 / iOS 27.2 frames from macOS 26.6.2 with Xcode 27.2. Manual workflow and provenance manifest exist | ⚠️ Workflow not run | Successful five-app artifact and manifest from the manual workflow |
| Android screenshots | Committed AVD frames for English, Japanese, and selected font scale | ✅ Artifact committed | Optional dark-mode/device variants |
| Accessibility | Code labels, scalable text, target-size checklist, Android font-scale notes | ⚠️ Partial device evidence | VoiceOver, Dynamic Type, and TalkBack gesture pass |
| Offline and sync | Pulse Weather cache/error path and Sync Notes local-first/conflict docs/tests | ✅ Design and domain evidence | Reproducible two-device sync walkthrough |
| Performance | Repeatable scenarios and instrumentation protocol in docs/performance.md | ⚠️ Protocol only | Observed Instruments/Macrobenchmark results |
| Interview Q&A | 18 app-specific questions with Japanese summaries | ✅ Repository evidence | Rehearsal and any role-specific additions |
| Security hygiene | No production credentials; optional cloud setup is documented | ✅ Repository policy | Final history/ignore audit |
| Final packaging | This index and roadmap | ⚠️ In progress | Release notes, verified dates, final screenshot links |

A check marked “repository/CI verified” does not imply physical-device,
signed-build, accessibility, performance, or cloud-provider verification.

## Required January closeout

Complete these in order and record the exact commit and date for each:

1. Run the manual iOS Screenshots workflow from the release candidate commit.
   Download the evidence artifact and confirm every app row in manifest.md is
   status=ok before linking it.
2. Run the iOS accessibility pass: VoiceOver, Dynamic Type, primary flows,
   charts, map, editor, and timer. Record device, OS, build, and exceptions.
3. Run the Android TalkBack gesture pass and a large-font/display-size pass.
   Keep the existing honest limitations if a surface cannot be tested.
4. Execute at least one iOS and one Android scenario from docs/performance.md.
   Record sample size, median, P95 where meaningful, device/OS, build, and
   sanitized trace notes. Do not fill the table with estimates.
5. Rehearse the two-device Sync Notes flow in local mode first. Enable
   CloudKit or Firestore only in a developer-owned project if needed; never
   commit configuration or change production data.
6. Update README, per-app READMEs, and this index with last-verified dates.
7. Add short release notes per app and create the final readiness checklist
   entry for the release candidate. Tagging is optional until the evidence is
   complete.

## Release-candidate packet

The final packet should contain:

- the release-candidate commit SHA;
- successful Android and iOS CI URLs;
- the iOS screenshot workflow URL and downloaded manifest;
- the accessibility verification date and device matrix;
- the performance result table and reproduction steps;
- the Sync Notes walkthrough and its local/cloud boundary;
- links to docs/interview-qa.md and the per-app READMEs;
- a short list of known limitations.

Do not add TestFlight, Play track, App Store, production Firebase, or CloudKit
data to this public packet. The portfolio can be interview-ready without
publishing or deploying an app.

## Interview handoff summary

The intended 45-minute walkthrough is:

1. Product map: five paired apps and the capability matrix.
2. One deep dive: Pulse Weather networking/cache or Sync Notes conflict policy.
3. One platform contrast: SwiftData/CloudKit versus Room/Firestore.
4. Evidence tour: CI, screenshot manifest, accessibility notes, and performance
   results.
5. Trade-offs and limitations: signing, cloud enablement, widgets, and device
   verification.

This index is complete only when each open “remaining proof” item is either
completed with evidence or explicitly deferred with a reason.
