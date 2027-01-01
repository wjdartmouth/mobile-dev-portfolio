# Run one app · アプリの起動

[English overview](../README.md) · [日本語トップ](../README.ja.md) · [Demos / 動画](demos/README.md)

Start with Focus Timer. It works offline and uses no account. Clone the repository, then run each platform block from its root. Each app folder is a standalone project.

まずはアカウント不要でオフラインでも動く Focus Timer をお試しください。各アプリは独立したプロジェクトです。クローン後、各 OS の手順はリポジトリのルートから実行します。

```bash
git clone https://github.com/wjdartmouth/mobile-dev-portfolio.git
cd mobile-dev-portfolio
```

When reviewing an open pull request, switch to its branch after cloning. For [PR #17](https://github.com/wjdartmouth/mobile-dev-portfolio/pull/17), run `git switch phase-4/release-candidate`. After merge, use `main`.

レビュー中はクローン後に対象のブランチへ切り替えます。PR #17 では `git switch phase-4/release-candidate` を実行します。マージ後は `main` を使います。

## Android

Use JDK 17 and Android SDK Platform Tools. Focus Timer needs SDK platform 36 and Build Tools 35.0.0. For the other four apps install SDK platform 34 and Build Tools 34.0.0. Set `ANDROID_HOME`, put `adb` on PATH and start one API 34 emulator. The minimum app API is 26. Allow network access for Gradle dependencies on the first build. The wrapper supplies Gradle.

JDK 17 と Android SDK Platform Tools を用意します。Focus Timer には Platform 36 と Build Tools 35.0.0、ほかの 4 本には Platform 34 と Build Tools 34.0.0 が必要です。`ANDROID_HOME` と `adb` の PATH を設定します。API 34 のエミュレーターを1台起動してください。アプリは API 26 以上に対応しています。初回ビルドでは依存関係を取得するため通信が必要です。

```bash
java -version
adb devices
app=FocusTimer
(cd "Android/$app" && ./gradlew :app:assembleDebug)
adb install -r "Android/$app/app/build/outputs/apk/debug/app-debug.apk"
adb shell am start -W -n "com.jianwang.portfolio.$(echo "$app" | tr A-Z a-z)/.MainActivity"
```

Alternatively, open `Android/FocusTimer` in Android Studio with Android Gradle Plugin 8.10.1 support and press Run. If more than one device is connected, set `ANDROID_SERIAL` before installing. You can decline notification access and still try the timer.

Android Studio（Android Gradle Plugin 8.10.1 対応版）で `Android/FocusTimer` を開き、Run を押しても起動できます。端末が複数ある場合は `ANDROID_SERIAL` を設定してください。通知を許可しなくてもタイマーを試せます。

## iOS

On a Mac with Xcode 16 or newer, install an iOS 17+ simulator runtime and XcodeGen 2.42 or later in the 2.x series. CI uses macOS 15 and prefers Xcode 16.4. The following unsigned simulator build uses the repository's empty entitlements file. You can run it without an Apple Developer team.

Mac に Xcode 16 以上、iOS 17 以上のシミュレーター、XcodeGen 2.42 以上（2.x 系）を用意します。CI は macOS 15 と Xcode 16.4 を優先しています。以下はシミュレーター用の未署名ビルドで、Apple Developer のチーム設定は不要です。

```bash
brew install xcodegen
app=FocusTimer
(cd "Apps/$app" && xcodegen generate)
udid=$(xcrun simctl list devices available -j | python3 .github/scripts/select-iphone-simulator.py)
xcrun simctl bootstatus "$udid" -b
open -a Simulator
out="$PWD/DerivedData/$app"
xcodebuild build -project "Apps/$app/$app.xcodeproj" -scheme "$app" \
  -configuration Debug -destination "platform=iOS Simulator,id=$udid" \
  -derivedDataPath "$out" CODE_SIGNING_ALLOWED=NO CODE_SIGNING_REQUIRED=NO \
  CODE_SIGN_IDENTITY="" CODE_SIGN_ENTITLEMENTS="$PWD/.github/scripts/empty.entitlements"
xcrun simctl install "$udid" "$out/Build/Products/Debug-iphonesimulator/$app.app"
xcrun simctl launch "$udid" "com.jianwang.portfolio.$(echo "$app" | tr A-Z a-z)"
```

For physical devices, open the generated project and configure signing. App Groups, Live Activities and private CloudKit need the appropriate capabilities. The default Android build keeps Firebase off. [Cloud setup and isolation](sync-notes-sync.md)

実機では生成したプロジェクトを開き、署名を設定します。App Groups、ライブアクティビティ、CloudKit にはそれぞれの権限が必要です。Android の通常ビルドでは Firebase は無効です。

## Try a flow · 操作例

Change `app` in the commands above. 上のコマンドで `app` の値を変更してください。

### Focus Timer

`app=FocusTimer` · [iOS](../Apps/FocusTimer/) · [Android](../Android/FocusTimer/) · [Demo](demos/README.md#focus-timer)

Start a session, leave the app for a minute and return. Pause and reopen. Running time advances while away. Paused time stays fixed.

計測を開始し、1分後に戻ると残り時間が減っています。一時停止して再起動すると、その時刻から再開できます。

### Sync Notes

`app=SyncNotes` · [iOS](../Apps/SyncNotes/) · [Android](../Android/SyncNotes/) · [Demo](demos/README.md#sync-notes)

Save a note, close the app and reopen it. The conflict recording uses a separate test harness with two local databases. Two ordinary offline installations cannot exchange edits.

メモを保存し、再起動して読み直します。競合の動画ではテスト専用の模擬サーバーが2つのデータベースをつないでいます。通常のローカルモードでは端末間の同期は行いません。

### Pulse Weather

`app=PulseWeather` · [iOS](../Apps/PulseWeather/) · [Android](../Android/PulseWeather/) · [Demo](demos/README.md#pulse-weather)

Search for Osaka while connected and select it. Disconnect, refresh, then reconnect and retry. Live readings vary. The demo fixes the temperatures to make the test repeatable.

オンラインで大阪を検索して選択します。通信を切って更新し、接続を戻して再試行します。動画では挙動を比較できるようにテスト用の気温を使っています。

### Ledger Lite

`app=LedgerLite` · [iOS](../Apps/LedgerLite/) · [Android](../Android/LedgerLite/)

Save USD 1.15 and JPY 115. Check each total separately. 米ドルで 1.15、円で 115 を登録し、通貨ごとに合計を確認します。

### Spot Journal

`app=SpotJournal` · [iOS](../Apps/SpotJournal/) · [Android](../Android/SpotJournal/)

Deny location, enter a title, save and reopen. Use a sample photo if available. 位置情報を許可せず、タイトルを入力して保存します。サンプル写真があれば添付し、再度開いて確認します。

## Prepared-machine timings · 起動までの時間

These observations predate the Focus Timer SDK 36 upgrade. The 15-minute target assumes an installed SDK, available runtime and working dependency access. These are individual observations. CI checks out a clean tree and may restore dependency caches.

| Check | Observed interval | Boundary |
| --- | --- | --- |
| Android, fresh GitHub clone of `4b0754e` | 54 s | Clone through APK on Linux with Temurin 17 and a populated Gradle cache. No emulator in this measurement. |
| [Android API 34](https://github.com/wjdartmouth/mobile-dev-portfolio/actions/runs/53054061000/job/164283069244) | 4 min 18 s | Checkout step at 23:15:50 UTC through the 25:00 clock at 23:20:08. Includes emulator setup and two other builds. Focus Timer build through visible clock took 39.5 s with permissions pre-granted. |
| [iOS simulator](https://github.com/wjdartmouth/mobile-dev-portfolio/actions/runs/52957320996/job/163961392139) | 7 min 26 s | Checkout at 11:40:49 UTC through the first passing UI test at 11:48:15. Includes project generation, build and two launches via XCTest with the notification prompt skipped. |

The iOS observation uses the CI test scheme. The interactive Simulator install commands above were not separately timed. No measurement includes downloading Xcode or a system image.

以下の計測は Focus Timer の SDK 36 移行前のものです。SDK とランタイムを導入済みの環境では、両方の CI で 15 分以内に起動を確認しました。Android の 54 秒は APK 作成までです。iOS は UI テスト経由の結果で、手動インストールの所要時間は未計測です。初回の開発環境の構築時間は含みません。
