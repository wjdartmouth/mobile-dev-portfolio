# Interview guide · 面接ガイド

[90-second and five-minute scripts / 発表原稿](walkthrough.md) · [Demos / 動画](demos/README.md) · [Run / 起動](run.md) · [Evidence / 検証記録](readiness.md)

**45-minute session / 45 分の進め方**　Spend 5 minutes on the product map, 10 on the timer, 12 on offline data, 8 on the two editors and 10 on verification and questions. Open one linked test at each handoff. アプリの全体像、時計、オフライン処理、入力画面、検証の順に進みます。各節でテストを一つ開き、失敗条件を説明します。

## 00–05 · Design / 設計

### 1. Why five pairs of native apps? / 2 つの OS で同じ題材を扱う理由は？

Holding the user problem constant makes differences in persistence, lifecycle and permissions easier to see. The timer has matching recovery examples in [Swift](../Apps/FocusTimer/Tests/TimerSessionTests.swift) and [Kotlin](../Android/FocusTimer/app/src/test/java/com/jianwang/portfolio/focustimer/domain/TimerSessionTest.kt).

同じ復元条件を両方のテストに与えると、OS ごとの時計や保存方法の違いを切り分けられます。仕様変更時は両方のテストを更新する必要があります。

### 2. What belongs in a view model? / ViewModel の責務は？

The [weather view model](../Apps/PulseWeather/Sources/ViewModels/WeatherViewModel.swift) coordinates selection, loading and errors. It takes a service and location lookup as dependencies. That makes a denied location followed by a successful city search repeatable.

表示状態と操作の順番を担当します。通信と位置情報の取得を外から渡すと、権限を拒否された後の復旧も再現できます。

### 3. SwiftData or Room? / 永続化の境界は？

A note and its pending flag must change together. [SwiftData](../Apps/SyncNotes/Sources/Services/Sync/NoteRepository.swift) uses a model context. [Room](../Android/SyncNotes/app/src/main/java/com/jianwang/portfolio/syncnotes/data/NoteRepository.kt) uses a DAO. Both leave the network outside the local write.

本文と未送信状態を一緒に保存します。保存後に回線が切れても、次回の同期で送信対象を特定できます。

## 05–15 · Focus Timer / 時間の復元

### 4. What broke when callbacks stopped? / 描画が止まると何がずれた？

Counting callbacks lost elapsed time. Calculate the difference to a monotonic end point on each redraw. In the [delayed tick test](../Apps/FocusTimer/Tests/TimerSessionTests.swift), a single update after 600.75 seconds displays 15:00.

残り時間をミリ秒で保持し、表示だけを切り上げます。一時停止して再開すると、次の表示変更まで 250 ミリ秒です。

### 5. How does a countdown survive termination? / 強制終了からどう戻す？

