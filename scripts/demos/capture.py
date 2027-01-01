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
    video = OUT / f"{name}.mp4"
    assert len(list(folder.glob("*.png"))) >= 8 or (video.exists() and video.stat().st_size > 10000)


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


def wait_for_launcher(tree):
    # The Pixel launcher can stall during bulk APK installation on hosted
    # emulators. Never dismiss an ANR from the app under test.
    title = tree.find(".//node[@package='android'][@resource-id='android:id/alertTitle']")
    if title is None or title.get("text") != "Pixel Launcher isn't responding":
        return False
    # Waiting can cause the same modal to return over the next input.
    action = tree.find(".//node[@package='android'][@resource-id='android:id/aerr_close']")
    if action is None:
        action = tree.find(".//node[@package='android'][@resource-id='android:id/aerr_wait']")
    if action is None:
        return False
    left, top, right, bottom = map(int, re.findall(r"\d+", action.get("bounds")))
    print("::warning::Handling stalled Pixel Launcher on disposable emulator")
    shell("input", "tap", str((left + right) // 2), str((top + bottom) // 2))
    return True


def visible_tree(package):
    path = "/sdcard/window.xml"
    for _ in range(6):
        # A null accessibility root can exit with status 0 and leave the
        # previous XML in place. Only read a confirmed new dump.
        status = shell("uiautomator", "dump", path)
        if not status.endswith(f"dumped to: {path}"):
            xml = status or "UI Automator did not report a dump"
            print(xml)
            time.sleep(1)
            continue
        xml = adb("exec-out", "cat", path)
        try:
            tree = ET.fromstring(xml)
        except ET.ParseError as error:
            print("Invalid UI dump", error)
            time.sleep(1)
            continue
        if wait_for_launcher(tree):
            continue
        if tree.find(f".//node[@package='{package}']") is not None:
            return tree
        time.sleep(1)
    (OUT / f"{package}.xml").write_text(xml)
    raise AssertionError(f"{package} missing from foreground")


def timer_screen(package, action="開始"):
    for _ in range(6):
        tree = visible_tree(package)
        button = tree.find(f".//node[@content-desc='{action}']")
        clock = next((n for n in tree.iter() if n.get("content-desc", "").startswith("残り時間 ")), None)
        if button is not None and clock is not None:
            left, top, right, bottom = map(int, re.findall(r"\d+", button.get("bounds")))
            return (str((left + right)//2), str((top + bottom)//2)), clock.get("content-desc")
        time.sleep(1)
    ET.ElementTree(tree).write(OUT / "timer.xml")
    raise AssertionError(f"Japanese {action} control or clock missing")


def focus():
    package = install("FocusTimer")
    old = launch(package)
    point, before = timer_screen(package)
    assert before.endswith("25:00")
    with record("FocusTimer"):
        time.sleep(3)
        shell("input", "tap", *point)
        time.sleep(4)
        _, running = timer_screen(package, "一時停止")
        assert "24:" in running, running
        shell("am", "force-stop", package)
        time.sleep(4)
        new = launch(package)
        pause, restored = timer_screen(package, "一時停止")
        assert "24:" in restored and restored < running, (running, restored)
        shell("input", "tap", *pause)
        time.sleep(2)
        _, after = timer_screen(package)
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
