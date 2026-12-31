#!/usr/bin/env bash
set -euo pipefail
package=com.jianwang.portfolio.focustimer
adb shell getprop ro.build.fingerprint
adb shell getprop persist.sys.locale
adb shell svc wifi disable
adb shell svc data disable
instrument() {
    adb shell am instrument -w -e class "$package.TimerSample" "$package.test/androidx.test.runner.AndroidJUnitRunner" | tee "$1"
    grep -Fq 'OK (1 test)' "$1"
}
for version in baseline candidate; do
    root=.
    if [[ "$version" == baseline ]]; then root="$RUNNER_TEMP/base"; fi
    project="$root/Android/FocusTimer"
    cp .github/performance/TimerSample.kt "$project/app/src/androidTest/java/"
    (cd "$project" && ./gradlew :app:assembleDebug :app:assembleDebugAndroidTest)
    adb install -r -g "$project/app/build/outputs/apk/debug/app-debug.apk"
    adb install -r "$project/app/build/outputs/apk/androidTest/debug/app-debug-androidTest.apk"
    adb logcat -c
    instrument "$RUNNER_TEMP/test.log"
    adb logcat -d -s TimerSample:I > "$version.log"
    python3 .github/performance/summarize.py "$version.log"
    # Trace a separate replay so profiling overhead stays outside the samples.
    remote="/data/misc/perfetto-traces/$version.perfetto-trace"
    adb shell perfetto -o "$remote" -t 18s sched freq am wm gfx view > "$version-trace.log" 2>&1 &
    trace=$!
    sleep 2
    instrument "$RUNNER_TEMP/replay.log"
    wait "$trace"
    adb pull "$remote" "$version.perfetto-trace"
    test -s "$version.perfetto-trace"
    wc -c "$version.perfetto-trace"
    adb uninstall "$package.test"
    adb uninstall "$package"
done
