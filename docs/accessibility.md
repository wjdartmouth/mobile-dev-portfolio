# Accessibility verification

## Phase 3 screenshot review

The first Japanese light and dark gallery exposed two low-contrast color pairs. The table uses solid foreground and background pixels from the two Android captures and the WCAG relative luminance formula. It excludes antialiased edges.

| Element | Earlier foreground / background | Ratio | Revised foreground / background | Ratio |
| --- | --- | ---: | --- | ---: |
| [Focus Timer dark Start icon](screenshots/focus-timer/android-ja-dark.png) | `#381E72` / `#2E7D5B` | 2.63:1 | `#073B28` / `#8BD8B3` | 7.55:1 |
| [Pulse Weather light offline label](screenshots/pulse-weather/android-ja-light.png) | `#E39B2D` / `#E6E0E9` | 1.80:1 | `#794600` / `#E6E0E9` | 6.03:1 |

See the [earlier gallery](https://github.com/wjdartmouth/mobile-dev-portfolio/tree/30f253a957a63999b92186b1d0746029908008de/docs/screenshots) and [updated gallery](screenshots/README.md). These two checks cover the captured states only. Review other controls, system overlays, gesture order and speech separately.

## Phase 2 scope

The regression suites exercise accessibility labels and actions on synthetic data. They cannot verify speech, gesture navigation or how comfortable a screen is to read. The following checks are repeatable from the [test instructions](testing.md).

| Platform | Automated checks | Limits |
| --- | --- | --- |
| iOS | Each UI scheme launches with English and Japanese. The second launch requests dark appearance and the largest accessibility category. XCTest checks the primary action and the title field in each editor. | The audit reports contrast, hit regions, descriptions, clipping, Dynamic Type and traits in the job log under `AUDIT`. Findings need review. Missing required controls and audit execution errors fail the test. |
| Android | The disposable API 34 emulator changes from English, light and default density at 1.0 font scale to Japanese, dark and 480 dpi at 2.0. UI Automator checks the localized name and smaller dimension of each app's primary action against 48 dp with pixel rounding tolerance. | The bounds are those exposed to accessibility services. The script can scroll to reveal an action. It cannot verify contrast or speech. The five connected flows run separately with the default configuration. |

## Device results on 31 December 2026

[Android job on revision `434763d`](https://github.com/wjdartmouth/mobile-dev-portfolio/actions/runs/52945986781/job/163923569061) used a Pixel 6 AVD, Google APIs x86_64, Android 14 and Debug builds. All five connected flows passed. Each target below appeared with its expected localized name. The smaller visible dimension was the same in both configurations.

| App | English, light, 1.0, 420 dpi | Japanese, dark, 2.0, 480 dpi | Minimum |
| --- | --- | --- | ---: |
| Focus Timer | Start | 開始 | 72 dp |
| Ledger Lite | Add expense | 支出を追加 | 56 dp |
| Pulse Weather | Refresh | 更新 | 48 dp |
| Spot Journal | New entry | 新しい記録 | 56 dp |
| Sync Notes | New note | 新しいメモ | 56 dp |

### iOS audit review

The [Xcode 16.4 audit jobs](https://github.com/wjdartmouth/mobile-dev-portfolio/actions/runs/52945986845) used iPhone 17 Pro Max simulators on iOS 26.2. The first pass identified clipping in the Sync Notes empty state and status, Pulse Weather error text, and Ledger Lite search and category controls. The follow-up makes the empty and error states scrollable, shortens search prompts, uses an inline category list, and changes the contrast of the retry and expense actions. The forced local mode also stops announcing an iCloud check. Focus Timer uses primary text for the pause state and daily count after contrast warnings. Review any remaining system toolbar and form label findings with VoiceOver before signing off.

[Retest of the five UI schemes on `bc3bd7f`](https://github.com/wjdartmouth/mobile-dev-portfolio/actions/runs/52949625527) passed all flow assertions including the bundled photo and denied-location case. The audit results were mixed.

| App | Observed after the first fixes | Open checks |
| --- | --- | --- |
| Focus Timer | No findings logged for the two launch configurations. | Listen during countdown and completion. |
| Pulse Weather | Error copy and retry contrast findings cleared. | Search field clipping flagged in English and Japanese. |
| Sync Notes | Empty state text and iCloud check findings cleared. | Search, Japanese local status, metadata contrast and Dynamic Type. |
| Ledger Lite | The audit no longer identified Food or the search prompt by name. | Toolbar scaling, contrast and an unidentified clipped element. |
| Spot Journal | Photo persisted after denied location. | Disabled Save contrast, library and search text clipping, Japanese empty state and toolbar scaling. |

The subsequent changes let users activate Save with an empty title and receive a native validation alert, shorten the photo action, wrap the empty state and lay out local status separately from its icon. Check the latest `AUDIT` lines for those controls. Automated findings are advisory because UIKit elements can report clipping even for short prompts. Verify visually and with speech before closing any open check.

On a disposable emulator with TalkBack installed, the Android script also runs a separate focus probe. It attempts three right swipes and one left swipe in each foreground app while touch exploration is active. The probe records focus labels only for the matching package. Empty results, an absent service or a system dialog mean that navigation remains unverified.

On revision `813dd65`, [the Android TalkBack probe](https://github.com/wjdartmouth/mobile-dev-portfolio/actions/runs/52951825344/job/163943099106) attempted swipes in Japanese at enlarged scale. It returned the same label four times for Focus Timer and Sync Notes, and blank labels for Ledger Lite, Spot Journal and Pulse Weather. This does not confirm traversal. The [Sync Notes retest](https://github.com/wjdartmouth/mobile-dev-portfolio/actions/runs/52951825263/job/163943500236) no longer flagged local status. [Spot Journal](https://github.com/wjdartmouth/mobile-dev-portfolio/actions/runs/52951825263/job/163943500230) still reported near-threshold contrast, toolbar scaling and clipping in search and the English library action. Its inline title validation timed out on the simulator, prompting the alert change.

## Manual walkthrough and remaining checks

**Unverified on both platforms** — VoiceOver and TalkBack gestures and speech, visual focus order, external keyboard or switch access, physical-device contrast and precise hit areas. The automated configurations pair English with light and Japanese with dark. Repeat each language in both appearances and at both standard and maximum text sizes. Also change Android display size independently. All combinations outside recorded runs remain open.

Use a clean install and sample content. Record the app commit, model, OS, language, text size, density, appearance and screen-reader version. Swipe right through the actions, swipe left back to the starting point, then double-tap the focused action. Use two-finger scrolling on Android and three-finger scrolling on iOS. Record the first incorrect utterance or unreachable control, fix it and repeat the same steps.

| Flow | Implemented behavior | Verify by hand |
| --- | --- | --- |
| Focus Timer | Scrollable timer on short screens, bounded digits, named controls and remaining time. The iOS history chart lists dates and minutes. Android bars have daily counts. | Start and pause. Listen for a meaningful time on focus, no repeated interruptions while reading other controls and a clear transition at completion. Reopen history. Check the widget and Live Activity on signed devices. |
| Ledger Lite | Category totals are exposed in the Android chart description and in iOS rows. Android totals and expenses scroll together. iOS filter chips have a 44 pt minimum. | Filter a list with USD and JPY, compare chart and rows within each currency, enter an invalid amount, correct it and save. Check edit and delete focus separately. |
| Spot Journal | iOS has a list of pins in the map toolbar. Android has rows below the map. The Android editor scrolls through stacked photo actions. | Open a pin from the list without touching the map. Deny permission, read the error, save without coordinates and reopen the photo. Check the real camera and photo picker. |
| Pulse Weather | Android exposes refresh errors as polite live regions. iOS keeps retry clear of the empty state. | Search for a city, go offline, check cache age, units and forecast labels and retry. Confirm focus stays near the error until success. |
| Sync Notes | The Android editor scrolls. iOS note titles wrap and timestamps use secondary text. | Create, pin, edit and reopen a local note. Confirm save, pending state, sync recovery and delete actions are distinct. |

Check custom controls at 44 × 44 pt on iOS and 48 × 48 dp on Android. Test adjacent hit areas near the edges. Inspect light and dark contrast including errors and disabled actions. Screenshots alone cannot confirm speech or focus.

## Historical checks on 5 December 2026

### Android emulator

| | |
|--|--|
| AVD | `portfolio_api34` |
| Profile | `pixel_6` |
| Image | `system-images;android-34;google_apis;x86_64` |
| `getprop` | `sdk_gphone64_x86_64`, Android 14, API 34, ABI `x86_64` |
| Host | Linux VM, `/dev/kvm`, emulator 37.3.10.0, `-gpu swiftshader_indirect`, no window |

English and Japanese screenshots are in [`docs/screenshots/`](screenshots/). App locale was set with `adb shell cmd locale set-app-locales <package> --locales en-US` or `ja-JP`.

**Font scale.** `adb shell settings put system font_scale 1.3`, which is the top of the standard Android font-size slider. Display size was not changed, and a scale above 1.3 was not used.

- Focus Timer at 1.3 still shows `25:00`, the three controls, and the tabs. Frame: [`android-en-font-1.3.png`](https://github.com/wjdartmouth/mobile-dev-portfolio/blob/5c87b3fc973c53b918ad36a855992a9b12f392ae/docs/screenshots/focus-timer/android-en-font-1.3.png).
- Ledger Lite at 1.3 makes rows taller. Health and Shopping stay on the horizontal chip row (scroll sideways). The sixth expense starts under the add button; after a scroll, Headphones and its delete control sit fully above the button. The list bottom padding is 88 dp so that scroll can clear the button. Frame: [`android-en-font-1.3.png`](https://github.com/wjdartmouth/mobile-dev-portfolio/blob/5c87b3fc973c53b918ad36a855992a9b12f392ae/docs/screenshots/ledger-lite/android-en-font-1.3.png).

**TalkBack.** `com.google.android.marvin.talkback` `versionName=14.2.0.618048417` is on this image. It was enabled (`enabled_accessibility_services` set, `touchExplorationEnabled=true`, service bound as TalkBack). The focused window was the system dialog “Allow Android Accessibility Suite to send you notifications?”. There was no TalkBack gesture walk of the five apps, and spoken output was not checked. The service was turned off afterward. This is not a TalkBack pass.

**Node dump.** `uiautomator dump` of each English first screen, with TalkBack off:

| App | Content descriptions seen |
|-----|---------------------------|
| Focus Timer | Remaining time 25:00, Reset timer, Start, Skip phase |
| Spot Journal | New entry |
| Pulse Weather | Search, Toggle Celsius and Fahrenheit, Use device location, Refresh |
| Ledger Lite | Spending by category chart, Total spending $1,011.09, Delete plus each title, Export CSV, Add expense |
| Sync Notes | Local only, Sync status Local only, Sync now, New note |

The map tab was not opened, so the Leaflet WebView was not dumped again.
