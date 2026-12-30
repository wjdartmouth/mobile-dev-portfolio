# Running tests

Domain policies are pure (no SwiftData, Room, or UI). View models and repositories call them. Coverage is all five apps. Spot Journal’s iOS and Android save rules differ, and the tests lock that difference instead of inventing one shared rule.

## Android (required CI path)

From the app directory, JDK 17:

```bash
cd Android/FocusTimer && ./gradlew :app:assembleDebug :app:testDebugUnitTest
cd Android/PulseWeather && ./gradlew :app:assembleDebug :app:testDebugUnitTest
cd Android/LedgerLite && ./gradlew :app:assembleDebug :app:testDebugUnitTest
cd Android/SyncNotes && ./gradlew :app:assembleDebug :app:testDebugUnitTest
cd Android/SpotJournal && ./gradlew :app:assembleDebug :app:testDebugUnitTest
```

Reports land in `app/build/reports/tests/testDebugUnitTest/`. GitHub Actions (`.github/workflows/android.yml`) runs the same two tasks for every app on Ubuntu with Temurin 17. SDK setup uses `android-actions/setup-android@v4` and installs `platform-tools`, `platforms;android-34`, and `build-tools;34.0.0`. It does not request the removed `tools` package.

What the tests lock in:

| App | Cases |
|-----|--------|
| Focus Timer | Elapsed-time recovery (see below), long-break cadence, zero completed count, break → focus, `0` / `65` / `3660` duration formatting, minute → seconds |
| Pulse Weather | Open-Meteo forecast + geocoding fixtures, missing `results` / `precipitation_probability` / current weather, codes 0 Clear, 61 Rain, 95 Thunderstorm, unknown → Unknown |
| Ledger Lite | Blank search, category + case-insensitive search, totals, category buckets sorted by total, CSV comma handling |
| Sync Notes | Higher revision wins, equal revision uses `updatedAt`, equal timestamp keeps local, missing local loses, deleted remote wins only when revision or time wins |
| Spot Journal | Blank draft rejected; title, note, or photo can save; blank title uses the untitled fallback; whitespace query keeps order; case-insensitive title / note / place match; a pin needs both coordinates, including `(0, 0)` |

Android CSV still replaces commas with spaces (the exporter that shipped). iOS CSV quotes commas, quotes, and newlines. Tests follow each platform’s exporter.

On 5 Dec 2026 these five `testDebugUnitTest` tasks passed on this Linux VM: OpenJDK `17.0.21.1`, `ANDROID_HOME` with `platforms;android-34` and `build-tools;34.0.0`. Spot Journal was 4 tests, 0 failures.

## iOS

No `.xcodeproj` is committed. Generate with XcodeGen, then test or build. GitHub Actions (`.github/workflows/ios.yml`, name **iOS CI**) does this on `macos-15` for every pull request and for pushes to `main`.

The workflow:

- Selects Xcode 16.4 when `/Applications/Xcode_16.4.app` exists, otherwise the newest Xcode 16, otherwise the newest Xcode 16 or newer. `macos-latest` is macOS 26 as of July 2026, so the workflow pins `macos-15` and its Xcode 16.4 default.
- Installs XcodeGen with Homebrew (`brew install xcodegen`) and fails if `brew` is missing. The supported line is XcodeGen 2.x at 2.42 or newer (Homebrew was on 2.49.0 on 30 Nov 2026).
- Runs a matrix with `fail-fast: false`: domain tests for all five apps, plus schemes `LedgerLiteUI` and `PulseWeatherUI`. Screenshot capture is not part of this workflow. It is the manual `.github/workflows/ios-screenshots.yml` job (`workflow_dispatch` only).
- Picks a simulator with `.github/scripts/select-iphone-simulator.py`. That script reads `xcrun simctl list devices available -j`, keeps available iPhones, and chooses the newest iOS runtime, then the newest iPhone (Pro Max, then Pro, then Plus, then the plain model). It logs the name, runtime, and UDID. If no iPhone exists, the job fails with that message. Destinations are `platform=iOS Simulator,id=<UDID>`, so a missing or ambiguous `name=iPhone 16` cannot select the wrong runtime.
- Passes `CODE_SIGNING_ALLOWED=NO CODE_SIGNING_REQUIRED=NO CODE_SIGN_IDENTITY=""`. No Apple Developer team, provisioning profile, certificate, or repository secret.

