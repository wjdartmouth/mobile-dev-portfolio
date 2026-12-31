"""Record synthetic data on one fresh, disposable Android emulator."""
import contextlib
from pathlib import Path
import re
import subprocess
import threading
import time
import xml.etree.ElementTree as ET

OUT = Path("captures")
OUT.mkdir(exist_ok=True)


def adb(*args):
    return subprocess.check_output(["adb", *args], text=True, timeout=120).strip()


def shell(*args):
    return adb("shell", *args)


@contextlib.contextmanager
def record(name):
    # Save timestamped frames too. Some virtual GPUs don't have a video encoder.
    folder = OUT / name
    folder.mkdir(exist_ok=True)
    stop = threading.Event()

    def frames():
        start = time.monotonic()
        while not stop.is_set():
            data = subprocess.check_output(["adb", "exec-out", "screencap", "-p"], timeout=20)
            stamp = int(1000 * (time.monotonic() - start))
            if data.startswith(bytes.fromhex("89504e47")):
                (folder / f"{stamp:06}.png").write_bytes(data)
            stop.wait(0.18)

    remote = f"/sdcard/{name}.mp4"
    recorder = subprocess.Popen(["adb", "shell", "screenrecord", "--size", "720x1600",
                                 "--bit-rate", "3000000", "--time-limit", "70", remote])
    worker = threading.Thread(target=frames)
    worker.start()
    try:
        yield
    finally:
        stop.set()
        worker.join()
        if recorder.poll() is None:
            subprocess.run(["adb", "shell", "pkill", "-INT", "screenrecord"], check=False)
            recorder.wait(timeout=80)
        subprocess.run(["adb", "pull", remote, str(OUT / f"{name}.mp4")], check=False)
        print(shell("logcat", "-d", "-s", "DemoCue:I"))
    assert len(list(folder.glob("*.png"))) >= 8 or (OUT / f"{name}.mp4").stat().st_size > 10000


def install(app, test=False):
    package = "com.jianwang.portfolio." + app.lower()
    build = f"Android/{app}/app/build/outputs/apk"
    adb("install", "-r", "-g", build + "/debug/app-debug.apk")
    if test:
        adb("install", "-r", build + "/androidTest/debug/app-debug-androidTest.apk")
    shell("cmd", "locale", "set-app-locales", package, "--locales", "ja-JP")
    adb("logcat", "-c")
    return package


def launch(package):
    print(shell("am", "start", "-W", "-n", package + "/.MainActivity"))
    return shell("pidof", package)


def timer_screen():
    for _ in range(6):
        shell("uiautomator", "dump", "/sdcard/timer.xml")
        tree = ET.fromstring(adb("exec-out", "cat", "/sdcard/timer.xml"))
        button = tree.find(".//node[@content-desc='開始']")
        clock = next((n for n in tree.iter() if n.get("content-desc", "").startswith("残り時間 ")), None)
        if button is not None and clock is not None:
            left, top, right, bottom = map(int, re.findall(r"\d+", button.get("bounds")))
            return (str((left + right)//2), str((top + bottom)//2)), clock.get("content-desc")
        time.sleep(1)
    raise AssertionError("Japanese Start control or clock missing")


def focus():
    start = time.monotonic()
    subprocess.run(["./gradlew", ":app:assembleDebug"], cwd="Android/FocusTimer", check=True)
    package = install("FocusTimer")
    old = launch(package)
    point, before = timer_screen()
    print(f"FIRST_LAUNCH build through visible clock {time.monotonic()-start:.1f}s {before}", flush=True)
    assert before.endswith("25:00")
    with record("FocusTimer"):
        time.sleep(3)
        shell("input", "tap", *point)
        time.sleep(4)
        shell("am", "force-stop", package)
        time.sleep(4)
        new = launch(package)
        time.sleep(4)
        shell("input", "tap", *point)
        time.sleep(2)
        _, after = timer_screen()
        print(f"RESTORED {old} -> {new}, {before} -> {after}")
        assert old and new and old != new and "24:" in after
        assert int(after.split(":")[-1]) <= 50
        time.sleep(2)


def demo(app, name):
    package = install(app, test=True)
    with record(app):
        result = shell("am", "instrument", "-w", "-e", "class", f"{package}.{name}",
                       f"{package}.test/androidx.test.runner.AndroidJUnitRunner")
        print(result)
        assert "OK (1 test)" in result, app


if __name__ == "__main__":
    assert shell("getprop", "ro.kernel.qemu") == "1", "Use a disposable emulator"
    shell("svc", "wifi", "disable")
    shell("svc", "data", "disable")
    shell("settings", "put", "system", "show_touches", "1")
    focus()
    demo("SyncNotes", "NoteConflictDemo")
    demo("PulseWeather", "WeatherDemo")
