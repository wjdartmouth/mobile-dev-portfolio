# Running tests

Domain policies are pure (no SwiftData, Room, or UI). View models and repositories call them. Coverage today is Focus Timer, Pulse Weather, Ledger Lite, and Sync Notes. Spot Journal has no unit-test sources. Gradle marks its test task `NO-SOURCE`, and the build still succeeds, so CI can assemble that app too.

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
| Focus Timer | Long-break cadence, zero completed count, break → focus, `0` / `65` / `3660` duration formatting, minute → seconds |
| Pulse Weather | Open-Meteo forecast + geocoding fixtures, missing `results` / `precipitation_probability` / current weather, codes 0 Clear, 61 Rain, 95 Thunderstorm, unknown → Unknown |
| Ledger Lite | Blank search, category + case-insensitive search, totals, category buckets sorted by total, CSV comma handling |
| Sync Notes | Higher revision wins, equal revision uses `updatedAt`, equal timestamp keeps local, missing local loses, deleted remote wins only when revision or time wins |

Android CSV still replaces commas with spaces (the exporter that shipped). iOS CSV quotes commas, quotes, and newlines. Tests follow each platform’s exporter.

## iOS

No `.xcodeproj` is committed. Generate with XcodeGen, then test or build. GitHub Actions (`.github/workflows/ios.yml`, name **iOS CI**) does this on `macos-15` for every pull request and for pushes to `main`.

The workflow:

- Selects Xcode 16.4 when `/Applications/Xcode_16.4.app` exists, otherwise the newest Xcode 16, otherwise the newest Xcode 16 or newer. `macos-latest` is macOS 26 as of July 2026, so the workflow pins `macos-15` and its Xcode 16.4 default.
- Installs XcodeGen with Homebrew (`brew install xcodegen`) and fails if `brew` is missing. The supported line is XcodeGen 2.x at 2.42 or newer (Homebrew was on 2.49.0 on 30 Nov 2026).
- Runs a matrix of the five apps with `fail-fast: false`.
- Picks a simulator with `.github/scripts/select-iphone-simulator.py`. That script reads `xcrun simctl list devices available -j`, keeps available iPhones, and chooses the newest iOS runtime, then the newest iPhone (Pro Max, then Pro, then Plus, then the plain model). It logs the name, runtime, and UDID. If no iPhone exists, the job fails with that message. Destinations are `platform=iOS Simulator,id=<UDID>`, so a missing or ambiguous `name=iPhone 16` cannot select the wrong runtime.
- Passes `CODE_SIGNING_ALLOWED=NO CODE_SIGNING_REQUIRED=NO CODE_SIGN_IDENTITY=""`. No Apple Developer team, provisioning profile, certificate, or repository secret.

| App | CI command | Why |
|-----|------------|-----|
| FocusTimer | `xcodebuild test -scheme FocusTimer` | Logic tests (`FocusTimerTests`). The scheme builds that bundle for the test action. The app and widget extension are on run / profile / analyze / archive, so CI does not sign or install the widget or Live Activity. |
| PulseWeather | `xcodebuild test -scheme PulseWeather` | Logic tests over the Open-Meteo decoder. No host app. |
| LedgerLite | `xcodebuild test -scheme LedgerLite` | Logic tests over filter, totals, and CSV. No host app. |
| SyncNotes | `xcodebuild test -scheme SyncNotes` | Logic tests over last-write-wins. The CloudKit entitlements stay on the app target, which this test action does not build. |
| SpotJournal | `xcodebuild build -scheme SpotJournal` | There is no XCTest target. CI compiles the app for the simulator. |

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

Repeat `xcodebuild test` for `PulseWeather`, `LedgerLite`, and `SyncNotes`. For Spot Journal, `xcodegen generate` then `xcodebuild build` with the same destination and signing flags. A name such as `iPhone 16` is often missing, or it matches several runtimes at once. Use the UDID.

Spot Journal has no XCTest target on iOS. On Android, Gradle reports `:app:testDebugUnitTest` as `NO-SOURCE` there; `assembleDebug` still runs and the build succeeds.

Localization is not covered by these tests. English weather words (`Clear`, `Rain`, `Thunderstorm`, `Unknown`) stay on `weatherLabel` / `WeatherCode.description` so the existing assertions still pass. The apps read Japanese from the string catalog or `values-ja` at the UI layer. A Linux checkout cannot run `xcodebuild`; the iOS CI workflow on the pull request is the compile check for the catalogs.
