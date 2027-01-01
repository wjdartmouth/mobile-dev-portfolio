"""Caption the native MP4s from run 53054061000. Re-time cuts for a new take."""
from pathlib import Path
import subprocess
import sys

FONT = "/usr/share/fonts/opentype/noto/NotoSansCJK"
FPS = 6
LEFT = 320


def label(value, y, size, color="f6f9ff", bold=False, x=LEFT):
    font = FONT + ("-Bold.ttc" if bold else "-Regular.ttc")
    return (f"drawtext=fontfile={font}:text='{value}':fontsize={size}"
            f":fontcolor=0x{color}:x={x}:y={y}")


def render(name, slug, source, accent, cuts, scenes):
    # Sample before cutting. The emulator encoder emits variable-rate frames.
    keep = "+".join(f"gte(t,{a})*lt(t,{b})" for a, b in cuts)
    filters = [f"fps={FPS}", f"select='{keep}'", f"setpts=N/{FPS}/TB",
               "tpad=stop_mode=clone:stop_duration=1.5", "scale=252:560:flags=lanczos", "setsar=1",
               "pad=888:600:20:20:0x101b30", "format=rgb24",
               label("ANDROID     /     日本語", 72, 17, accent, True),
               label(name, 114, 46, bold=True),
               label(source, 512, 19, "c6d5e7")]
    for i, (start, title, first, second) in enumerate(scenes):
        end = scenes[i + 1][0] if i + 1 < len(scenes) else 99
        show = f":enable='gte(t,{start})*lt(t,{end})'"
        filters.extend([label(f"0{i+1}   /   0{len(scenes)}", 235, 20, accent, True) + show,
                        label(title, 281, 32, bold=True) + show,
                        label(first, 357, 25, "dbe8f8") + show,
                        label(second, 402, 25, "dbe8f8") + show])
        filters.append(f"drawbox=x={LEFT+i*170}:y=202:w=158:h=5:color=0x344359:t=fill")
        filters.append(f"drawbox=x={LEFT+i*170}:y=202:w=158:h=5:color=0x{accent}:t=fill:enable='gte(t,{start})'")
    palette = "split[a][b];[a]palettegen[p];[b][p]paletteuse=dither=bayer:bayer_scale=4"
    subprocess.run(["ffmpeg", "-loglevel", "error", "-y", "-i",
                    str(Path(sys.argv[1]) / (name.replace(" ", "") + ".mp4")),
                    "-filter_complex", ",".join(filters + [palette]),
                    "-loop", "0", f"docs/demos/{slug}.gif"], check=True)


if __name__ == "__main__":
    render("Focus Timer", "focus-timer", "エミュレーター   /   プロセスの強制終了", "6ee3c2",
           [(0, 8.5), (11.75, 14), (16, 22.6)], [
               (0, "25 分の集中を開始", "計測中にアプリを強制終了します。", "残り時間はどうなるでしょうか。"),
               (7, "4 秒待って再起動", "保存した終了予定時刻を使って、", "閉じていた時間も差し引きます。"),
               (13.5, "残り 24 分 44 秒で一時停止", "一時停止後は、時間が経っても", "残り時間は変わりません。")])
    render("Sync Notes", "sync-notes", "模擬サーバー   /   2 つの Room DB ・ 画面は A", "c6adff",
           [(5.5, 21.7)], [
               (0, "第 1 版　駅前で 10 時に集合", "端末 A と B が、読書会のメモを", "共有しています。"),
               (4, "第 2 版　A は図書館に変更", "A の編集は未送信です。", "B は公園に変更し、時刻も修正。"),
               (8, "第 3 版　公園で 11 時に集合", "同期すると B の第 3 版が採用され、", "再同期しても両者の内容が一致します。")])
    render("Pulse Weather", "pulse-weather", "模擬 API   /   大阪のテスト用予報", "8ad8ff",
           [(5.25, 19.6)], [
               (0, "保存済みの予報を表示", "大阪の前回の予報は 11°C。", "最新の予報を取得します。"),
               (5, "通信に失敗しても読める", "11°C と取得時刻を残したまま、", "「再試行」をタップします。"),
               (10, "大阪の予報が 19°C に更新", "同じ地点の取得に成功すると、", "エラー表示が消えます。")])
