"""Capture the five Japanese launch screens and measure two seeded lists."""
from capture import shell, install, launch, visible_tree, focus, demo, OUT
import re
import subprocess
import time


def capture(app, package, appearance):
    shell("am", "force-stop", package)
    launch(package)
    time.sleep(4)
    visible_tree(package)
    data = subprocess.check_output(["adb", "exec-out", "screencap", "-p"])
    assert data.startswith(bytes.fromhex("89504e47"))
    (OUT / f"{app}-{appearance}.png").write_bytes(data)


def scroll(app, package):
    def swipe(direction):
        start, end = ("1650", "795") if direction == "up" else ("795", "1650")
        shell("input", "swipe", "475", start, "475", end, "400")
        time.sleep(1)

    for iteration in range(6):
        shell("dumpsys", "gfxinfo", package, "reset")
        swipe("up")
        swipe("down")
        output = shell("dumpsys", "gfxinfo", package)
        frames = re.search(r"Total frames rendered: (\d+)", output)
        slow = re.search(r"Janky frames: (\d+)", output)
        assert frames and int(frames[1]) > 0 and slow, output[:500]
        print("SCROLL", app, iteration, "janky", slow[1], "total", frames[1], flush=True)
        (OUT / f"{app}-{iteration}.txt").write_text(output)


if __name__ == "__main__":
    assert shell("getprop", "ro.kernel.qemu") == "1", "Use a disposable emulator"
    shell("svc", "wifi", "disable")
    shell("svc", "data", "disable")
    shell("settings", "put", "system", "show_touches", "1")
    demo("SyncNotes", "NoteConflictDemo")
    demo("PulseWeather", "WeatherDemo")
    shell("settings", "put", "system", "show_touches", "0")
    install("FocusTimer")
    for app, seed in [("LedgerLite", "LedgerSeed"), ("SpotJournal", "JournalSeed")]:
        package = install(app, test=True)
        result = shell("am", "instrument", "-w", "-e", "class", f"{package}.{seed}",
                       f"{package}.test/androidx.test.runner.AndroidJUnitRunner")
        assert "OK (1 test)" in result, result

    for appearance, mode in [("light", "no"), ("dark", "yes")]:
        shell("cmd", "uimode", "night", mode)
        for app in ("FocusTimer", "SyncNotes", "PulseWeather", "SpotJournal", "LedgerLite"):
            package = "com.jianwang.portfolio." + app.lower()
            capture(app, package, appearance)
    for app in ("LedgerLite", "SpotJournal"):
        package = "com.jianwang.portfolio." + app.lower()
        launch(package)
        visible_tree(package)
        scroll(app, package)

    shell("cmd", "uimode", "night", "no")
    shell("settings", "put", "system", "show_touches", "1")
    focus()
