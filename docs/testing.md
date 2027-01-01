# Running tests

Domain policies are pure (no SwiftData, Room, or UI). View models and repositories call them. Coverage is all five apps. Spot Journal’s iOS and Android save rules differ, and the tests lock that difference instead of inventing one shared rule.

## Release checks

Run the [same checks as GitHub Actions](../.github/workflows/release-checks.yml) from a Git checkout with Bash and Python 3.10 or later. No SDK, emulator, account or network access is needed. Stage any new files first. The checker uses Git's list of tracked paths and reads the working copies.

```bash
bash scripts/check-release.sh
```

The workflow runs on pull requests, pushes to `main` and manual dispatch. On a pull request, the logged SHA identifies GitHub's test merge. After merging, check the release, Android and iOS results on the same `main` commit.

| Check | What a failure means |
| --- | --- |
| Tracked paths | Git tracks a file covered by a repository `.gitignore` rule. Review the file and the rule. This check cannot detect arbitrary secrets. |
| Interview packet | A local link, heading, thumbnail, gallery dimension or media digest differs from the reviewed packet. External links and the visual content still need review. |
| Localization | Check matching Android string names and nonempty text in default and Japanese resources. The current iOS catalogs use explicit translated English and Japanese string units, including permission and widget text. Review wording and layout on devices. |
| Regression tests | The release verifier or Android recorder accepted bad input or rejected a valid fixture. |
| SQLite migrations | Inspect the [fixture checks](../scripts/check-room-upgrades.py) for rollback and data preservation. Repeat upgrades on installed apps separately. |

### Updating reviewed media

Keep the [iOS workflow manifest](screenshots/ios-manifest.md) with the exact five PNGs from its [successful capture](ios-screenshot-evidence.md). For Android, inspect the four frames per app and keep each `android-ja.png` identical to `android-ja-light.png`. Review all changed [demo clips](demos/README.md) against their transcripts.

After an intentional Android or GIF update, rebuild [the digest list](media.sha256) from the repository root in Bash. Inspect the diff against the intended files and rerun the checks. CI never refreshes the list.

```bash
(cd docs && shasum -a 256 demos/*.gif screenshots/*/android-{en,en-font-1.3,ja-dark,ja-light}.png | LC_ALL=C sort -k2 > media.sha256)
git diff -- docs/media.sha256
bash scripts/check-release.sh
```

## Android (required CI path)

