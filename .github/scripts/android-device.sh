#!/usr/bin/env bash
# A disposable emulator only. The tests insert synthetic data, and Gradle
# uninstalls the target and test packages after each connected run.
set -euo pipefail
adb shell svc wifi disable
adb shell svc data disable
mkdir -p device-failures
failed=0
for app in FocusTimer LedgerLite PulseWeather SyncNotes SpotJournal; do
    echo "::group::$app"
    adb logcat -c
    if ! (cd "Android/$app" && ./gradlew :app:connectedDebugAndroidTest --stacktrace); then
        failed=1
        adb logcat -d > "device-failures/$app.log" || true
        adb exec-out screencap -p > "device-failures/$app.png" || true
        find "Android/$app/app/build/outputs/androidTest-results" -name '*.xml' -exec head -c 2400 {} \; || true
    fi
    echo "::endgroup::"
done
if ((failed)); then exit 1; fi
python3 .github/scripts/android-accessibility.py
