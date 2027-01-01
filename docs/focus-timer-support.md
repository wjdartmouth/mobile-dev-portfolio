# Focus Timer for Android · 集中タイマー

[English](#support) · [日本語](#使い方とサポート) · [Source / ソース](../Android/FocusTimer/)

## Support

**Why did the timer keep counting when I left?** A running session includes time away. Tap Pause before leaving if you want to keep the remaining time. After an interruption, reopen the app to reconcile the session. If the session expired while the app was closed, the next interval waits for you to start it.

**Why was the notification late or missing?** Open Android Settings → Apps → Focus Timer → Notifications and allow alerts. Timing works with notifications turned off. Battery restrictions, a force-stop or restarting the phone can delay or prevent an alert. The widget may refresh later than the app. Check the app before relying on an alert.

**How can I report a problem?** [Open a GitHub issue](https://github.com/wjdartmouth/mobile-dev-portfolio/issues/new) with the Android version, app version, expected result and steps. Issues are public. Omit names, account details, session logs and private screenshots.

## Privacy

Jian Wang · Android candidate 1.0.1 · Reviewed 1 January 2027

Focus Timer stores session history, remaining time, timer settings and notification state in the app's private storage. It uses these records to restore your timer, show history and update the home screen widget. No sign-in is required. This build has no advertising or analytics service and does not send your session history to the developer. Alerts and widget content can be visible to people who can see your screen.

Records stay on the device until removed. To erase the local records, use Android Settings → Apps → Focus Timer → Storage → Clear storage. This also resets your settings. Android backup and device transfer are enabled. Depending on your system settings, Android can back up and restore app data. Manage backups in your device's backup settings. [Android backup guidance](https://developer.android.com/identity/data/autobackup)

## 使い方とサポート

**アプリを閉じるとどうなりますか。** 計測中は、アプリを閉じている間も時間が進みます。残り時間を固定するには一時停止してください。終了予定時刻を過ぎてからアプリを開くと、次の区間は開始操作を待ちます。

**通知が届かない場合はどうすればよいですか。** Android の設定で「アプリ」→「集中タイマー」→「通知」を確認してください。通知を許可しなくても計測できます。省電力設定、強制終了、端末の再起動によって通知が遅れたり届かなかったりする場合があります。ウィジェットの表示が遅い場合はアプリを開いて確認してください。

**不具合の連絡先**　[GitHub の報告フォーム](https://github.com/wjdartmouth/mobile-dev-portfolio/issues/new)に Android とアプリのバージョン、期待した結果、再現手順を記入してください。投稿は公開されます。氏名、アカウント情報、計測記録、個人情報を含む画像は掲載しないでください。

## プライバシー

Jian Wang · Android 版 1.0.1 候補 · 2027 年 1 月 1 日確認

計測の復元、履歴表示、ウィジェットの更新のため、計測履歴、残り時間、設定、通知状態をアプリ専用の領域に保存します。ログインは不要です。広告やアクセス解析のサービスを使用せず、計測履歴を開発者に送信しません。通知やウィジェットの内容は、画面を見られる人にも表示される場合があります。

記録は削除するまで端末に残ります。端末内の記録を消去する場合は、Android の設定から「アプリ」→「集中タイマー」→「ストレージ」→「ストレージを消去」を選択します。設定も初期化されます。Android のバックアップと端末間の移行が有効なため、端末の設定によってはデータがバックアップから復元されることがあります。バックアップの管理は端末の設定で行ってください。
