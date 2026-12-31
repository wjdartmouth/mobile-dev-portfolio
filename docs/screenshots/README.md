# App gallery · 画面一覧

[English](../../README.md) · [日本語](../../README.ja.md) · [Recordings / 動画](../demos/README.md) · [Run / 起動](../run.md)

Select a frame for the full resolution image. The paired views use Japanese within each app on an Android 14 emulator. The last column links to earlier captures, which may show different data or layouts.

画像を選ぶと原寸で開けます。Android 14 エミュレーターで各アプリの言語を日本語に設定しました。右端の過去の記録ではデータや画面構成が異なる場合があります。

| App | Light · ライト | Dark · ダーク | Earlier captures · 過去の記録 |
| --- | :---: | :---: | --- |
| **[Focus Timer](../run.md#focus-timer)**<br>集中と休憩のリズムを自分のペースで。 | [<img src="focus-timer/android-ja-light.png" width="178" alt="Timer at the start of a focus interval, light mode">](focus-timer/android-ja-light.png) | [<img src="focus-timer/android-ja-dark.png" width="178" alt="Timer at the start of a focus interval, dark mode">](focus-timer/android-ja-dark.png) | [iOS](focus-timer/ios.png) · [Android EN](focus-timer/android-en.png) · [JA](focus-timer/android-ja.png) |
| **[Sync Notes](../run.md#sync-notes)**<br>圏外でも、次の待ち合わせをメモ。 | [<img src="sync-notes/android-ja-light.png" width="178" alt="Reading group meeting note, light mode">](sync-notes/android-ja-light.png) | [<img src="sync-notes/android-ja-dark.png" width="178" alt="Reading group meeting note, dark mode">](sync-notes/android-ja-dark.png) | [iOS](sync-notes/ios.png) · [Android EN](sync-notes/android-en.png) · [JA](sync-notes/android-ja.png) |
| **[Pulse Weather](../run.md#pulse-weather)**<br>通信が途切れても、最後の予報を手元に。 | [<img src="pulse-weather/android-ja-light.png" width="178" alt="Osaka forecast, light mode">](pulse-weather/android-ja-light.png) | [<img src="pulse-weather/android-ja-dark.png" width="178" alt="Osaka forecast, dark mode">](pulse-weather/android-ja-dark.png) | [iOS](pulse-weather/ios.png) · [Android EN](pulse-weather/android-en.png) · [JA](pulse-weather/android-ja.png) |
| **[Ledger Lite](../run.md#ledger-lite)**<br>旅先での出費を円とドルに分けて確認。 | [<img src="ledger-lite/android-ja-light.png" width="178" alt="Ledger with synthetic expenses, light mode">](ledger-lite/android-ja-light.png) | [<img src="ledger-lite/android-ja-dark.png" width="178" alt="Ledger with synthetic expenses, dark mode">](ledger-lite/android-ja-dark.png) | [iOS](ledger-lite/ios.png) · [Android EN](ledger-lite/android-en.png) · [JA](ledger-lite/android-ja.png) |
| **[Spot Journal](../run.md#spot-journal)**<br>位置情報を付けずに残せる散歩の記録。 | [<img src="spot-journal/android-ja-light.png" width="178" alt="Journal list with sample walks, light mode">](spot-journal/android-ja-light.png) | [<img src="spot-journal/android-ja-dark.png" width="178" alt="Journal list with sample walks, dark mode">](spot-journal/android-ja-dark.png) | [iOS](spot-journal/ios.png) · [Android EN](spot-journal/android-en.png) · [JA](spot-journal/android-ja.png) |

## Capture notes · 撮影条件

[Capture job at `c4ddecd`](https://github.com/wjdartmouth/mobile-dev-portfolio/actions/runs/53056509868/job/164290988607) produced these ten frames before a separate timer replay failed. The [contrast review](../accessibility.md#phase-3-screenshot-review) compares two controls with the prior capture.

The [gallery script](../../scripts/demos/gallery.py) toggles system night mode and launches the normal Debug activities after preparing synthetic data. The [note conflict](../../scripts/demos/NoteConflictDemo.kt) and [weather retry](../../scripts/demos/WeatherDemo.kt) fixtures provide the saved state. The network stays off. Dates and system chrome follow the emulator clock and locale.

The [iOS capture notes](../ios-screenshot-evidence.md) distinguish the committed frames from the manual release workflow. For scaled English text, see [Focus Timer](focus-timer/android-en-font-1.3.png) and [Ledger Lite](ledger-lite/android-en-font-1.3.png). [Accessibility checks](../accessibility.md) cover a separate configuration.
