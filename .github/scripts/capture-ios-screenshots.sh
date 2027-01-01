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
MANIFEST="${OUT}/manifest.md"
RUN_SHA="${GITHUB_SHA:-unknown}"
RUN_ID="${GITHUB_RUN_ID:-local}"
RUN_URL="${GITHUB_SERVER_URL:-https://github.com}/${GITHUB_REPOSITORY:-local}/actions/runs/${RUN_ID}"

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
  echo "commit=${RUN_SHA}"
  echo "run_id=${RUN_ID}"
  echo "run_url=${RUN_URL}"
  xcodebuild -version
  echo "entitlements_override=${ENTITLEMENTS}"
  echo "note=Screenshot builds pass CODE_SIGN_ENTITLEMENTS to that empty file. Signed product projects are unchanged."
  echo "location=35.681236,139.767125"
} > "${LOG}"

xcrun simctl boot "${UDID}" || true
xcrun simctl bootstatus "${UDID}" -b
xcrun simctl location "${UDID}" set 35.681236,139.767125 || true

failures=0
results="${OUT}/results.tsv"
: > "${results}"

capture_one() {
  local app="$1"
  local bundle="$2"
  local folder="$3"
  local extra_args="${4:-}"
  local status="failed"
  local image="${OUT}/${folder}/ios.png"
  local derived="${RUNNER_TEMP:-/tmp}/ScreenshotsDerived/${app}"
  echo "---- ${app} ----"

  if ! (cd "${ROOT}/Apps/${app}" && xcodegen generate); then
    echo "${app}	${folder}	xcodegen-failed	-	-" >> "${results}"
    echo "${app}=xcodegen-failed" >> "${LOG}"
    failures=$((failures + 1))
    return
  fi

  if ! xcodebuild build \
      -project "${ROOT}/Apps/${app}/${app}.xcodeproj" \
      -scheme "${app}" \
      -configuration Debug \
      -destination "platform=iOS Simulator,id=${UDID}" \
      -destination-timeout 180 \
      -derivedDataPath "${derived}" \
      CODE_SIGNING_ALLOWED=NO \
      CODE_SIGNING_REQUIRED=NO \
      CODE_SIGN_IDENTITY="" \
      CODE_SIGN_ENTITLEMENTS="${ENTITLEMENTS}" \
      COMPILER_INDEX_STORE_ENABLE=NO; then
    echo "${app}	${folder}	build-failed	-	-" >> "${results}"
    echo "${app}=build-failed" >> "${LOG}"
    failures=$((failures + 1))
    return
  fi

  local app_path
  app_path="$(find "${derived}/Build/Products" -type d -name "${app}.app" -path '*iphonesimulator*' | head -n 1)"
  if [ -z "${app_path}" ]; then
    echo "${app}	${folder}	app-bundle-missing	-	-" >> "${results}"
    echo "${app}=app-bundle-missing" >> "${LOG}"
    failures=$((failures + 1))
    return
  fi

  if ! xcrun simctl install "${UDID}" "${app_path}"; then
    echo "${app}	${folder}	install-failed	-	-" >> "${results}"
    echo "${app}=install-failed" >> "${LOG}"
    failures=$((failures + 1))
    return
  fi

  xcrun simctl privacy "${UDID}" grant location "${bundle}" || true
  xcrun simctl privacy "${UDID}" grant photos "${bundle}" || true
  # shellcheck disable=SC2086
  if ! xcrun simctl launch "${UDID}" "${bundle}" -AppleLanguages "(en)" -AppleLocale en_US ${extra_args}; then
    echo "${app}	${folder}	launch-failed	-	-" >> "${results}"
    echo "${app}=launch-failed" >> "${LOG}"
    failures=$((failures + 1))
    return
  fi

  sleep 8
  mkdir -p "${OUT}/${folder}"
  if xcrun simctl io "${UDID}" screenshot "${image}"; then
    status="ok"
    local dimensions
    dimensions="$(sips -g pixelWidth -g pixelHeight "${image}" 2>/dev/null | awk '/pixelWidth/ {w=$2} /pixelHeight/ {h=$2} END {if (w && h) print w "x" h; else print "unknown"}')"
    local hash
    hash="$(shasum -a 256 "${image}" | awk '{print $1}')"
    echo "${app}	${folder}	${status}	${dimensions}	${hash}" >> "${results}"
    echo "${app}=ok path=${folder}/ios.png dimensions=${dimensions} sha256=${hash}" >> "${LOG}"
  else
    echo "${app}	${folder}	screenshot-failed	-	-" >> "${results}"
    echo "${app}=screenshot-failed" >> "${LOG}"
    failures=$((failures + 1))
  fi
  xcrun simctl terminate "${UDID}" "${bundle}" || true
  echo "${app} ${status}"
}

capture_one FocusTimer   com.jianwang.portfolio.focustimer   focus-timer   "-SkipNotificationPrompt"
capture_one SpotJournal  com.jianwang.portfolio.spotjournal  spot-journal
capture_one PulseWeather com.jianwang.portfolio.pulseweather pulse-weather "-UITestOffline"
capture_one LedgerLite   com.jianwang.portfolio.ledgerlite   ledger-lite
capture_one SyncNotes    com.jianwang.portfolio.syncnotes    sync-notes "-UITestLocalOnly"

{
  echo "# iOS screenshot evidence"
  echo
  echo "- **Commit:** ${RUN_SHA}"
  echo "- **Workflow run:** [${RUN_ID}](${RUN_URL})"
  echo "- **Simulator:** ${NAME} (${RUNTIME}), UDID \`${UDID}\`"
  echo "- **Build:** Debug, English. Pulse Weather simulates offline mode. Sync Notes uses local storage."
  echo "- **Host:** \`macos-15\`"
  echo "- **Xcode:** $(xcodebuild -version | paste -sd ' ' -)"
  echo "- **Location supplied:** 35.681236, 139.767125"
  echo
  echo "| App | Status | Dimensions | SHA-256 |"
  echo "| --- | --- | --- | --- |"
  while IFS=$'\t' read -r app folder status dimensions hash; do
    echo "| ${app} | \`${status}\` | ${dimensions} | \`${hash}\` |"
  done < "${results}"
  echo
  echo "A row is verified only when its status is \`ok\` and the workflow conclusion is \`success\`."
  echo "This is simulator evidence, not signed-device or physical-device evidence."
} > "${MANIFEST}"

echo "failures=${failures}" >> "${LOG}"
cat "${LOG}"
cat "${MANIFEST}"
if [ "${failures}" -ne 0 ]; then
  exit 1
fi

python3 "${ROOT}/scripts/verify-portfolio.py" --ios-capture "${OUT}"
