# Portfolio release candidate · 2027 年 3 月版の候補

[Verification record](readiness.md) · [Gallery](screenshots/README.md) · [Run locally](run.md) · [Interview guide](interview-qa.md)

This candidate freezes the five pairs of native apps for interview review. The date of each check appears in the [evidence index](readiness.md). Store distribution is separate. All demo content is synthetic.

面接用に iOS・Android 各 5 本の機能を固定しました。検証日は[検証記録](readiness.md)に記載しています。ストアでの配信は別途準備中です。デモには架空のデータを使用しています。

## Focus Timer

A running countdown includes time away. A pause preserves the remaining milliseconds across a restart. An expired session advances once and waits for the user. Android 1.0.1 targets API 36. Notification timing still depends on OS policy.

計測中はアプリを閉じている時間も反映し、一時停止時は残り時間を保持します。期限を過ぎて再起動すると、次の区間は開始待ちになります。通知の時刻は OS の制御を受けます。

[Replay](demos/README.md#focus-timer) · [Clock tests](../Apps/FocusTimer/Tests/TimerSessionTests.swift) · [Android installation checks](distribution.md)

## Sync Notes

Edits and deletions stay pending locally until acknowledged. Competing changes use revision, time and mutation ID in order. Choosing the winning note can discard the other edit. The demo uses two databases and a simulated server.

変更や削除は送信完了まで端末に保持します。競合時は版番号、更新時刻、変更 ID の順で優先します。メモ単位で決めるため、もう一方の編集は失われる場合があります。デモのサーバーは模擬環境です。

[Replay](demos/README.md#sync-notes) · [Recovery tests](../Android/SyncNotes/app/src/test/java/com/jianwang/portfolio/syncnotes/domain/SyncRecoveryTest.kt) · [Provider limits](sync-notes-sync.md)

## Pulse Weather

A failed refresh keeps the selected city's cached forecast and timestamp visible. Retry uses the same coordinates. A late response for a previous selection cannot replace the active city. The demo injects a single failure and fixed temperatures.

通信に失敗しても、選択中の都市の予報と取得時刻を表示します。再試行では同じ座標を使い、以前の都市の応答が遅れて届いても表示を上書きしません。デモの気温はテスト用です。

[Replay](demos/README.md#pulse-weather) · [Request ordering](../Apps/PulseWeather/Tests/WeatherRecoveryTests.swift) · [Retry test](../Android/PulseWeather/app/src/androidTest/java/com/jianwang/portfolio/pulseweather/OfflineRetryTest.kt)

## Ledger Lite

USD cents and whole yen are stored and totaled separately. CSV includes currency. Older iOS records without a known currency require confirmation. A conversion rate is never assumed.

米ドルはセント、円は 1 円単位で保存して別々に集計します。CSV には通貨を含めます。旧 iOS データの通貨が不明な場合は利用者が確認します。自動換算は行いません。

[Money tests](../Apps/LedgerLite/Tests/MoneyTests.swift) · [Migration notes](testing.md#ledger-precision-and-upgrades)

## Spot Journal

Save a photo entry without a location. iOS decodes smaller list and map previews while retaining the saved image. The UI test uses a bundled photo and simulated location denial. Camera access still needs a phone.

位置情報を許可しなくても写真付きの記録を保存できます。iOS では保存画像を保持し、一覧と地図には縮小画像を表示します。テストではサンプル写真を使用し、位置情報の拒否を再現しています。

[Photo relaunch](../Apps/SpotJournal/UITests/JournalTests.swift) · [Thumbnail tests](../Apps/SpotJournal/Tests/JournalThumbnailTests.swift) · [Scrolling measurements](performance.md)
