# Portfolio evidence and open checks

[English](../README.md) · [日本語](../README.ja.md) · [Quick start](run.md) · [Interview guide](interview-qa.md) · [Change history](../CHANGELOG.md)

## What a reviewer can reproduce

| Area | Evidence | Limit |
| --- | --- | --- |
| Android | [Seven checks on `d3df4ff`](https://github.com/wjdartmouth/mobile-dev-portfolio/actions/runs/52957320999) include five Debug builds and JVM suites, one API 34 job for the five connected flows, and an isolated Firebase rules job. | Activity recreation retains the process. [Focus Timer](demos/README.md#focus-timer) separately demonstrates process death. |
| iOS | [Ten schemes on the same revision](https://github.com/wjdartmouth/mobile-dev-portfolio/actions/runs/52957320996) cover five logic suites and five UI suites with unsigned simulator builds. CI checks for the embedded Focus Timer widget. | Widget installation, app groups, Live Activities and signed capabilities still need hardware. |
| First launch | [Setup and timings](run.md) include a fresh Android clone and two CI launches under 15 minutes on prepared environments. | Tool installation and first dependency downloads can take longer. |
| Recovery | [Captioned examples](demos/README.md) include a real process restart, a simulated server with two Room stores and a weather service that fails once. [Timer case study](timer-case-study.ja.md) covers clock changes. | The [provider checklist](sync-notes-sync.md) separates rule testing from signed CloudKit and installed Firestore clients. |
| Visual review | [Android Japanese light and dark gallery](screenshots/README.md) links to English and iOS captures. | Existing [iOS frames](ios-screenshot-evidence.md) come from different runs. A single release-candidate manifest is still open. |
| Accessibility | [Findings and follow-up](accessibility.md) cover localized control names, Android target sizes, scaled text and iOS audits. | The TalkBack probe was inconclusive. Check speech, focus order, remaining clipping and contrast manually. |
| Performance | [Raw samples and trace notes](performance.md) document a paired timer interaction and two scrolling scenarios. [Thumbnail tests](../Apps/SpotJournal/Tests/JournalThumbnailTests.swift) check decoded size. | Shared virtual devices limit comparisons. Measure CPU, peak memory and frame deadlines on dedicated hardware. |
| Interview | [18 questions](interview-qa.md), [presentation cues](walkthrough.md) and bilingual transcripts link back to the code. | The timing check uses estimated speaking rates. A presenter should adjust pauses and examples for the role. |

The build links above pin a passing Phase 2 baseline. See [Phase 3 checks](https://github.com/wjdartmouth/mobile-dev-portfolio/pull/15/checks) for the proposed changes, including the new Spot Journal decoder.

## Credentials and personal data

The [ignore rules](../.gitignore) cover service configuration, local environments, keystores, Apple signing material and generated recordings. The Phase 3 review checked representative paths with `git check-ignore` and searched tracked filenames and text for signing files, private-key headers and common cloud and GitHub token formats. No matches were found. This check covers the reviewed tree only. It cannot establish that older commits or arbitrary binary data are free of secrets.

Demo fixtures use synthetic records and local services. Keep account data and real personal photos out of screenshots and recordings. Follow the [Sync Notes setup](sync-notes-sync.md) for optional provider tests. The default build needs no service account.

## Release candidate

1. Freeze a commit and link both CI runs. Run the [manual iOS screenshot workflow](ios-screenshot-evidence.md) on that SHA, inspect all five manifest entries and refresh any changed Android frames.
2. On signed hardware test the camera, location and notification permission paths, widget installation, app groups and Live Activities. Repeat the [screen-reader walkthrough](accessibility.md#manual-walkthrough-and-remaining-checks).
3. With isolated accounts, repeat the two-client conflict, deletion, reconnect and account switch cases. Confirm that another account cannot see the first account's notes.
4. Record the release SHA, dates, device matrix, open findings and short release notes per app. Keep private cloud data and distribution credentials out of the packet.
