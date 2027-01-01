# Focus Timer (Android)

Pomodoro timer with session history charts, notifications, DataStore settings, Room persistence, and a Glance home-screen widget.

## Features
- Focus / short break / long break phases with configurable durations
- [Elapsed-time countdown and session recovery](../../docs/testing.md#focus-timer-recovery) across pauses, backgrounding and relaunch
- Room-backed session history + simple daily bar chart
- Notification + haptic when a session ends
- Glance app widget showing phase and remaining time
- Material 3, dark-theme friendly, contentDescriptions on key controls

## Open
Android Studio → **Open** → `Android/FocusTimer`

```bash
cd Android/FocusTimer
./gradlew :app:assembleDebug :app:testDebugUnitTest
```

JVM tests cover `TimerSession` recovery plus `FocusCyclePolicy` and `TimerMath` (cadence, zero minutes, `65` → `1:05`, `3660` → `1h 01m`). The unused WorkManager dependency is unchanged.

Use JDK 17, Android SDK platform 36 and Build Tools 35.0.0. The wrapper uses Gradle 8.11.1 with Android Gradle Plugin 8.10.1. The minimum device API is 26.

## Google Play internal testing

Use the [release workflow](../../.github/workflows/focus-timer.yml) for the unsigned AAB, manifest, checksums and bilingual [listing drafts](play/). The workflow installs a non-debug APK built from the AAB on a disposable Android 16 emulator. Follow the [owner signing steps](../../docs/distribution.md#sign-locally-with-the-upload-key) before internal distribution.

[Android support and privacy](../../docs/focus-timer-support.md) · [Google Play preparation](../../docs/distribution.md)
