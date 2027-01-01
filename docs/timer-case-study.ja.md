# Focus Timer 設計事例｜アプリを閉じた間の時間をどう扱うか

[日本語トップ](../README.ja.md) · [復元の動画](demos/README.md#focus-timer) · [English technical notes](testing.md#focus-timer-recovery)

25 分の集中を始めた直後に電話がかかってきたとします。10 分後にアプリへ戻ると、残りは約 15 分のはずです。一方、電話に出る前に一時停止を押した人は、元の残り時間から再開したいはずです。この違いを、画面の表示頻度や OS がプロセスを残したかどうかに左右されずに表現することが課題でした。

## どこでずれるのか

旧実装の [Swift](https://github.com/wjdartmouth/mobile-dev-portfolio/blob/222ba7a4f0f22435cac4fbb1a287a2b71eb6a55d/Apps/FocusTimer/Sources/ViewModels/TimerViewModel.swift#L94-L97) と [Kotlin](https://github.com/wjdartmouth/mobile-dev-portfolio/blob/222ba7a4f0f22435cac4fbb1a287a2b71eb6a55d/Android/FocusTimer/app/src/main/java/com/jianwang/portfolio/focustimer/ui/TimerViewModel.kt#L125-L132) は、コールバックのたびに残り時間を 1 秒減らしていました。10 分間呼び出しが止まり、復帰時に 1 回呼ばれた場合、減るのは 1 秒です。これは旧コードから導ける失敗例です。旧バージョンの実測値ではありません。

## 三つの選択肢

| 方式 | 利点 | 問題 |
| --- | --- | --- |
| 1 秒ごとに減算 | 実装が短い | 遅延のたびに誤差が蓄積する |
| 常に端末の日時と終了予定時刻を比較 | 再起動しても計算できる | 計測中に端末の日時を変えると表示が飛ぶ |
| 実行中は単調時計を使い、復元時に日時を参照 | スリープを含む経過時間を使え、再起動にも対応できる | 保存と復元の境界で時計の補正を扱う必要がある |

三つ目を採用しました。時刻の取得と状態の遷移を分けたため、テストでは端末の設定を変えずに 1 時間先まで進められます。[Swift の TimerSession](../Apps/FocusTimer/Sources/Domain/TimerSession.swift) と [Kotlin の TimerSession](../Android/FocusTimer/app/src/main/java/com/jianwang/portfolio/focustimer/domain/TimerSession.kt) に同じ計算を実装しています。

## 状態ごとに保存する値を変える

1. **実行中**　開始時に単調時計の値と残りミリ秒を足して終了点を決めます。iOS は `ContinuousClock`、Android は `elapsedRealtime()` を使います。再描画のたびに終了点から現在値を引き、表示秒数だけを切り上げます。
2. **一時停止中**　残りミリ秒を固定し、終了点を消します。再開時に新しい終了点を作ります。切り上げた秒数を保存すると、停止と再開を繰り返すたびに時間が増えてしまいます。
3. **保存と復元**　セッション ID、種別、予定時間、完了回数、残りミリ秒を保存します。実行中だけ日時に換算した終了予定時刻も保存します。復元時は「保存した残り時間」と「終了予定時刻から現在日時を引いた値」の小さい方を、新しい単調時計の値に足します。期限切れなら表示はゼロです。超過分を残すことで、履歴には本来の終了時刻を記録できます。

復元時に自動で次の計測まで始めると、席を離れていた間に何回も集中した記録がついてしまいます。期限を過ぎていたらその 1 回だけを処理し、次の区間は開始操作を待ちます。通常のフォアグラウンド動作では自動開始の設定に従います。

## 何を確認したか

| 条件 | 期待値と根拠 |
| --- | --- |
| 25 分の計測で次の描画が 600.750 秒後 | 残り 899,250 ミリ秒、表示は 15:00。一時停止して 700 秒待っても同じ。再開の 250 ミリ秒後に 14:59。[Swift テスト](../Apps/FocusTimer/Tests/TimerSessionTests.swift) |
| 4 回目の集中を 60 秒に設定し、1 時間後に復元 | 完了回数は 4 回。長い休憩はテスト設定の 300 秒を残して待機。[Kotlin テスト](../Android/FocusTimer/app/src/test/java/com/jianwang/portfolio/focustimer/domain/TimerSessionTest.kt) |
| Android で実行中に強制終了 | [収録ジョブ](https://github.com/wjdartmouth/mobile-dev-portfolio/actions/runs/53054061000/job/164283069244)でプロセス ID が変化。25:00 から開始し、復元後に 24:44 で一時停止しました。 |
| iOS で一時停止して終了 | [UI テスト](../Apps/FocusTimer/UITests/TimerTests.swift)で再起動後の表示が停止時と同じことを確認します。 |

## 残るリスク

プロセスが存在しない間に端末の日時が進むと、復元時には実際より早く期限切れになることがあります。日時を戻した場合も、保存時の残り時間を上限にできますが、正確な経過時間は復元できません。個人用の集中タイマーではオフラインでの利用を優先しました。

また、正しい残り時間の計算と通知の配信は別の問題です。通知権限や省電力制御、ウィジェットの更新頻度は OS に依存します。次は実機で、履歴の保存中に終了した場合の重複、通知の遅延、再起動後の表示を照合します。[検証手順](testing.md#crash-recovery-and-external-displays)