| App | CI command | Why |
|-----|------------|-----|
| FocusTimer | `xcodebuild test -scheme FocusTimer` | Logic tests (`FocusTimerTests`). The scheme builds that bundle for the test action. The app and widget extension are on run / profile / analyze / archive, so CI does not sign or install the widget or Live Activity. |
| PulseWeather | `xcodebuild test -scheme PulseWeather` | Logic tests over the Open-Meteo decoder. No host app. |
| LedgerLite | `xcodebuild test -scheme LedgerLite` | Logic tests over filter, totals, and CSV. No host app. |
| SyncNotes | `xcodebuild test -scheme SyncNotes` | Logic tests over last-write-wins. The CloudKit entitlements stay on the app target, which this test action does not build. |
| SpotJournal | `xcodebuild test -scheme SpotJournal` | Logic tests (`SpotJournalTests`) for save, search, order, pins, and photo scale. No host app. |
| LedgerLite UI | `xcodebuild test -scheme LedgerLiteUI` | UI smoke test. Separate scheme so a launch failure does not fail `LedgerLiteTests`. The test forces English and expects the “Ledger Lite” navigation bar plus accessibility id `ledger-root`. |
| PulseWeather UI | `xcodebuild test -scheme PulseWeatherUI` | UI smoke test. Separate scheme so a launch failure does not fail `PulseWeatherTests`. The test forces English and expects the “Pulse Weather” navigation bar plus the “Search city” search field. |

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
  CODE_SIGNING_ALLOWED=NO \
  CODE_SIGNING_REQUIRED=NO \
  CODE_SIGN_IDENTITY=""
```

Repeat `xcodebuild test` for `PulseWeather`, `LedgerLite`, `SyncNotes`, and `SpotJournal`. For the Ledger Lite UI smoke test, use `-scheme LedgerLiteUI` in `Apps/LedgerLite`. For the Pulse Weather UI smoke test, use `-scheme PulseWeatherUI` in `Apps/PulseWeather`. A name such as `iPhone 16` is often missing, or it matches several runtimes at once. Use the UDID.

On 5 Dec 2026, `macos-15` with Xcode 16.4 (16F6) selected **iPhone 17 Pro Max**, **iOS 26.2**, UDID `3E44926A-DE61-4F89-B5C6-C88573CF235E`. Runs [47466094132](https://github.com/wjdartmouth/mobile-dev-portfolio/actions/runs/47466094132) and [47467467552](https://github.com/wjdartmouth/mobile-dev-portfolio/actions/runs/47467467552) completed the five domain-test jobs and the Ledger Lite UI smoke test. The first of those runs also saved Focus Timer, Spot Journal, and Ledger Lite screenshots. Pulse Weather and Sync Notes failed to compile as app targets in that screenshot job. `main` later fixed those two builds, added `PulseWeatherUI` to iOS CI, and moved capture to `.github/workflows/ios-screenshots.yml`, which is `workflow_dispatch` only and has not been run. Pulse Weather and Sync Notes iOS frames were later committed from a macOS simulator capture on 29 Dec 2026: iPhone 27.2, iOS 27.2, Xcode 27.2, macOS 26.6.2. The later green `main` run [52317870348](https://github.com/wjdartmouth/mobile-dev-portfolio/actions/runs/52317870348) completed the five domain-test jobs plus `LedgerLiteUI` and `PulseWeatherUI`. A Linux checkout cannot run `xcodebuild`.

### Android UI smoke test (not in CI)

Focus Timer has one instrumentation test that launches `MainActivity` and asserts the focus-phase string from resources:

```bash
cd Android/FocusTimer && ./gradlew :app:connectedDebugAndroidTest
```

That needs a running emulator or device. On 5 Dec 2026 it passed: `1 tests` on AVD `portfolio_api34` (Android 14). GitHub Actions does not start an emulator for it. The unit-test job stays `testDebugUnitTest` only.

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
request. Live Activities require a supported signed device. These are manual
checks pending signed and emulator runs.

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
