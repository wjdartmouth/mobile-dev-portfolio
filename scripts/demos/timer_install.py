"""Check a signed-with-debug-key upgrade and a clean install on a fresh AVD."""
import os
import subprocess
from pathlib import Path
import time

from capture import OUT, adb, launch, shell, timer_screen

PACKAGE = "com.jianwang.portfolio.focustimer"
APK = Path("Android/FocusTimer/app/build/outputs/apk/debug/app-debug.apk")
NOTIFICATIONS = "android.permission.POST_NOTIFICATIONS"


def open_timer():
    shell("cmd", "locale", "set-app-locales", PACKAGE, "--locales", "ja-JP")
    for attempt in range(2):
        launch(PACKAGE)
        try:
            return timer_screen(PACKAGE)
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


def check_install():
    shell("input", "keyevent", "KEYCODE_WAKEUP")
    shell("wm", "dismiss-keyguard")
    shell("input", "keyevent", "KEYCODE_HOME")
    time.sleep(15)
    shell("wm", "dismiss-keyguard")
    assert not shell("pm", "list", "packages", PACKAGE), "Requires a clean AVD"
    adb("install", "-g", str(Path(os.environ["RUNNER_TEMP"]) / "previous" / APK))
    start, clock = open_timer()
    assert clock.endswith("25:00")
    saved = pause_timer(start)
    shell("am", "force-stop", PACKAGE)
    adb("install", "-r", str(APK))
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
