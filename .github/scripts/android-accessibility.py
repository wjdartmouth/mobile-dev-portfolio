"""Check accessible controls on a disposable API 34 emulator with synthetic data."""
import re
import subprocess
import time
import xml.etree.ElementTree as ET
from pathlib import Path


def adb(*args):
    return subprocess.check_output(["adb", *args], text=True).strip()


def shell(*args):
    return adb("shell", *args)


def wait_for_launcher(tree):
    # The Pixel launcher can stall during bulk APK installation on hosted
    # emulators. Never dismiss an ANR from the app under test.
    title = tree.find(".//node[@package='android'][@resource-id='android:id/alertTitle']")
    if title is None or title.get("text") != "Pixel Launcher isn't responding":
        return False
    wait = tree.find(".//node[@package='android'][@resource-id='android:id/aerr_wait']")
    if wait is None:
        return False
    left, top, right, bottom = map(int, re.findall(r"\d+", wait.get("bounds")))
    print("::warning::Waiting for Pixel Launcher to respond")
    shell("input", "tap", str((left + right) // 2), str((top + bottom) // 2))
    return True


def check_control(package, name, density):
    # Compose may put the label on a child of the clickable node.
    for attempt in range(4):
        time.sleep(1)
        shell("uiautomator", "dump", "/sdcard/window.xml")
        tree = ET.fromstring(adb("exec-out", "cat", "/sdcard/window.xml"))
        if wait_for_launcher(tree):
            continue
        for node in tree.iter("node"):
            if node.get("package") != package or node.get("clickable") != "true":
                continue
            if not any(name in child.get("content-desc", "").split("\n") for child in node.iter()):
                continue
            x, y, right, bottom = map(int, re.findall(r"\d+", node.get("bounds")))
            size = min(right - x, bottom - y) * 160 / density
            print(f"AUDIT {package} {name} minimum dimension {size:.1f} dp", flush=True)
            if size < 47.5:
                raise AssertionError(f"{package} {name} is smaller than 48 dp")
            return
        if attempt == 1:
            shell("input", "swipe", "500", "1450", "500", "600", "400")
    raise AssertionError(f"{package} missing accessible action {name}")


if shell("getprop", "ro.kernel.qemu") != "1":
    raise RuntimeError("Use a disposable Android emulator")

apps = {"FocusTimer": "cd_start", "LedgerLite": "cd_add", "SyncNotes": "cd_new",
        "SpotJournal": "cd_new_entry", "PulseWeather": "cd_refresh"}
for app in apps:
    adb("install", "-r", "-g", f"Android/{app}/app/build/outputs/apk/debug/app-debug.apk")

for locale, resources, night, font, density in [
    ("en-US", "values", "no", "1.0", "reset"),
    ("ja-JP", "values-ja", "yes", "2.0", "480"),
]:
    shell("cmd", "uimode", "night", night)
    shell("settings", "put", "system", "font_scale", font)
    shell("wm", "density", density)
    dpi = int(shell("wm", "density").split()[-1])
    print(locale, shell("cmd", "uimode", "night"), shell("settings", "get", "system", "font_scale"), dpi)
    for app, key in apps.items():
        package = "com.jianwang.portfolio." + app.lower()
        strings = ET.parse(f"Android/{app}/app/src/main/res/{resources}/strings.xml")
        name = strings.find(f"./string[@name='{key}']").text
        shell("cmd", "locale", "set-app-locales", package, "--locales", locale)
        shell("am", "start", "-W", "-S", "-n", package + "/.MainActivity")
        try:
            check_control(package, name, dpi)
        except Exception:
            path = Path("device-failures", f"{app}-{locale}")
            path.with_suffix(".png").write_bytes(subprocess.check_output(["adb", "exec-out", "screencap", "-p"]))
            adb("pull", "/sdcard/window.xml", str(path.with_suffix(".xml")))
            raise


def talkback_probe():
    # UI Automator dumps suppress accessibility services, so use a separate
    # instrumentation connection that explicitly keeps TalkBack active.
    package = "com.google.android.marvin.talkback"
    if not shell("pm", "list", "packages", package):
        print("::warning::TalkBack is absent on this image")
        return
    enabled = shell("settings", "get", "secure", "enabled_accessibility_services")
    if enabled not in ("null", ""):
        print("::warning::Skipping TalkBack probe because another service is configured")
        return
    service = package + "/com.google.android.marvin.talkback.TalkBackService"
    shell("pm", "grant", package, "android.permission.POST_NOTIFICATIONS")
    adb("install", "-r", "Android/FocusTimer/app/build/outputs/apk/androidTest/debug/app-debug-androidTest.apk")
    try:
        shell("settings", "put", "secure", "enabled_accessibility_services", service)
        shell("settings", "put", "secure", "accessibility_enabled", "1")
        time.sleep(6)
        state = shell("dumpsys", "accessibility")
        if "touchExplorationEnabled=true" not in state:
            print("::warning::Touch exploration unavailable. No gestures verified.")
            return
        prefix = "com.jianwang.portfolio.focustimer"
        adb("logcat", "-c")
        result = shell("am", "instrument", "-w", "-e", "class", prefix + ".TalkBackProbe",
                       "-e", "portfolioProbe", "true", prefix + ".test/androidx.test.runner.AndroidJUnitRunner")
        print(result)
        print(adb("logcat", "-d", "-s", "PortfolioProbe:I"))
        if "OK (1 test)" not in result:
            print("::warning::TalkBack probe did not complete")
    finally:
        shell("settings", "delete", "secure", "enabled_accessibility_services")
        shell("settings", "put", "secure", "accessibility_enabled", "0")


talkback_probe()
