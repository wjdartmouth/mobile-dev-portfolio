"""Exercise a bundletool Release APK on a disposable Android 16 emulator."""
import re
import struct
import subprocess
from pathlib import Path
import time
import xml.etree.ElementTree as ET

from capture import OUT, adb, launch, shell, timer_screen, visible_tree

PACKAGE = "com.jianwang.portfolio.focustimer"
BUILD = Path("Android/FocusTimer/app/build")
PREVIOUS = BUILD / "bundle-verification/previous.apk"
APK = BUILD / "bundle-verification/universal.apk"
NOTIFICATIONS = "android.permission.POST_NOTIFICATIONS"


def open_timer(locale="ja-JP"):
    shell("cmd", "locale", "set-app-locales", PACKAGE, "--locales", locale)
    for attempt in range(2):
        launch(PACKAGE)
        try:
            return timer_screen(PACKAGE) if locale == "ja-JP" else wait_node("Start")
        except AssertionError:
            # A slow system launcher may take focus during the first cold boot.
            # Retry only when the launcher or keyguard, not the app, owns focus.
            focus = next((line for line in shell("dumpsys", "window").splitlines()
                          if "mCurrentFocus=" in line), "")
            print("Window focus", focus)
            if attempt or not any(pkg in focus for pkg in ("nexuslauncher", "launcher3", "NotificationShade")):
                raise
            shell("wm", "dismiss-keyguard")


def pause_timer(start):
    shell("input", "tap", *start)
    time.sleep(3)
    pause, running = timer_screen(PACKAGE, "一時停止")
    assert "24:" in running, running
    shell("input", "tap", *pause)
    _, paused = timer_screen(PACKAGE)
    assert "24:" in paused, paused
    return paused


def wait_node(label):
    for _ in range(6):
        tree = visible_tree(PACKAGE)
        for node in tree.iter("node"):
            if node.get("package") == PACKAGE and label in (node.get("text"), node.get("content-desc")):
                return node
        time.sleep(1)
    raise AssertionError(f"Missing {label}")


def bounds(label):
    return tuple(map(int, re.findall(r"\d+", wait_node(label).get("bounds"))))


def center(label):
    x1, y1, x2, y2 = bounds(label)
    return str((x1 + x2) // 2), str((y1 + y2) // 2)


def tap(label):
    shell("input", "tap", *center(label))


def screenshot(locale, screen):
    dest = BUILD / "play-review/play" / locale / "screenshots"
    dest.mkdir(parents=True, exist_ok=True)
    data = subprocess.check_output(["adb", "exec-out", "screencap", "-p"], timeout=20)
    assert data.startswith(b"\x89PNG\r\n\x1a\n")
    dimensions = struct.unpack(">II", data[16:24])
    assert dimensions == (1080, 1920), dimensions
    (dest / f"{screen}.png").write_bytes(data)


def check_history(locale):
    english = locale == "en-US"
    tap("History" if english else "履歴")
    wait_node("Focus sessions (recent)" if english else "集中セッション（最近）")
    duration = "5m" if english else "5分"
    wait_node(duration)
    tree = visible_tree(PACKAGE)
    assert sum(node.get("text") == duration for node in tree.iter("node")) == 1
    screenshot(locale, "history")


def check_completion():
    # Set the shortest supported interval through the real settings UI.
    tap("タイマーをリセット")
    tap("設定")
    # Compose expands the accessibility bounds beyond the tappable track.
    # The label and actual track share a left inset. Tap inside the first
    # tick instead of relying on the last move event of an emulator swipe.
    left = bounds("集中（分）")[0]
    _, y = center("集中（分）、25")
    shell("input", "tap", str(left + 4), y)
    wait_node("集中（分）、5")
    screenshot("ja-JP", "settings")
    tap("タイマー")
    start, clock = timer_screen(PACKAGE)
    assert clock.endswith("05:00"), clock
    shell("input", "tap", *start)
    started = time.monotonic()
    time.sleep(2)
    _, clock = timer_screen(PACKAGE, "一時停止")
    assert "04:" in clock, clock
    screenshot("ja-JP", "running")
    # Wait for a real expiry with notifications denied. Do not change device time.
    time.sleep(max(0, started + 302 - time.monotonic()))
    wait_node("小休憩")
    check_history("ja-JP")
    shell("am", "force-stop", PACKAGE)
    open_timer("en-US")
    check_history("en-US")
    tap("Settings")
    wait_node("Focus (minutes), 5")
    screenshot("en-US", "settings")
    tap("Timer")
    tap("Skip phase")
    wait_node("Focus")
    wait_node("1 focus session today")
    tap("Start")
    wait_node("Pause")
    screenshot("en-US", "running")
    assert NOTIFICATIONS + ": granted=false" in shell("dumpsys", "package", PACKAGE)
    print("PASSED: one five-minute focus session persisted across relaunch with notifications denied")


def check_install():
    shell("input", "keyevent", "KEYCODE_WAKEUP")
    shell("settings", "put", "system", "screen_off_timeout", "1800000")
    shell("wm", "dismiss-keyguard")
    shell("input", "keyevent", "KEYCODE_HOME")
    time.sleep(15)
    shell("wm", "dismiss-keyguard")
    assert not shell("pm", "list", "packages", PACKAGE), "Requires a clean AVD"
    adb("install", "-g", str(PREVIOUS))
    start, clock = open_timer()
    assert clock.endswith("25:00")
    saved = pause_timer(start)
    shell("am", "force-stop", PACKAGE)
    adb("install", "-r", str(APK))
    installed = shell("dumpsys", "package", PACKAGE)
    manifest = ET.parse(BUILD / "play-review/manifest.xml").getroot()
    code = manifest.attrib["{http://schemas.android.com/apk/res/android}versionCode"]
    assert "DEBUGGABLE" not in installed and f"versionCode={code} " in installed
    _, restored = open_timer()
    assert saved == restored, (saved, restored)
    print("UPGRADE preserved paused time", restored)

    adb("uninstall", PACKAGE)
    adb("install", str(APK))
    # Simulate a prior denial without automating the system prompt.
    shell("pm", "set-permission-flags", PACKAGE, NOTIFICATIONS, "user-set", "user-fixed")
    start, clock = open_timer()
    assert clock.endswith("25:00"), clock
    paused = pause_timer(start)
    assert NOTIFICATIONS + ": granted=false" in shell("dumpsys", "package", PACKAGE)
    print("FRESH INSTALL with notifications denied", clock, "->", paused)
    check_completion()


if __name__ == "__main__":
    assert shell("getprop", "ro.kernel.qemu") == "1", "Use a disposable emulator"
    assert shell("getprop", "ro.build.version.sdk") == "36"
    try:
        check_install()
    except Exception:
        (OUT / "window.png").write_bytes(subprocess.check_output(["adb", "exec-out", "screencap", "-p"]))
        (OUT / "crash.txt").write_text(adb("logcat", "-b", "crash", "-d"))
        adb("pull", "/sdcard/window.xml", str(OUT / "window.xml"))
        raise
