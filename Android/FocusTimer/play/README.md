# Focus Timer · Internal test guide / 内部テストの手順

Use these steps after the owner supplies a Google Play internal testing link. The unsigned bundle in the review package is for the owner only. Use sample sessions and a test phone.

1. **Fresh install.** Install from Play on a phone without restored app data. Deny notifications. Confirm the initial timer shows 25:00. In Settings, set focus time to five minutes.
2. **Recovery.** Start the timer, pause it and note the remaining time. Close and reopen the app. The time should match. Resume, switch apps for a minute and return. The clock should have advanced.
3. **Completion.** Let the session finish. Check for one five-minute entry in History, a short break and no notification. Restart the app, switch languages and check History again.
4. **Update.** If you have a previous Play build, save one session and pause another before updating through Play. Keep the app installed. Compare settings, history and the paused time after updating.
5. **Alerts.** Allow notifications in Android Settings. Finish another session. Note any late, missing or duplicate alert. Check the widget after reopening the app.

Report the app version, phone model, Android version, language, installation path, steps, expected result and observed result to the owner. Omit names, accounts and private session data. [Support and privacy](https://github.com/wjdartmouth/mobile-dev-portfolio/blob/main/docs/focus-timer-support.md)

## 日本語

オーナーから Google Play の内部テスト用リンクを受け取ったら、テスト端末で架空のデータを使ってください。確認用の未署名ファイルはオーナー専用です。

1. **新規インストール**　データを復元せずに Play からインストールし、通知を許可しません。初期表示が 25:00 であることを確認し、設定で集中時間を 5 分にします。
2. **再開**　タイマーを開始し、一時停止して残り時間を控えます。アプリを開き直して同じ時間か確認します。再開後、別のアプリに 1 分ほど切り替えて戻り、残り時間が減っているか確認します。
3. **完了**　集中時間が終わったら、履歴に 5 分の記録が 1 件だけあり、小休憩に切り替わり、通知が来ないことを確認します。アプリを再起動して言語を切り替え、再度履歴を確認します。
4. **更新**　以前の Play 版を使っている場合は、1 回集中を完了し、次のタイマーを一時停止します。アンインストールせずに Play で更新し、設定、履歴、残り時間を比較します。
5. **通知**　Android の設定で通知を許可し、もう一度集中を完了します。通知の遅れ、未着、重複があれば記録します。アプリを開き直した後、ウィジェットも確認します。

アプリのバージョン、機種、Android のバージョン、言語、新規か更新か、操作手順、期待した結果、実際の結果をオーナーに伝えてください。氏名、アカウント情報、個人の履歴は含めないでください。[サポートとプライバシー](https://github.com/wjdartmouth/mobile-dev-portfolio/blob/main/docs/focus-timer-support.md)
