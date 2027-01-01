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

### Repeat the unsigned checks

From the repository root, with the [Android SDK installed](run.md#android), run the following in a disposable checkout.

```bash
(cd Android/FocusTimer && ./gradlew :app:testDebugUnitTest :app:bundleRelease)
unzip -tq Android/FocusTimer/app/build/outputs/bundle/release/app-release.aab
```

The [Portfolio recordings workflow](../.github/workflows/demos.yml) builds both versions in isolation. Its [install check](../scripts/demos/timer_install.py) uses a fresh API 36 emulator and synthetic sessions. It compares the paused clock across `adb install -r`, uninstalls the app, verifies the initial 25:00 on a clean installation and runs the timer again with notifications denied via ADB. The fresh install check clears app data. Use only the disposable emulator.

### Candidate observations

The [1 January API 36 job](https://github.com/wjdartmouth/mobile-dev-portfolio/actions/runs/53071348944/job/164339343133) read code 2, version 1.0.1 and target 36 from the merged release manifest. It verified the AAB archive and checked all load segments of the AndroidX graphics path and DataStore native libraries for arm64-v8a and x86_64 against a 16 KiB minimum. Test Play-generated APKs on a [16 KB device](https://developer.android.com/guide/practices/page-sizes) too. ELF alignment alone cannot prove installation or runtime behavior on that configuration.

The merged manifest requested notifications, vibration, boot completion, wake locks, network state and foreground service access, plus the app-specific dynamic receiver permission. It did not request Internet access. The app schedules a [replaceable inexact alarm](../Android/FocusTimer/app/src/main/java/com/jianwang/portfolio/focustimer/service/SessionAlarm.kt). Android can transfer or back up local data under [system backup settings](https://developer.android.com/identity/data/autobackup).

The upgrade preserved 24:54, and a fresh install counted down from 25:00 to 24:55 with notifications denied. These are results on a Pixel 6 API 36 virtual device. The earlier run failed before exercising the upgrade when the previous build was not visible to UI Automator. The test now waits for startup and checks foreground focus.

## Listing drafts

| Field | English | 日本語 |
| --- | --- | --- |
| Name | Focus Timer | 集中タイマー |
| Short description | Plan focus sessions, pause when needed and review your time offline. | 集中と休憩を自分のペースで。オフラインでも計測履歴を確認できます。 |
| Description | Choose the length of your focus sessions and breaks. Pause to keep the exact time remaining, or leave the timer running while you switch apps. Reopen it to catch up. Review completed sessions in History, add a home screen widget and choose whether to receive alerts. No account required. | 集中時間と休憩時間を設定できます。一時停止すると残り時間を保存し、計測中なら別のアプリを使っている間も時間が進みます。履歴で振り返り、ホーム画面にウィジェットを追加できます。通知は任意で、アカウント登録は不要です。 |
| Test release notes | Updated for Android 16. Please check that a paused session survives the update and that timing works without alerts. | Android 16 に対応しました。更新後に一時停止中の残り時間が維持されることと、通知を許可しなくても計測できることをご確認ください。 |

Use the [English](screenshots/focus-timer/android-en.png), [Japanese light](screenshots/focus-timer/android-ja-light.png) and [Japanese dark](screenshots/focus-timer/android-ja-dark.png) timer frames for review. Capture the running timer and a synthetic history in both languages on the signed build. Check current icon, feature graphic, screenshot and listing requirements before upload.

## Owner-run internal test

1. Check account verification, testing eligibility, package ownership, target policy, app access, audience, content rating, ads, data safety and support details. Verify the signed bundle in Play Console and inspect the pre-launch report.
2. Invite consenting testers on the internal track. Test a clean install using the Play opt-in link and a phone without restored data. Verify English and Japanese, large type, TalkBack order, widget controls, rotation and notification denial.
3. On a second phone, install the previous signed build, save settings, complete one focus session and pause another. Update through Play without uninstalling. Compare the settings, history count and remaining time. Reboot, relaunch and check for duplicate alerts.
4. Record build codes, Android version, model, locale, results and redacted failures. Stop rollout for lost data, duplicate completions or broken timing. Fix forward with a higher code and repeat affected checks. Keep tester identities private.
5. Review beta feedback and rollout scope with the account owner. Record internal distribution, submission, approval and public availability separately. Keep [recordings](demos/README.md) and [local installation](run.md) available for interviews independently of store access.