Run from the repository root with [JDK 17 and the Android SDK](run.md#android).

```bash
for app in FocusTimer PulseWeather LedgerLite SyncNotes SpotJournal; do
  (cd "Android/$app" && ./gradlew :app:assembleDebug :app:testDebugUnitTest) || break
done
```

Reports land in `app/build/reports/tests/testDebugUnitTest/`. GitHub Actions (`.github/workflows/android.yml`) runs the same two tasks for every app on Ubuntu with Temurin 17. SDK setup uses `android-actions/setup-android@v4` and installs Platform Tools, SDK platforms 34 and 36, and Build Tools 34.0.0 and 35.0.0. See [the separate API 36 install checks](distribution.md).

What the tests lock in:

| App | Cases |
|-----|--------|
| Focus Timer | Elapsed-time recovery (see below), long-break cadence, zero completed count, break → focus, `0` / `65` / `3660` duration formatting, minute → seconds |
| Pulse Weather | Request ordering, cache selection, Open-Meteo forecast and geocoding fixtures, missing `results` / `precipitation_probability` / current weather, codes 0 Clear, 61 Rain, 95 Thunderstorm, unknown → Unknown |
| Ledger Lite | USD and JPY parsing, blank search, category and case-insensitive search, per-currency totals, category buckets sorted by total, CSV comma handling |
| Sync Notes | Order by revision, update time and mutation ID. Check tombstones, retry and stale acknowledgements. [Recorded two-store example](demos/README.md#sync-notes) |
| Spot Journal | Blank draft rejected; title, note, or photo can save; blank title uses the untitled fallback; whitespace query keeps order; case-insensitive title / note / place match; a pin needs both coordinates, including `(0, 0)` |

Android CSV still replaces commas with spaces (the exporter that shipped). iOS CSV quotes commas, quotes, and newlines. Tests follow each platform’s exporter.

On 5 Dec 2026 these five `testDebugUnitTest` tasks passed on this Linux VM: OpenJDK `17.0.21.1`, `ANDROID_HOME` with `platforms;android-34` and `build-tools;34.0.0`. Spot Journal was 4 tests, 0 failures.

## iOS

No `.xcodeproj` is committed. Generate with XcodeGen, then test or build. GitHub Actions (`.github/workflows/ios.yml`, name **iOS CI**) does this on `macos-15` for every pull request and for pushes to `main`.

The workflow:

- Selects Xcode 16.4 when `/Applications/Xcode_16.4.app` exists, otherwise the newest Xcode 16, otherwise the newest Xcode 16 or newer. `macos-latest` is macOS 26 as of July 2026, so the workflow pins `macos-15` and its Xcode 16.4 default.
- Installs XcodeGen with Homebrew (`brew install xcodegen`) and fails if `brew` is missing. The supported line is XcodeGen 2.x at 2.42 or newer (Homebrew was on 2.49.0 on 30 Nov 2026).
- Runs a matrix with `fail-fast: false`: one domain scheme and one UI scheme for each app. Screenshot capture is not part of this workflow. It is the manual `.github/workflows/ios-screenshots.yml` job (`workflow_dispatch` only).
- Picks a simulator with `.github/scripts/select-iphone-simulator.py`. That script reads `xcrun simctl list devices available -j`, keeps available iPhones, and by default chooses the newest iOS runtime, then the newest iPhone (Pro Max, then Pro, then Plus, then the plain model). It logs the name, runtime, and UDID. If no iPhone exists, the job fails with that message. Destinations are `platform=iOS Simulator,id=<UDID>`, so a missing or ambiguous `name=iPhone 16` cannot select the wrong runtime.
- For `SpotJournalUI` only, prefer the runtime matching the selected Xcode simulator SDK. On Xcode 16.4 with iOS 26.2, [keyboard entry timed out](https://github.com/wjdartmouth/mobile-dev-portfolio/actions/runs/53105583456/job/164447912721) even after a fresh launch. If there is no matching iPhone, the selector falls back to the newest available runtime. For a local run, export `PREFERRED_IOS_RUNTIME="$(xcrun --sdk iphonesimulator --show-sdk-version)"` before running the selector. Leave it unset to check the latest runtime separately.
- Passes `CODE_SIGNING_ALLOWED=NO CODE_SIGNING_REQUIRED=NO CODE_SIGN_IDENTITY=""`. No Apple Developer team, provisioning profile, certificate, or repository secret.

| App | CI command | Why |
|-----|------------|-----|
| FocusTimer | `xcodebuild test -scheme FocusTimer` | Logic tests (`FocusTimerTests`). The test action also compiles the app and widget. It does not install the widget or launch a Live Activity. |
| PulseWeather | `xcodebuild test -scheme PulseWeather` | Decoder, disk cache, denied location, retry and late responses. No host app. |
| LedgerLite | `xcodebuild test -scheme LedgerLite` | Logic tests over filter, totals, and CSV. No host app. |
| SyncNotes | `xcodebuild test -scheme SyncNotes` | Conflict ordering, retries and deletion recovery. The test action also builds the app without signing. It does not contact CloudKit. |
| SpotJournal | `xcodebuild test -scheme SpotJournal` | Logic tests (`SpotJournalTests`) for save, search, order, pins, photo scale and thumbnail decoding. No host app. |
| LedgerLite UI | `xcodebuild test -scheme LedgerLiteUI` | UI smoke test. Separate scheme so a launch failure does not fail `LedgerLiteTests`. The test forces English and expects the “Ledger Lite” navigation bar plus accessibility id `ledger-root`. |
| PulseWeather UI | `xcodebuild test -scheme PulseWeatherUI` | UI smoke test. Separate scheme so a launch failure does not fail `PulseWeatherTests`. The test forces English and expects the “Pulse Weather” navigation bar plus the “Search city” search field. |
| FocusTimer UI | `xcodebuild test -scheme FocusTimerUI` | Wait for a real countdown tick, pause, terminate, relaunch and verify the saved time. CI checks the embedded widget executable and extension point separately. |
| SyncNotes UI | `xcodebuild test -scheme SyncNotesUI` | Force local mode in Debug, save a uniquely named note and reopen it after process termination. |
| SpotJournal UI | `xcodebuild test -scheme SpotJournalUI` | Inject a PNG from the test bundle through the camera image encoder. Simulate denied location in Debug. Validate a blank title, then in a separate launch type the title, save and verify the title and photo after relaunch without the fixture. |

Result bundles go to the runner temp directory (`-resultBundlePath`). A failed job uploads that `.xcresult`.

### Run the same commands on a Mac

Xcode 16+ and Homebrew:

```bash
brew install xcodegen
cd Apps/FocusTimer && xcodegen generate   # or PulseWeather / LedgerLite / SyncNotes / SpotJournal

# Same selector CI uses. stdout is the UDID; the chosen name is on stderr.
UDID=$(xcrun simctl list devices available -j | python3 ../../.github/scripts/select-iphone-simulator.py)

xcodebuild test \
  -project FocusTimer.xcodeproj \
  -scheme FocusTimer \
  -destination "platform=iOS Simulator,id=${UDID}" \
  -parallel-testing-enabled NO \
  CODE_SIGN_ENTITLEMENTS="$PWD/../../.github/scripts/empty.entitlements" \
  CODE_SIGNING_ALLOWED=NO \
  CODE_SIGNING_REQUIRED=NO \
  CODE_SIGN_IDENTITY=""
```

Generate the project in each app directory, then substitute the project and scheme names from the table. For the UI suite append `UI` to the scheme only. Pulse Weather uses a Debug offline error at launch to avoid live location and forecasts. All five UI schemes launch unsigned simulator apps. Screenshot publication stays separate in the manual `ios-screenshots.yml` workflow.

On signed devices check CloudKit account changes and delivery, app-group sharing, notification delivery, Live Activities and widget installation. Also check real system permission dialogs, camera and library access, and location fixes. The fixture exercises image encoding and storage only.

### Android device regressions

With one fresh API 34 emulator running, run a single flow from its app directory with `./gradlew :app:connectedDebugAndroidTest`. For all five, run `bash .github/scripts/android-device.sh` from the repository root on a **disposable** emulator. This disables Wi-Fi and mobile data and Gradle removes installed test packages. The emulator job is separate from the five build jobs.

| App | Assertion |
| --- | --- |
| Focus Timer | Start, wait for the clock to change, pause and reset. |
| Ledger Lite | Enter 1.15, recreate the activity and read 115 USD cents from Room. |
| Pulse Weather | Seed Osaka, fail refresh through a fake service and verify retry replaces cached 11°C with 19°C. |
| Sync Notes | Recreate the activity, reopen a local note and check its pending Room row. |
| Spot Journal | Save and reopen an entry across activity recreation. |

Activity recreation keeps the process alive. Test process death separately. Failures retain reports, logcat and the latest sampled app screenshot for seven days. The one-second sampling interval may miss the failing frame. The separate Firebase job runs the Auth and Firestore rules checks using a demo project. No production project or credentials are needed. Confirm three consecutive clean emulator jobs before considering a required check.

Localization is not covered by the domain tests. English weather words (`Clear`, `Rain`, `Thunderstorm`, `Unknown`) stay on `weatherLabel` / `WeatherCode.description` so the existing assertions still pass. The apps read Japanese from the string catalog or `values-ja` at the UI layer. A Linux checkout cannot run `xcodebuild`; the iOS CI workflow on the pull request is the compile check for the catalogs.

## Focus Timer recovery

The Swift and Kotlin TimerSession tests feed the same simulated elapsed and wall
times to the domain code. No test sleeps. The countdown uses ContinuousClock
on iOS and elapsedRealtime on Android, both of which include device sleep.
Callbacks redraw the countdown. A pause freezes milliseconds, while the
display rounds up to whole seconds. A reset creates a new session ID.

The app saves phase, ID, planned duration, focus cycle count, remaining
milliseconds and a wall deadline (running only) on state changes and when
leaving the foreground. The focus cycle carries across sessions independently
of today's history count. On relaunch, including after a reboot, time left is
clamped between zero and the last saved remainder. A wall-clock change within
the same process cannot alter the countdown. A forward change while the app
is terminated can expire it early. A backward change can delay completion.

### Manual checks on both platforms

1. Start a 25-minute focus. Background the app for ten minutes, then check
   that it shows about 15 minutes, allowing for the time spent switching apps.
2. Pause, terminate the process and reopen. Check the same remainder, change
   an unrelated setting, then resume. Confirm it continues from that remainder.
3. Start a one-minute focus with auto-start enabled. Relaunch once before
   the deadline and again after expiry. Check that history records the original
   end time and the next phase waits for a tap. Reopen again and verify no
   additional phase was credited. In a separate foreground run check that
   normal auto-start still works.
4. Reset a running session and rapidly toggle pause and resume. Check that
   only one countdown remains. Skip partway and verify the recorded duration.

These checks require running the apps. The domain tests do not exercise OS
storage, history writes or notification delivery.

### Crash recovery and external displays

SwiftData commits the active timer and its unique history row in one save.
Android checkpoints the next state and a pending history record in one
preferences edit, then inserts into Room with a unique session ID. Replay
after insertion is safe. Upgrade from the previous history schema keeps
existing rows. Test by killing between checkpoint, insert and acknowledgement,
then reopening twice. Verify one completed row and one alert at most.

WidgetKit uses a bounded system countdown. Glance reads the persisted
snapshot on refresh. Both OSes may defer refresh. Android uses an inexact
idle-eligible alarm, subject to permissions, Doze, reboot and force-stop.
Relaunch reconciles the active alarm. Pause, reset and skip cancel the old
request. Live Activities require a supported signed device. Alarm delivery and widget installation still require manual checks. The
[Android recording](demos/README.md#focus-timer) verifies process recovery.

### Ledger precision and upgrades

USD input takes up to two decimals and JPY takes whole yen. Both use ASCII
digits, an optional comma every three digits and a period for decimals.
The upper bound is 999,999,999.99 USD or 999,999,999 JPY. Zero, negative,
exponent and malformed values are rejected. Every summary is scoped to one
currency. CSV carries the ISO code. There is no exchange rate conversion.

Android v1 explicitly displayed USD cents. Its migration keeps those integers
and adds USD. iOS v1 formatted the same major-unit Double with whichever
currency was current on the device. That is insufficient to identify the
original currency. Existing rows remain unassigned with the legacy amount
intact and a blank CSV currency until the owner chooses an ISO code in Edit.
New amounts use integer minor units and Decimal arithmetic.

Run `python3 scripts/check-room-upgrades.py` for the SQLite fixture rollback
and upgrade checks. This tests the SQL directly. Room schema validation on
device and a SwiftData upgrade from an installed v1 app remain manual checks.
