# Android Portfolio Apps

Five standalone **Kotlin + Jetpack Compose** apps mirroring the iOS set in [wjdartmouth/mobile-dev-portfolio](https://github.com/wjdartmouth/mobile-dev-portfolio). Each folder is an independent Android Studio / Gradle project (own wrapper).

Part of a mid-level Japan hiring portfolio — readiness target **March 2027**. See the root [README.md](../README.md) and [ROADMAP.md](../ROADMAP.md).

| App | Package | Highlights | Open |
|-----|---------|------------|------|
| **Focus Timer** | `com.jianwang.portfolio.focustimer` | Pomodoro, Room history, notifications, **Glance** widget | [`FocusTimer/`](FocusTimer/) |
| **Spot Journal** | `com.jianwang.portfolio.spotjournal` | Camera/picker, location, Room, **OSM/Leaflet** map (no Maps API key) | [`SpotJournal/`](SpotJournal/) |
| **Pulse Weather** | `com.jianwang.portfolio.pulseweather` | Open-Meteo, offline cache, °C/°F, hourly chart | [`PulseWeather/`](PulseWeather/) |
| **Ledger Lite** | `com.jianwang.portfolio.ledgerlite` | Room expenses, filters, donut chart, CSV share | [`LedgerLite/`](LedgerLite/) |
| **Sync Notes** | `com.jianwang.portfolio.syncnotes` | Room always; **optional Firestore** sync (off by default) | [`SyncNotes/`](SyncNotes/) |

## Tech matrix (Android)

| Capability | Focus Timer | Spot Journal | Pulse Weather | Ledger Lite | Sync Notes |
|------------|:-----------:|:------------:|:-------------:|:-----------:|:----------:|
| Jetpack Compose + Material 3 | ✅ | ✅ | ✅ | ✅ | ✅ |
| MVVM (`ViewModel`) | ✅ | ✅ | ✅ | ✅ | ✅ |
| Room | ✅ | ✅ | | ✅ | ✅ |
| DataStore / settings | ✅ | | | | |
| Networking (Open-Meteo) | | | ✅ | | |
| Offline cache | | | ✅ | | |
| Location + map | | ✅ | | | |
| Camera / photo picker | | ✅ | | | |
| Glance widget | ✅ | | | | |
| Notifications | ✅ | | | | |
| Charts | ✅ | | ✅ | ✅ | |
| CSV share | | | | ✅ | |
| Optional Firestore | | | | | ✅ |

CI: GitHub Actions [`.github/workflows/android.yml`](../.github/workflows/android.yml) runs `assembleDebug` and `testDebugUnitTest` for every app. Domain unit tests cover all five apps, including Spot Journal. Commands: [docs/testing.md](../docs/testing.md).

English strings are `res/values/strings.xml`. Japanese is `res/values-ja/strings.xml`. Each app limits packaged locales to `en` and `ja` and lists them in `xml/locales_config.xml`. Icons are adaptive mipmaps (background, foreground, monochrome) plus legacy launcher PNGs. Pulse Weather schedules a WorkManager refresh with retry. A separate emulator CI job runs Compose UI tests for all five apps. Sync Notes uses explicit and lifecycle sync triggers. Accessibility notes: [docs/accessibility.md](../docs/accessibility.md).

## Requirements

- JDK **17**
- Focus Timer uses SDK **36** and Build Tools 35.0.0. The other apps use SDK **34** and Build Tools 34.0.0.
- Use an Android Studio version supporting Android Gradle Plugin 8.10.1 for Focus Timer and 8.5.2 for the other apps.
- minSdk **26** (Android 8.0)

## Build one app

```bash
cd Android/FocusTimer   # or SpotJournal / PulseWeather / LedgerLite / SyncNotes
./gradlew :app:assembleDebug :app:testDebugUnitTest
```

APK output: `app/build/outputs/apk/debug/app-debug.apk`

Or: Android Studio → **File → Open** → select the app directory → Run.

### Sync Notes + Firebase (optional)

See the [opt-in emulator and private project guide](../docs/sync-notes-sync.md).
The default build needs no Firebase configuration.

## Hygiene

Do **not** commit:

- `local.properties`
- `google-services.json`
- Built APKs / `.cxx` / IDE user files

## iOS counterparts

SwiftUI twins live under [`../Apps/`](../Apps/). Same product intent, platform-idiomatic stacks.
