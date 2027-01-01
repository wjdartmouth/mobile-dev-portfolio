# App gallery · 画面一覧

[English](../../README.md) · [日本語](../../README.ja.md) · [Recordings / 動画](../demos/README.md) · [Run / 起動](../run.md)

Select an image for full resolution. The iOS column shows English simulator launches. The two Japanese columns use the same Android app state in light and dark mode. The last column compares English at standard and enlarged text sizes.

画像を選ぶと原寸で開きます。iOS は英語での起動画面です。Android は日本語のライト・ダーク表示と、英語の標準・拡大文字を比較できます。

| App | iOS · EN | Android · ライト | Android · ダーク | Android · EN |
| --- | :---: | :---: | :---: | --- |
| **[Focus Timer](../run.md#focus-timer)**<br>集中と休憩のリズムを自分のペースで。 | [<img src="focus-timer/ios.png" width="154" alt="Focus Timer paused at 25:00">](focus-timer/ios.png) | [<img src="focus-timer/android-ja-light.png" width="154" alt="25-minute focus session, light mode">](focus-timer/android-ja-light.png) | [<img src="focus-timer/android-ja-dark.png" width="154" alt="25-minute focus session, dark mode">](focus-timer/android-ja-dark.png) | [1.0×](focus-timer/android-en.png) · [1.3×](focus-timer/android-en-font-1.3.png) |
| **[Sync Notes](../run.md#sync-notes)**<br>圏外でも、次の待ち合わせをメモ。 | [<img src="sync-notes/ios.png" width="154" alt="Local-only notes list">](sync-notes/ios.png) | [<img src="sync-notes/android-ja-light.png" width="154" alt="Book club meeting note, light mode">](sync-notes/android-ja-light.png) | [<img src="sync-notes/android-ja-dark.png" width="154" alt="Book club meeting note, dark mode">](sync-notes/android-ja-dark.png) | [1.0×](sync-notes/android-en.png) · [1.3×](sync-notes/android-en-font-1.3.png) |
| **[Pulse Weather](../run.md#pulse-weather)**<br>通信が途切れても、最後の予報を手元に。 | [<img src="pulse-weather/ios.png" width="154" alt="Offline error with retry action">](pulse-weather/ios.png) | [<img src="pulse-weather/android-ja-light.png" width="154" alt="Cached Osaka forecast, light mode">](pulse-weather/android-ja-light.png) | [<img src="pulse-weather/android-ja-dark.png" width="154" alt="Cached Osaka forecast, dark mode">](pulse-weather/android-ja-dark.png) | [1.0×](pulse-weather/android-en.png) · [1.3×](pulse-weather/android-en-font-1.3.png) |
| **[Ledger Lite](../run.md#ledger-lite)**<br>旅先での出費を円とドルに分けて確認。 | [<img src="ledger-lite/ios.png" width="154" alt="Empty expense list">](ledger-lite/ios.png) | [<img src="ledger-lite/android-ja-light.png" width="154" alt="Eighty synthetic expenses, light mode">](ledger-lite/android-ja-light.png) | [<img src="ledger-lite/android-ja-dark.png" width="154" alt="Eighty synthetic expenses, dark mode">](ledger-lite/android-ja-dark.png) | [1.0×](ledger-lite/android-en.png) · [1.3×](ledger-lite/android-en-font-1.3.png) |
| **[Spot Journal](../run.md#spot-journal)**<br>位置情報を付けずに残せる散歩の記録。 | [<img src="spot-journal/ios.png" width="154" alt="Empty journal with map tab">](spot-journal/ios.png) | [<img src="spot-journal/android-ja-light.png" width="154" alt="Sample walking journal entries, light mode">](spot-journal/android-ja-light.png) | [<img src="spot-journal/android-ja-dark.png" width="154" alt="Sample walking journal entries, dark mode">](spot-journal/android-ja-dark.png) | [1.0×](spot-journal/android-en.png) · [1.3×](spot-journal/android-en-font-1.3.png) |

## Capture conditions · 撮影条件

- [iOS run](https://github.com/wjdartmouth/mobile-dev-portfolio/actions/runs/53071348897) · [Manifest and checksums](ios-manifest.md) · [Method](../ios-screenshot-evidence.md). Debug simulator builds use local-only Sync Notes and a simulated offline response in Pulse Weather. Focus Timer skips the notification prompt.
- [Android run](https://github.com/wjdartmouth/mobile-dev-portfolio/actions/runs/53071348944) · [Capture driver](../../scripts/demos/gallery.py). A Pixel 6 API 34 emulator switches app locale, night mode and font scale. The same synthetic notes, journal entries and cached city names remain in Japanese when the controls switch to English. The older `android-ja.png` paths mirror the light frames.
- [Accessibility results](../accessibility.md) cover a separate large-text configuration. A screenshot alone cannot establish screen-reader navigation.

iOS は未署名のシミュレーター用ビルドです。天気アプリでは通信失敗を再現し、同期メモは端末内保存に設定しました。Android は英語表示に切り替えても、サンプルとして保存したメモや地名は日本語のままです。
