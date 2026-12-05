# Accessibility

Checklist for the five portfolio apps on iOS and Android. The same pass that added this file also changed the apps. A checklist with no code behind it would not be useful in an interview.

## What was actually run (5 Dec 2026)

This environment is a Linux cloud VM. It cannot run Xcode, an iOS simulator, VoiceOver, or Dynamic Type.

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

- Focus Timer at 1.3 still shows `25:00`, the three controls, and the tabs. Frame: [`android-en-font-1.3.png`](screenshots/focus-timer/android-en-font-1.3.png).
- Ledger Lite at 1.3 makes rows taller. Health and Shopping stay on the horizontal chip row (scroll sideways). The sixth expense starts under the add button; after a scroll, Headphones and its delete control sit fully above the button. The list bottom padding is 88 dp so that scroll can clear the button. Frame: [`android-en-font-1.3.png`](screenshots/ledger-lite/android-en-font-1.3.png).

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

### iOS

No VoiceOver run. No Dynamic Type run. Launch screenshots, not accessibility passes, exist for Focus Timer, Spot Journal, and Ledger Lite on an iPhone 17 Pro Max, iOS 26.2 (UDID `3E44926A-DE61-4F89-B5C6-C88573CF235E`), Xcode 16.4, `macos-15`, from [run 47466094132](https://github.com/wjdartmouth/mobile-dev-portfolio/actions/runs/47466094132). Pulse Weather and Sync Notes were not captured. The later green test run [47467467552](https://github.com/wjdartmouth/mobile-dev-portfolio/actions/runs/47467467552) did not take screenshots. The manual workflow `.github/workflows/ios-screenshots.yml` has not been run.

## Checklist

| Check | What “done” means |
|-------|-------------------|
| VoiceOver / TalkBack labels | Icon-only controls have a name. A row that is one action is one element, not a pile of unlabeled pieces. |
| Traits | Buttons stay buttons. The selected filter exposes selected. The live timer is marked as updating. Section titles that are plain text are headings on Android. |
| Dynamic Type / font scale | Body copy uses text styles (`.body`, `.headline`, Material `typography`). Display numbers use `@ScaledMetric` or `sp` / `displayLarge`, with `minimumScaleFactor` or `maxLines = 1` so they shrink instead of clipping. |
| Content descriptions | Charts and maps have one description. Decorative glyphs are hidden when the text next to them already says the same thing. |
| Contrast | Primary reading text uses the system or Material `onSurface` color, which tracks light and dark. Icon artwork uses white glyphs on the darker end of each brand gradient. Measured contrast of white on that darker color: Focus Timer 14.2:1, Spot Journal 10.3:1, Pulse Weather 9.2:1, Ledger Lite 16.7:1, Sync Notes 12.2:1. |
| Hit targets | Custom controls aim for 44×44 pt on iOS and 48×48 dp on Android. System toolbar and Material icon buttons already sit on that grid. |

## What changed in the apps

| App | iOS | Android |
|-----|-----|---------|
| Focus Timer | Phase, remaining time, and the three controls are labeled. The countdown uses `@ScaledMetric` and is an updating element. The history chart is one element. | Tabs, controls, chart columns, and sliders have descriptions. The clock uses `displayLarge` (`sp`). The history row can grow past 120 dp. The Glance widget has one content description. |
| Spot Journal | New-entry and map pins are labeled. Pin art is at least 44 pt. The photo in the editor is labeled. | List, map, gallery, camera, delete, and location controls have descriptions. Map rows are at least 48 dp tall. |
| Pulse Weather | Temperature uses `@ScaledMetric`. Hourly cells combine into one element. The chart is one element. Wind and humidity numbers follow the locale. | Search, refresh, location, and the unit toggle are described. Forecast rows are at least 48 dp. The hourly chart is one element. |
| Ledger Lite | Export, add, total, and each expense row are labeled. Category chips are at least 44 pt tall. The donut is one element. | Export, add, total, delete, and the donut are described. Category chips use the localized name. |
| Sync Notes | Sync, new note, pin, and the account banner are labeled. Empty titles read as “Untitled” / 「無題」. | Sync, add, pin, delete, and the mode icon are described. Status text has an explicit description. |

## Honest gaps

- **No real device.** Nothing here was a phone in a hand. VoiceOver was not run. Dynamic Type was not run. TalkBack was only switched on long enough to see the service bind and a permission dialog; there was no screen-by-screen pass and no check of what it spoke.
- **Font scale 1.3 is the standard slider maximum, not “largest display size.”** A scale of 2.0 and a density change were not tried.
- **Widgets and Live Activities are not in CI.** Focus Timer’s iOS test action does not build the widget extension. The home-screen widget uses `@ScaledMetric` for the clock, but Lock Screen families are system-sized and were not exercised. The Android Glance widget uses `sp` (it scales) and a single content description; TalkBack on a launcher was not run.
- **Charts are summaries.** VoiceOver / TalkBack get one description for a chart, not a bar or a point. Focus Timer on Android is the exception: each recent-day column has its own description.
- **Spot Journal’s map is a WebView** (Leaflet). TalkBack sees one node for the map (`OpenStreetMap with N pins`). Markers inside the page are not separate accessibility nodes. The list under the map is.
- **Editor fields.** Android note and body fields use `minLines` (4 and 6) instead of a fixed `120.dp` / `240.dp` height, so the field can grow with the font. The iOS photo still has a max height. Very large Dynamic Type on iOS was not run.
- **Timer ring and weather symbol** are drawn, not text. The number next to them scales. The ring diameter stays 260 pt / 260 dp, so an extremely large clock shrinks via `minimumScaleFactor` / `maxLines` rather than pushing the controls off screen. That tradeoff was not checked on a device.
- **CSV stays English.** Ledger headers and the word used for a missing category inside the file are the stable export, not UI copy. Domain tests lock that text.
- **Duration tokens stay numeric** (`1:05`, `1h 01m`, `%02d:%02d`). Those strings are asserted by the timer tests. The labels around them are localized.
- **Currency is not one model.** iOS formats with the device currency (major units, no stored code). Android stores USD cents and formats **USD** with the device locale’s symbol placement and separators, so ¥ is not applied to a cent value. English (United States) still shows `$48.50`.
