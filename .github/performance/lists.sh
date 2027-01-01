#!/usr/bin/env bash
# Build release APKs with the same disposable key as the fixture installer.
set -euo pipefail
baseline=e419a3de491ee441cf4a75b2cd3360d95dc0a2d1
mkdir -p captures
for version in baseline candidate; do
    revision=HEAD
    if [[ $version == baseline ]]; then revision=$baseline; fi
    root="$RUNNER_TEMP/scroll-$version"
    mkdir "$root"
    echo "$version $(git rev-parse "$revision")" | tee -a captures/revisions.txt
    git archive "$revision" Android/LedgerLite Android/SpotJournal | tar -x -C "$root"
    for app in LedgerLite SpotJournal; do
        project="$root/Android/$app"
        cat >> "$project/app/build.gradle.kts" <<'GRADLE'

android {
    buildTypes.getByName("release") {
        signingConfig = signingConfigs.getByName("debug")
    }
}
GRADLE
        (cd "$project" && ./gradlew :app:assembleRelease)
    done
done

# Seed once per app, then replace only the APK for each measured pass.
cp scripts/demos/LedgerSeed.kt Android/LedgerLite/app/src/androidTest/java/
cp scripts/demos/JournalSeed.kt Android/SpotJournal/app/src/androidTest/java/
for app in LedgerLite SpotJournal; do
    (cd "Android/$app" && ./gradlew :app:assembleDebug :app:assembleDebugAndroidTest)
done
