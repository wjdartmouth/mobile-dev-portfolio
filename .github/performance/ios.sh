#!/usr/bin/env bash
set -euo pipefail
udid=$(xcrun simctl list devices available -j | python3 .github/scripts/select-iphone-simulator.py)
xcrun simctl boot "$udid" || true
xcrun simctl bootstatus "$udid" -b
xcodebuild -version
sysctl -n machdep.cpu.brand_string
for version in baseline candidate; do
    root=.
    if [[ "$version" == baseline ]]; then root="$RUNNER_TEMP/base"; fi
    project="$root/Apps/FocusTimer"
    # Generate an identical test target and bundle resources for both trees.
    mkdir -p "$project/UITests"
    sed '/path: ..\/UITestSupport/d' Apps/FocusTimer/project.yml > "$project/sample.yml"
    cp .github/performance/TimerSample.swift "$project/UITests/"
    sed -i '' 's/path: UITests$/path: UITests\/TimerSample.swift/' "$project/sample.yml"
    (cd "$project" && xcodegen generate --spec sample.yml)
    settings=(-project "$project/FocusTimer.xcodeproj" -scheme FocusTimerUI
        -destination "platform=iOS Simulator,id=$udid" -parallel-testing-enabled NO
        -derivedDataPath "$RUNNER_TEMP/$version" -only-testing:FocusTimerUITests/TimerSample
        CODE_SIGNING_ALLOWED=NO CODE_SIGNING_REQUIRED=NO CODE_SIGN_IDENTITY=""
        CODE_SIGN_ENTITLEMENTS="$PWD/.github/scripts/empty.entitlements")
    xcodebuild test "${settings[@]}" -resultBundlePath "$RUNNER_TEMP/$version.xcresult" | tee "$version.log"
    python3 .github/performance/summarize.py "$version.log"
    # Run a second time under Instruments on the same simulator.
    xcrun xctrace record --template 'Time Profiler' --device "$udid" --all-processes \
        --time-limit 45s --output "$PWD/$version.trace" > "$version-profiler.log" 2>&1 &
    profiler=$!
    sleep 6
    xcodebuild test-without-building "${settings[@]}" > "$version-replay.log"
    if wait "$profiler"; then
        xcrun xctrace export --input "$version.trace" --toc > "$version-toc.xml"
        grep -iE 'FocusTimer|time-profile' "$version-toc.xml" | head -c 1200 || true
    else
        echo "::warning::Instruments was unavailable for $version"
        cat "$version-profiler.log"
    fi
    xcrun simctl uninstall "$udid" com.jianwang.portfolio.focustimer
done
