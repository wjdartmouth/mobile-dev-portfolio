# Focus Timer · Google Play preparation

[Portfolio release notes](release-notes.md) · [Android source](../Android/FocusTimer/) · [Support and privacy](focus-timer-support.md)

**Decision on 1 January 2027** — Prepare Google Play internal testing first. The Android emulator lets us exercise an upgrade, a clean install and a denied permission with the existing project. A Play Console account, upload key and physical test phone have not been verified. No store upload, rollout or public listing has occurred.

## Build and review

| Item | Candidate | Owner check before upload |
| --- | --- | --- |
| Identity | `com.jianwang.portfolio.focustimer` · 1.0.1 · code 2, up from 1 | Confirm the package is available or matches the existing app. Check every Play track for a higher version code. |
| Platform | Minimum API 26. Compile and target API 36. JDK 17, AGP 8.10.1, Gradle 8.11.1. | [Google's phone target policy](https://developer.android.com/google/play/requirements/target-sdk) requires API 36 from 31 August 2026. Recheck on submission day. [AGP compatibility](https://developer.android.com/build/releases/past-releases/agp-8-10-0-release-notes) |
| Signing | CI builds an unsigned Android App Bundle. The two emulator APKs share a disposable debug key. | Use [Play App Signing](https://developer.android.com/studio/publish/app-signing) and the owner's upload key. Verify the certificate and keep backups offline. Keep keystores and passwords out of Git. |
| Notifications | Android 13+ prompts for permission on launch. Timing remains usable after denial. Alerts use an inexact alarm. | On a phone, try Allow, Deny, dismissal, later changes in Settings and overnight idle. Verify one alert at most. [Android guidance](https://developer.android.com/develop/ui/compose/notifications/notification-permission) |
| Data safety | Local history, settings and countdown state. No login, advertising SDK or analytics endpoint. OS backup is enabled. | Review [data-use declarations](https://developer.android.com/privacy-and-security/declare-data-use), dependency behavior, system backups and the final signed manifest. Complete the form for the actual distribution track. |
| Public contact | [Bilingual help and privacy text](focus-timer-support.md) includes notification troubleshooting, retention and deletion. | After merge, test the [support URL](https://github.com/wjdartmouth/mobile-dev-portfolio/blob/main/docs/focus-timer-support.md) signed out. Supply an owner-approved monitored email and a stable public privacy policy URL before submission. |

The Android developer pages for target SDK, signing, notifications, backup and data use were reviewed for this packet. The Play Help pages for [listing setup](https://support.google.com/googleplay/android-developer/answer/9859152), [graphic assets](https://support.google.com/googleplay/android-developer/answer/9866151) and [account testing requirements](https://support.google.com/googleplay/android-developer/answer/14151465) require a final check in Play Console. Do not assume eligibility for production from an internal test.

## Build and verify the review package

Use [Focus Timer release](../.github/workflows/focus-timer.yml) on a reviewed commit. It runs for relevant pull requests, changes on `main` and manual dispatch. Run it again on the merged `main` revision before distribution. Check that the run succeeded and that its commit matches the one approved for testing. The temporary APK and debug key stay on the disposable runner.

1. Download the `focus-timer-unsigned-<commit>` artifact within 14 days. Extract it outside the repository on a trusted computer. Save the AAB SHA-256 from the job summary independently of the ZIP.
2. Inside the extracted directory, run `shasum -a 256 -c SHA256SUMS` and inspect `source.txt`. Match the AAB digest to the job summary. The checksum file alone cannot establish who built the package.
3. Review `manifest.xml`, the lint report, the bilingual text under `play/`, the screenshots and the support text. Check the version code against every Play track, including drafts. If a change is needed, update the app version and [release expectations](../scripts/focus_timer/verify.py), rerun CI and review the new artifact.
4. For a local rebuild on Linux with [JDK 17 and the Android SDK](run.md#android), install Bash, Python 3.10+, curl, unzip, binutils and coreutils. Run `bash scripts/focus_timer/prepare.sh` from a clean checkout. This produces the unsigned bundle and a local test APK. CI separately adds the device checks, screenshots and provenance.

The [preparation script](../scripts/focus_timer/prepare.sh) runs Release unit tests, Android lint and `bundleRelease`. It checks the published digest of [bundletool 1.18.3](https://github.com/google/bundletool/releases/tag/1.18.3), validates the AAB, reads its base manifest, checks native load alignment and generates a universal APK. It verifies the APK signature and 16 KiB ZIP alignment. Unexpected permissions, a debug or test-only manifest, or a mismatched package or version stop the build.

The [installation check](../scripts/demos/timer_install.py) uses an API 36 emulator. It installs the previous Debug build, pauses a timer and upgrades to the non-debug APK generated from the bundle. Both APKs use the runner's temporary signing identity. The check uninstalls the app, starts fresh with notification permission denied through ADB, completes a real five-minute focus session and checks its history after relaunch. Use a disposable emulator only. Play-generated splits, Play signing, backups on an existing phone and physical 16 KiB devices still need owner testing.

## Sign locally with the upload key

Use the upload certificate registered in Play Console. For a first release, have the account owner establish and back up the upload key and confirm its public certificate independently. Keep the private key and passwords offline. The Play app-signing certificate can differ from the upload certificate. Do not send signing material through chat, commit it or put passwords in commands.

With JDK 17 tools on PATH, run the [signing helper](../scripts/focus_timer/sign.py) from the reviewed source checkout in a private terminal. Replace all five placeholders below. The file hash comes from the successful job summary. The certificate fingerprint comes from the approved upload certificate.

```bash
python3 scripts/focus_timer/sign.py \
  /path/to/review/focus-timer-unsigned.aab /private/path/to/upload.jks UPLOAD_ALIAS \
  --bundle-sha256 REVIEWED_AAB_SHA256 \
  --certificate-sha256 UPLOAD_CERTIFICATE_SHA256
```

The JDK prompts for the keystore password during certificate export and again during signing. The helper checks the input digest, checks the public certificate before signing and verifies the JAR signature against a temporary trust store containing only that certificate. It writes `focus-timer-upload.aab` beside the original on success and refuses to replace an existing output. Record the new digest and retain the original unsigned bundle. Use a filesystem supporting hard links. Never upload the unsigned AAB, an emulator APK or a disposable test signature to Play.

## Earlier Debug installation evidence

The [1 January API 36 job](https://github.com/wjdartmouth/mobile-dev-portfolio/actions/runs/53071348944/job/164339343133) read code 2, version 1.0.1 and target 36 from the merged release manifest. It verified the AAB archive and checked all load segments of the AndroidX graphics path and DataStore native libraries for arm64-v8a and x86_64 against a 16 KiB minimum. Test Play-generated APKs on a [16 KB device](https://developer.android.com/guide/practices/page-sizes) too. ELF alignment alone cannot prove installation or runtime behavior on that configuration.

The merged manifest requested notifications, vibration, boot completion, wake locks, network state and foreground service access, plus the app-specific dynamic receiver permission. It did not request Internet access. The app schedules a [replaceable inexact alarm](../Android/FocusTimer/app/src/main/java/com/jianwang/portfolio/focustimer/service/SessionAlarm.kt). Android can transfer or back up local data under [system backup settings](https://developer.android.com/identity/data/autobackup).

The upgrade preserved 24:54, and a fresh install counted down from 25:00 to 24:55 with notifications denied. These are results on a Pixel 6 API 36 virtual device. The earlier run failed before exercising the upgrade when the previous build was not visible to UI Automator. The test now waits for startup and checks foreground focus.

## Listing drafts

The [English](../Android/FocusTimer/play/en-US/) and [Japanese](../Android/FocusTimer/play/ja-JP/) folders contain separate title, short description, full description and internal release notes files. The release artifact adds 1080 × 1920 portrait screenshots of the running timer, settings and history in both languages. Review each against the corresponding signed build. Confirm the current Play asset requirements and supply the owner-approved store icon, feature graphic, support email and public privacy URL before submission.

## Owner-run internal test

1. Check account verification, testing eligibility, package ownership, target policy, app access, audience, content rating, ads, data safety and support details. Verify the signed bundle in Play Console and inspect the pre-launch report.
2. Invite consenting testers on the internal track and share the [bilingual test guide](../Android/FocusTimer/play/README.md). Test a clean install using the Play opt-in link and a phone without restored data. Verify English and Japanese, large type, TalkBack order, widget state, rotation and notification denial.
3. On a second phone, install the previous signed build, save settings, complete one focus session and pause another. Update through Play without uninstalling. Compare the settings, history count and remaining time. Reboot, relaunch and check for duplicate alerts.
4. Record build codes, Android version, model, locale, results and redacted failures. Stop rollout for lost data, duplicate completions or broken timing. Fix forward with a higher code and repeat affected checks. Keep tester identities private.
5. Review beta feedback and rollout scope with the account owner. Record internal distribution, submission, approval and public availability separately. Keep [recordings](demos/README.md) and [local installation](run.md) available for interviews independently of store access.
