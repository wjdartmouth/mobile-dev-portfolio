# Portfolio evidence · 1 January 2027

[English](../README.md) · [日本語](../README.ja.md) · [Release notes](release-notes.md) · [Run an app](run.md) · [Interview guide](interview-qa.md)

## Post-merge verification

[PR #17](https://github.com/wjdartmouth/mobile-dev-portfolio/pull/17) merged as [`e419a3d`](https://github.com/wjdartmouth/mobile-dev-portfolio/commit/e419a3de491ee441cf4a75b2cd3360d95dc0a2d1) on 1 January 2027. Its tree matches the final PR revision `099cda3`. The [Android run](https://github.com/wjdartmouth/mobile-dev-portfolio/actions/runs/53078016422) and [iOS run](https://github.com/wjdartmouth/mobile-dev-portfolio/actions/runs/53078016415) cover that merge. The [final recording run](https://github.com/wjdartmouth/mobile-dev-portfolio/actions/runs/53074781233) and [simulator replay](https://github.com/wjdartmouth/mobile-dev-portfolio/actions/runs/53074781631) passed on `099cda3`. The gallery below keeps the original capture dates and hashes.

For subsequent changes, run [the offline release checks](testing.md#release-checks) with `bash scripts/check-release.sh`. The workflow validates the checked-in evidence alongside the platform builds. New screenshots still require a separate capture and visual review.

## Frozen candidate

The March interview packet uses [candidate `28f1a06`](https://github.com/wjdartmouth/mobile-dev-portfolio/tree/28f1a06ac8b74b0a5e9ca09a34f15dc4efa8500d). All four Actions runs below are associated with that revision. The manual simulator workflow checked out the candidate directly. Pull-request jobs used GitHub's test merge `adb8fe42195cd80700707a235850157121609c74` over `5c87b3f`. A GitHub comparison found zero file differences between the candidate and that test merge. Subsequent commits leave app sources unchanged.

| Check | Reproduction and result | Limits |
| --- | --- | --- |
| [Android CI](https://github.com/wjdartmouth/mobile-dev-portfolio/actions/runs/53071348952) | Seven jobs. Five clean Debug builds and JVM suites, five connected flows on a Pixel 6 API 34 emulator, and Auth/Firestore emulator rules. [Commands](testing.md) | A recreated activity can retain its process. The timer recording separately exercises process death. |
| [iOS CI](https://github.com/wjdartmouth/mobile-dev-portfolio/actions/runs/53071349003) | Ten unsigned simulator schemes across the five apps, including the widget packaging check and a photo relaunch with simulated location denial. | Camera hardware, Live Activities, App Groups and widget installation require signed-device tests. |
| [iOS screenshots](https://github.com/wjdartmouth/mobile-dev-portfolio/actions/runs/53071348897) | Five English Debug launches on macOS 15. [Manifest](screenshots/ios-manifest.md) records simulator, runtime, Xcode, hashes and sizes. [Method and earlier failure](ios-screenshot-evidence.md) | Pulse Weather uses an injected offline state. Sync Notes uses local storage. |
| [Android recordings](https://github.com/wjdartmouth/mobile-dev-portfolio/actions/runs/53071348944) | Japanese timer restart, two Room stores with a simulated server and a fixed weather retry. [Twenty gallery frames](screenshots/README.md) cover Japanese light and dark modes and English at 1.0× and 1.3×. | The [captioned clips](demos/README.md) use the original verified takes. Timer readings vary between runs. |
| [Android 16 installation](https://github.com/wjdartmouth/mobile-dev-portfolio/actions/runs/53071348944/job/164339343133) | Focus Timer upgraded from code 1 to 2 with 24:54 preserved. After uninstall and fresh install the clock advanced from 25:00 to 24:55 with notifications denied. [Build and permission checks](distribution.md) | Debug APKs use one CI signing key. Release bundle checks are unsigned. A Play-delivered update remains untested. |

Run `python3 scripts/verify-portfolio.py` from a clean checkout of the **packet** to check local links, gallery dimensions and the five iOS digests. Use `python3 scripts/check-room-upgrades.py` to repeat the SQL fixture checks for Focus Timer, Ledger Lite and Sync Notes. These passed for migration, rollback and row preservation. The SQL tests do not install an old SwiftData model or validate real-device migrations.

A [later replay](https://github.com/wjdartmouth/mobile-dev-portfolio/actions/runs/53073932727/job/164347663808) on the documentation commit stopped before recording when UI Automator returned a null accessibility root. The recorder now requires a fresh dump before parsing XML. [Regression tests](../scripts/demos/test_capture.py) cover stale data, incomplete XML and a persistent failure. The gallery retains the original verified captures.

If a fix changes app code or the capture workflow, freeze a new commit. Run both platform suites, the recordings and the manual iOS screenshot workflow on that revision. Inspect each frame, replace the affected images and manifest, verify the packet, and update the links and date together.

## Evidence for interviews

- **Recovery.** [Timer design case](timer-case-study.ja.md) and [Sync Notes provider boundaries](sync-notes-sync.md) explain the clocks and conflict policy. The Android upgrade test keeps one account-free installation on the same emulator.
- **Accessibility.** [Recorded checks and open findings](accessibility.md) cover localized controls, target sizes and scaling. The TalkBack probe was inconclusive. Repeat speech, focus order, contrast and clipping on phones.
- **Performance.** [Samples and traces](performance.md) include frequent missed frame deadlines in two Debug lists. The iOS [preview tests](../Apps/SpotJournal/Tests/JournalThumbnailTests.swift) check decoded size. Profile allocations, CPU and frames on dedicated hardware before inferring an improvement.
- **Interview rehearsal.** Both [scripts](walkthrough.md) fit the 90-second and five-minute cue sheets in an automated timing pass with measured clips. At 120 English words or 260 Japanese characters per minute the long versions finished around 4:49 and 4:48. The live speaker and independent 30-second demo discovery exercise remain open. [Earlier launch timings](run.md) predate the Android SDK update.

## Repository audit

Reviewed the full fetched Git history, including reachable remote-tracking branches and commit messages. Checked paths for service credentials, signing keys, database files, private exports, IDE settings and build products. Searched text for private-key headers, common provider tokens, embedded login URLs, quoted credentials and personal contact details. Address-like matches were release numbers, bot attribution or GitHub no-reply addresses. The five checked-in Gradle wrapper JARs have identical digests. No matching secrets or unexpected generated outputs were identified. Pattern matching cannot rule out arbitrary secrets, unreachable history, private forks or binary payloads.

[Ignore rules](../.gitignore) exclude local environments, service configuration, keystores, profiles, bundles, diagnostics and raw captures. Verify with `git ls-files -ci --exclude-standard` and `git check-ignore -v` on example paths. Use synthetic records only. Keep signed products, account details, real photos and logs out of the public packet.

## Remaining owner and device checks

1. On signed hardware, verify camera, location, notifications, widget installation, App Groups and Live Activities. Complete the [screen-reader walkthrough](accessibility.md#manual-walkthrough-and-remaining-checks).
2. With isolated accounts on two installed clients, exercise conflicting edits, offline deletion, reconnect and switching accounts. Check that one account cannot read another's notes.
3. Run the [independent reviewer exercise](walkthrough.md) in both languages. Confirm the support and privacy URLs after merge.
4. Before distribution, complete [Google Play internal testing](distribution.md), review signed upgrades and resolve beta feedback. No account enrollment, track upload, store submission or public release has occurred.
