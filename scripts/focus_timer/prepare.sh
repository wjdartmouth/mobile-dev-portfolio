#!/usr/bin/env bash
# Linux, JDK 17 and Android SDK 36. No upload credentials are used here.
set -euo pipefail
cd "$(dirname "$0")/../.."
project=Android/FocusTimer
work="$project/app/build/bundle-verification"
review="$project/app/build/play-review"
tools="${ANDROID_HOME:?Set ANDROID_HOME}/build-tools/35.0.0"
(cd "$project" && ./gradlew :app:testReleaseUnitTest :app:lintRelease :app:bundleRelease)
mkdir -p "$work"
jar="$work/bundletool-all-1.18.3.jar"
if [[ ! -f "$jar" ]]; then
    curl --fail --location --retry 3 -o "$jar" https://github.com/google/bundletool/releases/download/1.18.3/bundletool-all-1.18.3.jar
fi
echo "a099cfa1543f55593bc2ed16a70a7c67fe54b1747bb7301f37fdfd6d91028e29  $jar" | sha256sum -c -
bundle="$project/app/build/outputs/bundle/release/app-release.aab"
java -jar "$jar" validate --bundle="$bundle"
java -jar "$jar" dump manifest --bundle="$bundle" --module=base > "$work/manifest.xml"
python3 scripts/focus_timer/verify.py "$work/manifest.xml" "$bundle"

# bundletool uses the same standard debug keystore as the previous test APK.
java -jar "$jar" build-apks --bundle="$bundle" --mode=universal --overwrite --output="$work/test.apks"
unzip -p "$work/test.apks" universal.apk > "$work/universal.apk"
"$tools/apksigner" verify --print-certs "$work/universal.apk"
"$tools/zipalign" -c -P 16 4 "$work/universal.apk"

mkdir -p "$review"
cp "$bundle" "$review/focus-timer-unsigned.aab"
cp "$work/manifest.xml" docs/focus-timer-support.md "$review/"
cp -R "$project/play" "$review/"
