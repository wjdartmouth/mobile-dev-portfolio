#!/usr/bin/env bash
# A disposable emulator only. Gradle removes both packages after each test.
set -euo pipefail
if [[ "$(adb shell getprop ro.kernel.qemu)" != 1 ]]; then
    echo "Use a disposable Android emulator for this script." >&2
    exit 1
fi
adb shell svc wifi disable
adb shell svc data disable
mkdir -p device-failures

# Keep the latest frame while the synthetic app is running. Taking the only
# screenshot after Gradle returns would usually capture the launcher.
watch_app() {
    local package="com.jianwang.portfolio.$(echo "$1" | tr A-Z a-z)"
    while [[ -e "$2/active" ]]; do
        if adb shell pidof "$package" >/dev/null && adb exec-out screencap -p > "$2/frame.png"; then
            mv "$2/frame.png" "$2/last.png"
        fi
        sleep 1
    done
}

failed=0
for app in FocusTimer LedgerLite PulseWeather SyncNotes SpotJournal; do
    echo "::group::$app"
    adb logcat -c
    frames=$(mktemp -d)
    touch "$frames/active"
    watch_app "$app" "$frames" &
    watcher=$!
    if ! (cd "Android/$app" && ./gradlew :app:connectedDebugAndroidTest --stacktrace); then
        failed=1
        adb logcat -d > "device-failures/$app.log" || true
        cp "$frames/last.png" "device-failures/$app.png" || adb exec-out screencap -p > "device-failures/$app.png" || true
        find "Android/$app/app/build/outputs/androidTest-results" -name '*.xml' -exec head -c 2400 {} \; || true
    fi
    unlink "$frames/active"
    wait "$watcher"
    echo "::endgroup::"
done
if ((failed)); then exit 1; fi
python3 .github/scripts/android-accessibility.py
