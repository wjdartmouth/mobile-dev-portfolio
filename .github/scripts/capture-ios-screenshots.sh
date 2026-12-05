#!/usr/bin/env bash
# Build each iOS app for the simulator, install it, and save one PNG.
# Entitlements are replaced with an empty file for this build only so an
# unsigned simulator can install Focus Timer (App Group) and Sync Notes (CloudKit).
# The checked-in projects are not modified.
set -u

ROOT="${GITHUB_WORKSPACE:-$(cd "$(dirname "$0")/../.." && pwd)}"
UDID="${SIM_UDID:-}"
NAME="${SIM_NAME:-}"
RUNTIME="${SIM_RUNTIME:-}"
OUT="${ROOT}/ios-screenshot-out"
ENTITLEMENTS="${ROOT}/.github/scripts/empty.entitlements"
LOG="${OUT}/capture.txt"

if [ -z "${UDID}" ]; then
  echo "SIM_UDID is empty. Select a simulator before running this script." >&2
  exit 1
fi

mkdir -p "${OUT}"
{
  echo "simulator_name=${NAME}"
  echo "simulator_runtime=${RUNTIME}"
  echo "simulator_udid=${UDID}"
  echo "host=github-actions-macos-15"
  xcodebuild -version
  echo "entitlements_override=${ENTITLEMENTS}"
  echo "note=Screenshot builds pass CODE_SIGN_ENTITLEMENTS to that empty file. Signed product projects are unchanged."
  echo "location=35.681236,139.767125"
} > "${LOG}"

xcrun simctl boot "${UDID}" || true
xcrun simctl bootstatus "${UDID}" -b
xcrun simctl location "${UDID}" set 35.681236,139.767125 || true

failures=0

capture_one() {
  local app="$1"
  local bundle="$2"
  local folder="$3"
  local extra_args="${4:-}"
  local derived="${RUNNER_TEMP:-/tmp}/ScreenshotsDerived/${app}"
  local status="failed"
  echo "---- ${app} ----"

  if ! (cd "${ROOT}/Apps/${app}" && xcodegen generate); then
    echo "${app}=xcodegen-failed" >> "${LOG}"
    failures=$((failures + 1))
    return
  fi

  if ! xcodebuild build \
      -project "${ROOT}/Apps/${app}/${app}.xcodeproj" \
      -scheme "${app}" \
      -destination "platform=iOS Simulator,id=${UDID}" \
      -destination-timeout 180 \
      -derivedDataPath "${derived}" \
      CODE_SIGNING_ALLOWED=NO \
      CODE_SIGNING_REQUIRED=NO \
      CODE_SIGN_IDENTITY="" \
      CODE_SIGN_ENTITLEMENTS="${ENTITLEMENTS}" \
      COMPILER_INDEX_STORE_ENABLE=NO; then
    echo "${app}=build-failed" >> "${LOG}"
    failures=$((failures + 1))
    return
  fi

  local app_path
  app_path="$(find "${derived}/Build/Products" -type d -name "${app}.app" -path '*iphonesimulator*' | head -n 1)"
  if [ -z "${app_path}" ]; then
    echo "${app}=app-bundle-missing" >> "${LOG}"
    failures=$((failures + 1))
    return
  fi

  if ! xcrun simctl install "${UDID}" "${app_path}"; then
    echo "${app}=install-failed" >> "${LOG}"
    failures=$((failures + 1))
    return
  fi

  xcrun simctl privacy "${UDID}" grant location "${bundle}" || true
  xcrun simctl privacy "${UDID}" grant photos "${bundle}" || true
  # shellcheck disable=SC2086
  if ! xcrun simctl launch "${UDID}" "${bundle}" ${extra_args}; then
    echo "${app}=launch-failed" >> "${LOG}"
    failures=$((failures + 1))
    return
  fi

  sleep 8
  mkdir -p "${OUT}/${folder}"
  if xcrun simctl io "${UDID}" screenshot "${OUT}/${folder}/ios.png"; then
    status="ok"
    echo "${app}=ok path=${folder}/ios.png" >> "${LOG}"
  else
    echo "${app}=screenshot-failed" >> "${LOG}"
    failures=$((failures + 1))
  fi
  xcrun simctl terminate "${UDID}" "${bundle}" || true
  echo "${app} ${status}"
}

capture_one FocusTimer   com.jianwang.portfolio.focustimer   focus-timer   "-SkipNotificationPrompt"
capture_one SpotJournal  com.jianwang.portfolio.spotjournal  spot-journal
capture_one PulseWeather com.jianwang.portfolio.pulseweather pulse-weather
capture_one LedgerLite   com.jianwang.portfolio.ledgerlite   ledger-lite
capture_one SyncNotes    com.jianwang.portfolio.syncnotes    sync-notes

echo "failures=${failures}" >> "${LOG}"
cat "${LOG}"
if [ "${failures}" -ne 0 ]; then
  exit 1
fi
