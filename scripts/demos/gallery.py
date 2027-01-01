"""Capture the five Japanese launch screens and measure two seeded lists."""
from capture import shell, install, launch, visible_tree, focus, demo, OUT
import re
import subprocess
import time
import xml.etree.ElementTree as ET


def capture(app, package, appearance, locale):
    shell("am", "force-stop", package)
    shell("cmd", "locale", "set-app-locales", package, "--locales", locale)
    launch(package)
    time.sleep(4)
    tree = visible_tree(package)
    keys = {"FocusTimer": "cd_start", "LedgerLite": "cd_add", "SyncNotes": "cd_new",
            "SpotJournal": "cd_new_entry", "PulseWeather": "cd_refresh"}
    values = "values-ja" if locale == "ja-JP" else "values"
    strings = ET.parse(f"Android/{app}/app/src/main/res/{values}/strings.xml")
    expected = strings.find(f"./string[@name='{keys[app]}']").text
    assert any(expected in n.get("content-desc", "").split("\n") for n in tree.iter()), (app, expected)
    data = subprocess.check_output(["adb", "exec-out", "screencap", "-p"])
    assert data.startswith(bytes.fromhex("89504e47"))
    (OUT / f"{app}-{appearance}.png").write_bytes(data)


def scroll(app, package):
    def rows():
        tree = visible_tree(package)
        return [(n.get("text"), n.get("bounds")) for n in tree.iter("node")
                if n.get("text") and n.get("package") == package]

    # One upward swipe per sample. Keep both endpoints in the list and
    # check the displayed rows, so an idle window never counts as smooth.
    samples = []
    for attempt in range(9):
        before = rows()
        shell("dumpsys", "gfxinfo", package, "reset")
        shell("input", "swipe", "475", "1850", "475", "1000", "700")
        time.sleep(2)
        output = shell("dumpsys", "gfxinfo", package)
        (OUT / f"{app}-attempt-{attempt}.txt").write_text(output)
        frames = re.search(r"Total frames rendered: (\d+)", output)
        slow = re.search(r"Janky frames: (\d+)", output)
        assert frames and slow, output[:500]
        moved = before != rows()
        if not moved or int(frames[1]) == 0:
            print("INVALID", app, attempt, "moved", moved, "total", frames[1])
            continue
        print("SCROLL", app, len(samples), "janky", slow[1], "total", frames[1], flush=True)
        samples.append((int(slow[1]), int(frames[1]), output))
        if len(samples) == 6:
            return samples[1:]  # Discard the warm-up.
    raise AssertionError(f"{app} yielded only {len(samples)} valid swipes")


if __name__ == "__main__":
    assert shell("getprop", "ro.kernel.qemu") == "1", "Use a disposable emulator"
    shell("svc", "wifi", "disable")
    shell("svc", "data", "disable")
    shell("settings", "put", "system", "show_touches", "1")
    # Record the cold process restart before package installation churn.
    focus()
    shell("pm", "clear", "com.jianwang.portfolio.focustimer")
    demo("SyncNotes", "NoteConflictDemo")
    demo("PulseWeather", "WeatherDemo")
    shell("settings", "put", "system", "show_touches", "0")
    install("FocusTimer")
    for app, seed in [("LedgerLite", "LedgerSeed"), ("SpotJournal", "JournalSeed")]:
        package = install(app, test=True)
        result = shell("am", "instrument", "-w", "-e", "class", f"{package}.{seed}",
                       f"{package}.test/androidx.test.runner.AndroidJUnitRunner")
        assert "OK (1 test)" in result, result

    for appearance, locale, mode, scale in [
        ("en", "en-US", "no", "1.0"),
        ("en-font-1.3", "en-US", "no", "1.3"),
        ("light", "ja-JP", "no", "1.0"),
        ("dark", "ja-JP", "yes", "1.0"),
    ]:
        shell("settings", "put", "system", "font_scale", scale)
        shell("cmd", "uimode", "night", mode)
        for app in ("FocusTimer", "SyncNotes", "PulseWeather", "SpotJournal", "LedgerLite"):
            package = "com.jianwang.portfolio." + app.lower()
            capture(app, package, appearance, locale)
    for app in ("LedgerLite", "SpotJournal"):
        package = "com.jianwang.portfolio." + app.lower()
        launch(package)
        visible_tree(package)
        scroll(app, package)