A running snapshot has a wall deadline. A paused snapshot has a fixed remainder. The [recording](demos/README.md#focus-timer) shows a changed process. The [iOS test](../Apps/FocusTimer/UITests/TimerTests.swift) confirms a paused value survives relaunch.

復元時は保存した残り時間を上限にします。端末の日時を進めた場合には早く終了する可能性が残ります。[設計事例](timer-case-study.ja.md)

### 6. What if a session expires overnight? / 翌朝まで戻らなかったら？

Complete one session and wait at the next phase. [TimerSession.advance](../Apps/FocusTimer/Sources/Domain/TimerSession.swift) suppresses auto-start during recovery. The history key is the session ID, so replay can identify the same completion.

復元時は 1 回だけ完了扱いにします。履歴の重複防止にはセッション ID を使います。[保存途中の終了を試す手順](testing.md#crash-recovery-and-external-displays)

### 7. How accurate is the widget? / ウィジェットはどこまで正確？

[WidgetKit](../Apps/FocusTimer/Widgets/FocusHomeWidget.swift) can render a bounded countdown. Glance reads a snapshot on refresh. The OS controls refresh scheduling. CI verifies extension packaging. Delivery and Live Activities need signed-device checks.

更新時刻は OS に依存します。アプリ本体の残り時間、通知の配信、ウィジェットの表示を別々に検証します。[対象範囲](testing.md)

## 15–27 · Offline data / オフライン処理

### 8. How do you settle a conflict? / 同時編集の勝者は？

Compare revision, then timestamp, then mutation ID lexicographically. In the [recorded example](demos/README.md#sync-notes), revision 3 wins. Both stores agree. The library edit is lost, which is a real cost of choosing a whole note.

版番号、更新時刻、変更 ID の順に比較します。結果は一致しますが、敗れた編集内容は残りません。共同編集なら変更履歴や手動マージを検討します。

### 9. Can an old acknowledgement erase a new edit? / 古い応答で新しい編集が消えないか？

Acknowledge only the mutation that was sent. Keep a versioned deletion marker so an older note cannot silently reappear. [Recovery tests](../Android/SyncNotes/app/src/test/java/com/jianwang/portfolio/syncnotes/domain/SyncRecoveryTest.kt)

削除にも版を付けて保持します。現在は期限を設けていないため、規模が大きくなれば、安全に削除できる条件を決める必要があります。

### 10. What does the simulated backend establish? / 模擬環境で何を確認できる？

[Two Room stores](../scripts/demos/NoteConflictDemo.kt) exercise reconciliation twice in one emulator. [Firebase emulators](sync-notes-sync.md#verification-scope) test isolation separately. Signed CloudKit delivery and real two-device reconnect remain open.

同一プロセスで競合解決を検証し、別のテストでアカウント間のアクセス制御を確認します。実機間の配送は別途確認が必要です。

### 11. Can a late Tokyo response replace Osaka? / 東京の応答が後から届いたら？

The selected request owns the result. [iOS tests](../Apps/PulseWeather/Tests/WeatherRecoveryTests.swift) delay Tokyo until Osaka finishes. [Android tests](../Android/PulseWeather/app/src/test/java/com/jianwang/portfolio/pulseweather/data/ForecastFilesTest.kt) also cover a late worker.

選択中の地点とリクエストの世代を確認します。通信のキャンセルが間に合わない場合にも、古い応答から現在の選択を守ります。

### 12. How does retry work without GPS? / 現在地が使えない場合は？

Choose a city manually. Keep its last successful forecast and timestamp visible when refresh fails. [Retry](demos/README.md#pulse-weather) reuses the selected coordinates. An uncached city needs its own empty or error state.

手動検索した地点の座標で再試行します。保存データがなければ別の都市の気温を流用しません。

## 27–35 · Editing data / 入力と保存

### 13. Why store minor units? / 金額の単位は？

Store USD 1.15 as 115 cents and JPY 115 as 115 yen. Group by currency first. The [Android flow](../Android/LedgerLite/app/src/androidTest/java/com/jianwang/portfolio/ledgerlite/EntryFlowTest.kt) reads back the cents after activity recreation.

同じ整数でも通貨で意味が変わります。旧 iOS データの通貨が不明な場合は利用者の確認まで未指定のまま残します。[移行方針](testing.md#ledger-precision-and-upgrades)

### 14. Can I journal without sharing location? / 位置情報を拒否しても保存できる？

Yes. The [iOS flow](../Apps/SpotJournal/UITests/JournalTests.swift) saves a bundled photo and title with simulated denial and reopens the entry. It does not exercise the real camera prompt.

位置情報は任意です。iOS ではタイトルが必須です。Android では本文または写真だけでも保存できます。[入力規則](testing.md)

### 15. Why decode a separate preview? / 一覧で写真をどう扱う？

[ImageIO](../Apps/SpotJournal/Sources/Services/JournalThumbnail.swift) bounds the long edge for list rows and pins. At 3× the limits are 192 and 132 pixels. [Tests](../Apps/SpotJournal/Tests/JournalThumbnailTests.swift) check dimensions and corrupt input. Peak memory still needs profiling.

一覧とピンでは表示用に縮小し、編集用の画像を残します。サイズの上限とメモリの削減量は別々に検証します。

## 35–45 · Evidence and next steps / 検証と次の判断

### 16. What can accessibility automation miss? / 自動検査の限界は？

The [audit](accessibility.md) checks localized controls and exposed bounds. A named 48 dp target can still be hard to reach in reading order. Walk the editor and error recovery with VoiceOver and TalkBack.

ラベルと大きさが正しくても、読み上げ順やエラー後のフォーカス移動には実機での確認が必要です。

### 17. Did the timer get faster? / タイマーは速くなった？

The Android median moved from 179.63 to 147.88 ms across five samples per build. The [trace](performance.md) also shows startup scheduler delay. Fixed run order and a shared host limit causal claims.

中央値は下がりましたが、起動時の CPU 待ちも観測しました。実機で実行順を入れ替え、操作と起動を分けて測ります。

### 18. What would you verify before release? / 公開前の優先事項は？

Run account-switch and offline deletion scenarios on two installed clients with synthetic accounts. Confirm [rules](../Android/SyncNotes/firestore.rules) reject cross-account reads and stale writes. Keep signing files outside Git. Then repeat the [device checklist](readiness.md).

アカウント切り替え時のデータ混在と、削除済みメモの復活を優先して確認します。署名、権限ダイアログ、読み上げも実機で確認します。
