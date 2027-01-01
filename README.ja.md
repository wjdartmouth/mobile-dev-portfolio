# Jian Wang｜iOS・Android エンジニア

[English](README.md) · **日本語** · [GitHub プロフィール](https://github.com/wjdartmouth) · [面接用の質問と回答](docs/interview-qa.md)

[![Android CI](https://github.com/wjdartmouth/mobile-dev-portfolio/actions/workflows/android.yml/badge.svg)](https://github.com/wjdartmouth/mobile-dev-portfolio/actions/workflows/android.yml)
[![iOS CI](https://github.com/wjdartmouth/mobile-dev-portfolio/actions/workflows/ios.yml/badge.svg)](https://github.com/wjdartmouth/mobile-dev-portfolio/actions/workflows/ios.yml)
![iOS 17+](https://img.shields.io/badge/iOS-17%2B-303745)
![Android 8+](https://img.shields.io/badge/Android-8%2B-18664b)
[![MIT ライセンス](https://img.shields.io/badge/license-MIT-455a91)](LICENSE)

SwiftUI と Jetpack Compose で、日英両対応のアプリを5本開発しました。プロセスの終了、メモの同時編集、通信の失敗からどう復旧するかを、日本語字幕付きの短い動画で紹介します。

| Focus Timer | Sync Notes | Pulse Weather |
| :---: | :---: | :---: |
| [<img src="docs/screenshots/focus-timer/android-ja-light.png" alt="集中タイマーの残り時間" width="140">](docs/demos/README.md#focus-timer) | [<img src="docs/screenshots/sync-notes/android-ja-light.png" alt="同期メモに保存した読書会の集合場所" width="140">](docs/demos/README.md#sync-notes) | [<img src="docs/screenshots/pulse-weather/android-ja-light.png" alt="大阪の天気予報" width="140">](docs/demos/README.md#pulse-weather) |
| [復元の動画](docs/demos/README.md#focus-timer) · [起動](docs/run.md#focus-timer) | [競合解決の動画](docs/demos/README.md#sync-notes) · [起動](docs/run.md#sync-notes) | [再試行の動画](docs/demos/README.md#pulse-weather) · [起動](docs/run.md#pulse-weather) |

**最初に試すなら**　アカウント不要の Focus Timer を [Android](docs/run.md#android) または [iPhone シミュレーター](docs/run.md#ios) で起動できます。[全5本のライト・ダーク表示](docs/screenshots/README.md)もご覧ください。

**最終確認 2027 年 1 月 1 日** · [リリースノート](docs/release-notes.md) · [ビルドと未検証項目](docs/readiness.md)

## 操作が中断されたときの設計

| アプリと利用場面 | 設計上の判断 | 確認した結果 |
| --- | --- | --- |
| **Focus Timer**　勉強中に別のアプリを開いても、集中時間を正しく計測したい。 | 経過時間から残り時間を計算。実行中は終了予定時刻を、一時停止中は残り時間を保存します。 | 25 分で開始し、強制終了と再起動を経て残り 24 分 44 秒で一時停止しました。[iOS の復元テスト](Apps/FocusTimer/UITests/TimerTests.swift)では一時停止した値を維持します。[時計のテスト](Android/FocusTimer/app/src/test/java/com/jianwang/portfolio/focustimer/domain/TimerSessionTest.kt) |
| **Sync Notes**　オフラインでメモを編集し、別の端末の変更と照合したい。 | 未送信の変更を端末に保存し、版番号、更新時刻、変更 ID の順に比較します。 | [模擬サーバーでの競合テスト](scripts/demos/NoteConflictDemo.kt)では、再同期後も両方のデータベースが第3版で一致しました。[削除と再送のテスト](Android/SyncNotes/app/src/test/java/com/jianwang/portfolio/syncnotes/domain/SyncRecoveryTest.kt) |
| **Pulse Weather**　圏外でも、最後に取得した予報と更新時刻を確認したい。 | 検索時の座標ごとに予報を保存し、再試行でも同じ都市を指定します。 | [模擬 API のテスト](Android/PulseWeather/app/src/androidTest/java/com/jianwang/portfolio/pulseweather/OfflineRetryTest.kt)では、更新失敗時も大阪の 11°C を表示し、再試行で 19°C に切り替わりました。 |

## ほかのアプリ

- **[Ledger Lite](docs/run.md#ledger-lite)**　旅先の支出を円と米ドルに分けて集計できます。[Android の入力テスト](Android/LedgerLite/app/src/androidTest/java/com/jianwang/portfolio/ledgerlite/EntryFlowTest.kt)では 1.15 ドルを 115 セントとして保存します。[iOS の金額テスト](Apps/LedgerLite/Tests/MoneyTests.swift)
- **[Spot Journal](docs/run.md#spot-journal)**　写真に短いメモを添えて、位置情報なしでも記録できます。[iOS のテスト](Apps/SpotJournal/UITests/JournalTests.swift)では位置情報の拒否を再現し、保存したサンプル写真を再起動後に開きます。[Android の復元テスト](Android/SpotJournal/app/src/androidTest/java/com/jianwang/portfolio/spotjournal/EntryFlowTest.kt)

## 設計と検証

[タイマーの設計事例](docs/timer-case-study.ja.md) · [構成](docs/architecture.md) · [テスト](docs/testing.md) · [性能計測](docs/performance.md) · [アクセシビリティ](docs/accessibility.md) · [検証記録](docs/readiness.md)

[動画と文字起こし](docs/demos/README.md)ではサンプルデータを使っています。Sync Notes は Android の標準ビルドと未署名の iOS ビルドで端末内保存を利用できます。[CloudKit と Firestore の設定・検証範囲](docs/sync-notes-sync.md)をご確認ください。実機での読み上げ、署名が必要な機能、ストア配信は未検証です。

[SwiftUI](Apps/) · [Android](Android/) · [変更履歴](CHANGELOG.md) · [ロードマップ](ROADMAP.md) · [MIT ライセンス](LICENSE)
