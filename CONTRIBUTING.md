# How I work in this repo

This is a monorepo of five product ideas, each built twice: SwiftUI under `Apps/` and Jetpack Compose under `Android/`. Weekly sprints prefer depth — tests, CI, accessibility, offline behavior — over a new demo app.

## Layout

| Path | What it is |
|------|------------|
| `Apps/<App>/` | iOS sources plus an XcodeGen `project.yml`. No `.xcodeproj` is checked in. |
| `Android/<App>/` | Standalone Gradle project (`./gradlew` lives in that folder). |
| `docs/` | Architecture, testing commands, the accessibility checklist, screenshot folders, Sync Notes sync guide, iOS screenshot evidence, interview Q&A, performance protocol, and readiness index. |
| `.github/workflows/release-checks.yml` | Run `bash scripts/check-release.sh` before review. [Offline checks and media updates](docs/testing.md#release-checks) |
| `.github/workflows/android.yml` | Five Android builds and unit suites, connected tests and isolated Firebase rules. |
| `.github/workflows/ios.yml` | iOS CI on `macos-15`: XCTest for all five apps, plus one UI scheme per app. |
| `.github/workflows/focus-timer.yml` | [Focus Timer release checks and local signing](docs/distribution.md). CI uses no Play credentials. |
| `.github/workflows/demos.yml` | [Japanese demo recording and gallery](docs/demos/README.md) on manual dispatch or PR changes to `scripts/demos/`. Requires a disposable emulator. |
| `.github/workflows/ios-screenshots.yml` | Manual iOS screenshot capture (`workflow_dispatch` only). |

Package names stay `com.jianwang.portfolio.*`.

## iOS

Generate a project, then open it in Xcode 16+ and configure signing for physical devices.

```bash
brew install xcodegen
cd Apps/FocusTimer   # or SpotJournal / PulseWeather / LedgerLite / SyncNotes
xcodegen generate
open *.xcodeproj
```

Domain tests for all five apps are logic-test bundles. They do not host the app, and Focus Timer’s widget extension does not need to run. String catalogs are not copied into those test bundles, so `String(localized:)` falls back to the English key under test. From the generated project, pick an available iPhone the way CI does and pass its UDID:

```bash
# cwd is Apps/<App> after the generate step above
UDID=$(xcrun simctl list devices available -j | python3 ../../.github/scripts/select-iphone-simulator.py)
xcodebuild test \
  -scheme FocusTimer \
  -destination "platform=iOS Simulator,id=${UDID}" \
  CODE_SIGNING_ALLOWED=NO \
  CODE_SIGNING_REQUIRED=NO \
  CODE_SIGN_IDENTITY=""
```

GitHub Actions runs that matrix in [`.github/workflows/ios.yml`](.github/workflows/ios.yml). Spot Journal is `xcodebuild test` (`SpotJournalTests`). Each app has a separate UI scheme named after the app with a `UI` suffix. Screenshot capture is the manual workflow [`.github/workflows/ios-screenshots.yml`](.github/workflows/ios-screenshots.yml). See [docs/testing.md](docs/testing.md).

## Android

Use JDK 17 with [the SDK versions for each app](docs/run.md#android).

```bash
cd Android/FocusTimer   # or SpotJournal / PulseWeather / LedgerLite / SyncNotes
./gradlew :app:assembleDebug :app:testDebugUnitTest
```

Spot Journal’s domain tests run in the same `testDebugUnitTest` task as the other apps. A separate API 34 job runs `connectedDebugAndroidTest` in all five apps.

## Do not commit

- `local.properties`
- `google-services.json` or any other API keys
- keystores (`.jks`, `.keystore`)
- APKs, AABs, and `build/` outputs
- `.idea/` and generated `.xcodeproj` bundles

Firebase for Sync Notes stays off unless you are enabling it locally with your own project.

## Weekly cadence

One meaningful change per week through March 2027. The rotation is in [ROADMAP.md](ROADMAP.md): quality, product polish, sophistication, then the narrative that matches what actually shipped. Do not add a sixth app just to have a commit.
