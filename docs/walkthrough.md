# Walkthroughs · 発表原稿

[Interview questions / 質問集](interview-qa.md) · [Demo clips / 動画](demos/README.md) · [Gallery / 画面一覧](screenshots/README.md)

Pick one language per pass. The first column gives the elapsed time and the next screen to open. In the longer version, let each clip play once before speaking. Open the GIF itself in a fresh tab to start at the first frame. For a still presentation, use the transcripts and point out each state.

言語を一つ選んで練習します。左端の時刻は次の画面に切り替える目安です。5 分版では各動画を別タブで先頭から一度流してから話します。動画を使わない場合は文字起こしの表を順に指します。

## 90 seconds · 90 秒

| Cue | English | 日本語 |
| --- | --- | --- |
| 0:00 [Overview](../README.md) | I’m Jian Wang. I built five apps for both iOS and Android, in English and Japanese. I’ll show three cases where the user comes back to an app and expects their work to be there. | Jian Wang と申します。日英両対応のアプリを iOS と Android で 5 本開発しました。今日は、アプリに戻ったときに利用者が困りやすい三つの場面を紹介します。 |
| 0:20 [Timer](demos/README.md#focus-timer) | A student starts a timer, then takes a call. The old implementation counted callbacks and could lose minutes. Now it reads elapsed time. After a process restart it uses a saved deadline. A pause freezes the remaining time instead. | 勉強中に電話がかかってきたとします。以前のタイマーは画面の更新が止まると時間がずれました。今は経過時間を使い、再起動時には終了予定時刻から復元します。一時停止したときだけ残り時間を固定します。 |
| 0:45 [Notes](demos/README.md#sync-notes) | Two devices edit the same meeting plan. I used two local databases and a simulated server. Both agree on the park at eleven after retry. The library edit is lost. That tradeoff matters for a collaborative editor. | 2 台の端末で読書会の集合場所を変更しました。二つのデータベースと模擬サーバーで試すと、再同期後も両方が「11時・公園」で一致しました。ただし「図書館」という編集は失われます。 |
| 1:08 [Weather](demos/README.md#pulse-weather) | Finally, Osaka stays visible through a failed forecast request. Retry uses the same coordinates. These are controlled tests. My next check is to take two real devices offline and verify that deleted notes stay deleted after reconnecting. | 天気アプリでは、通信に失敗しても大阪の予報を残し、同じ地点で再試行できます。次は実機 2 台で、オフライン中に削除したメモが再接続後に復活しないかを確認します。 |

## Five minutes · 5 分

| Cue | English | 日本語 |
| --- | --- | --- |
| 0:00 [Gallery](screenshots/README.md) | I’m Jian Wang. I built the same five products in SwiftUI and Jetpack Compose. I wanted to see which decisions could stay the same across platforms. Start with the photos and expenses here. Users can deny location access or switch currencies. Their saved data should still make sense. The next three examples show what happens when the process, the network or the order of edits changes underneath the user. | Jian Wang と申します。同じ 5 本のアプリを SwiftUI と Jetpack Compose で実装し、OS が違っても共通にできる設計を考えました。たとえば日記では位置情報を拒否しても写真を保存でき、家計簿では通貨を切り替えても以前の支出の単位が変わりません。ここからは、プロセスの終了、編集の競合、通信の失敗を順に紹介します。 |
| 0:40 [Timer clip](demos/focus-timer.gif) | Watch the time when the app comes back. We force-stopped the process, waited four seconds and launched a new one. By the time we pause, the timer reads twenty-four minutes and forty-four seconds. The old code subtracted one second per callback. If the system suspended the app, the countdown could fall behind. The new code stores an end point on a clock that includes sleep. Each callback just asks how much time remains. | アプリに戻ったときの残り時間に注目してください。プロセスを強制終了し、4 秒待って起動し直しました。一時停止を押したときには残り 24 分 44 秒です。以前はコールバックが来るたびに 1 秒引いていたため、処理が止まると遅れが生じました。今はスリープ中も進む時計で終了点を決め、描画するときに残り時間を求めます。 |
| 1:40 [Clock test](../Apps/FocusTimer/Tests/TimerSessionTests.swift) | Here is a boundary that a video cannot show clearly. Pause with fifteen minutes on screen. The actual remainder is three quarters of a second shorter than that label might suggest. The test advances the clock while paused, restarts it and checks the next change. Across a process restart we need a wall deadline. A manual clock change can still cause early expiry. | 画面に 15 分と出ていても、内部の値はそれより短い場合があります。このテストでは一時停止中に時計を進め、再開から 250 ミリ秒後に表示が変わることを確認します。プロセスが変わると端末の日時を使って復元するため、日時を進めると早く終了してしまう可能性は残ります。 |
| 2:15 [Notes clip](demos/sync-notes.gif) | Both clients start with a book club meeting at the station. A changes it to the library while offline. B moves it to the park and then changes the time. The two edits on B give it the higher revision. After two rounds of sync the stores agree. I used two Room databases and a simulated server. This proves the merge policy for this sequence. It also shows the cost of choosing one whole note. We lose the suggestion to meet at the library. | 読書会の集合場所は最初、駅前でした。A はオフラインで図書館に変更します。B は公園に変えて、さらに時刻も変更したので、版番号が大きくなります。同期を二度行っても結果は一致します。この例では Room のデータベースを二つと、模擬サーバーを使いました。メモ全体を単位にして勝者を決めるため、図書館という提案は失われます。共同編集なら履歴を残すことを検討します。 |
| 3:20 [Weather clip](demos/pulse-weather.gif) | Osaka shows eleven degrees from disk. I made the service fail once, then return nineteen degrees. Retry sends the same coordinates. A different problem occurs when a user switches cities while the first request is still running. The iOS test holds the Tokyo response until Osaka finishes. That way we can reproduce the race without hoping for a slow network. | 保存していた大阪の予報は 11 度です。模擬 API は一度だけ失敗し、再試行で 19 度を返します。座標は同じです。別の問題として、応答を待つ間に都市を切り替える場合があります。iOS のテストでは大阪の取得が終わるまで東京の応答を止め、通信速度に依存せず順序の逆転を再現します。 |
| 4:10 [Evidence](readiness.md) | I separate what each test establishes. A database assertion checks the saved value. A UI test checks what the user can find after reopening. The accessibility audit found clipped labels, but a passing automation run cannot tell me whether a screen reader lands on the right control after a retry. I would check that on a device and repeat the note deletion scenario with two installed clients. Which failure would you like to explore in the code? | 保存した値はデータベースで、再起動後に利用者が見つけられるかは UI テストで確認します。自動検査ではラベルの見切れを発見できましたが、再試行後に読み上げのフォーカスが適切な場所に戻るかは実機での確認が必要です。次はその確認と、実機 2 台でのメモ削除と再接続を試します。ここまでの例の中で、詳しくコードをご覧になりたい箇所はありますか。 |

Timing is a practice aid. Allow a few seconds at each cue for pointing and switching tabs. The cue check budgets 120 English words or 260 Japanese characters per minute, plus the measured clip durations in the longer version. Personal speaking pace and live questions will change the duration. 時間配分は練習用の目安です。説明の速さに合わせて画面を指す時間を調整してください。

## Independent review · 初見での確認

Give a reviewer only the repository home page, a prepared SDK and a running simulator or emulator. Keep the answer key below folded. No cloud sign-in is necessary. Record elapsed time and the first confusing step. An automated link check cannot establish a person's time to find the demo.

初めて見る人にはトップページと準備済みの開発環境だけを渡します。下の確認例は閉じたまま、所要時間と最初に迷った箇所を記録します。クラウドへのログインは不要です。

1. Find a failure-and-recovery clip in 30 seconds. Name the failure and identify any simulated service. 30 秒以内に復旧の動画を見つけ、失敗した操作と模擬環境の有無を説明してください。
2. Launch one app from the documented steps. Time from cloning to the first usable screen. 手順に従って 1 本起動し、クローンから操作可能になるまでの時間を測ってください。
3. Find the test protecting that behavior. Say which assertion would fail if the bug returned. その動作を守るテストを探し、不具合が再発した場合に失敗する検証を説明してください。

<details>
<summary>Reviewer key · 確認例</summary>

| Story | Failure → recovery | Test to inspect |
| --- | --- | --- |
| [Timer](demos/README.md#focus-timer) | Lost callbacks → recover elapsed time. 描画停止後も経過時間を反映。 | [Paused value after relaunch](../Apps/FocusTimer/UITests/TimerTests.swift) and [running recovery](../scripts/demos/capture.py) |
| [Notes](demos/README.md#sync-notes) | Competing edits → both stores agree on revision 3. 競合後も第 3 版で一致。 | [Both Room stores agree after two syncs](../scripts/demos/NoteConflictDemo.kt) |
| [Weather](demos/README.md#pulse-weather) | Failed request → keep Osaka at 11°C and retry to 19°C. 大阪の保存データから同じ地点を再取得。 | [City, temperature and retry assertions](../Android/PulseWeather/app/src/androidTest/java/com/jianwang/portfolio/pulseweather/OfflineRetryTest.kt) |

For each language, try giving the explanation without the clip, then compare with the transcript. If the reviewer misses a step, record the device, language, elapsed time, missed link and expected label. Use a fresh reviewer to check any navigation change.

</details>
