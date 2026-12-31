# Recovery demos · 復旧のデモ

[English](../../README.md) · [日本語](../../README.ja.md) · [Run locally / 起動手順](../run.md) · [Still images / 静止画](../screenshots/README.md)

These silent clips loop. Each transcript follows the edited timeline. The Android 14 emulator uses Japanese app locales, synthetic data and no signed-in accounts. The timer runs against the system clock. The other two recordings use test doubles.

音声なしのループ動画です。各表の時刻は編集後の目安です。日本語設定の Android 14 エミュレーターで架空のデータを使いました。タイマーは端末の時計で動作します。メモと天気の通信先はテスト用です。

## Focus Timer

![Countdown before force-stop and after relaunch, paused at 24 minutes 44 seconds](focus-timer.gif)

| Time | 日本語 | English |
| --- | --- | --- |
| 0:00 | 25 分の集中を開始。計測中にアプリを強制終了します。 | Start a 25-minute session. Force-stop the running app. |
| 0:07 | 4 秒待って再起動。保存した終了予定時刻から残り時間を計算し直します。 | Wait four seconds before launching a new process. Rebuild the countdown from its saved deadline. |
| 0:14 | 残り 24 分 44 秒で一時停止すると、表示が止まります。 | Pause at 24:44. The remaining time holds. |

The [driver](../../scripts/demos/capture.py) checks the process ID changed and the clock advanced. The edit shortens the launcher and splash screen. [設計と検証](../timer-case-study.ja.md)

## Sync Notes

![Two Room databases reconcile conflicting book club plans through a simulated server](sync-notes.gif)

| Time | 日本語 | English |
| --- | --- | --- |
| 0:00 | 第 1 版は「10時・駅前」。A と B で読書会のメモを共有します。 | A and B start with revision 1. Meet at the station at ten. |
| 0:04 | A は図書館に変更し、第 2 版を未送信のまま保持。B は公園に変更し、さらに時刻を修正します。 | A has a pending edit to meet at the library. B changes the location to the park, then changes the time. |
| 0:08 | 第 3 版の「11時・公園」が採用されます。再同期しても 2 つのデータベースは一致します。 | Revision 3 wins. Both stores agree after a second sync. Open the note to check “park at eleven”. |

画面は A のみです。アプリの通常設定は端末内保存です。Only A is visible. The [test](../../scripts/demos/NoteConflictDemo.kt) connects two repositories to an in-memory server in one emulator. The app's local-mode banner reflects the normal build configuration. No Firestore or CloudKit account participates.

## Pulse Weather

![Osaka stays visible at 11 degrees through an offline error, then retry shows 19 degrees](pulse-weather.gif)

| Time | 日本語 | English |
| --- | --- | --- |
| 0:00 | 大阪の前回の予報は 11°C。最新の予報を取得します。 | Show Osaka's cached forecast of 11°C. Request a refresh. |
| 0:05 | 通信に失敗。気温と取得時刻を残したまま「再試行」をタップします。 | The request fails. Temperature and last update remain visible. Tap Retry. |
| 0:10 | 同じ地点の予報が 19°C に更新され、エラー表示が消えます。 | The same location now reads 19°C. The retry prompt disappears. |

[模擬 API / Fake service](../../scripts/demos/WeatherDemo.kt) checks Osaka's coordinates and injects one I/O failure before returning a fixed forecast. The emulator stays offline throughout.

## Recording instructions · 再収録

The [original job](https://github.com/wjdartmouth/mobile-dev-portfolio/actions/runs/53054061000/job/164283069244) recorded the three flows at `8968d8b`. To record a new take, dispatch [Portfolio recordings](../../.github/workflows/demos.yml) on GitHub Actions. Only run the harness on a fresh disposable emulator. It disables networking, grants permissions and writes test data. Changes to `scripts/demos/` on a pull request also run this check. The workflow copies instrumentation into a temporary checkout. The normal build never packages these fixtures.

Download and unpack `japanese-demos` within seven days. Review the MP4s and timestamps in the job log. Adjust cuts, cue times and timer values in [render.py](../../scripts/demos/render.py) to match the new take before running `python3 scripts/demos/render.py /path/to/unpacked` from the repo root. The script targets Linux with FFmpeg, drawtext and Noto Sans CJK. If the emulator encoder is unavailable, inspect the timestamped PNGs and repeat on an encoder-equipped emulator.

再収録には使い捨てのエミュレーターを使ってください。通信を切り、権限を付与してテストデータを書き込みます。収録ごとに時刻や残り時間が異なるため、公開前に映像と字幕を照合します。
