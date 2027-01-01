"""Validate the bundletool base manifest and native code of the unsigned AAB."""
from pathlib import Path
import subprocess
import sys
import tempfile
import xml.etree.ElementTree as ET
from zipfile import ZipFile

PACKAGE = "com.jianwang.portfolio.focustimer"
ANDROID = "{http://schemas.android.com/apk/res/android}"
VERSION = "1.0.1"
CODE = 2
PERMISSIONS = {
    "android.permission." + name for name in (
        "POST_NOTIFICATIONS", "VIBRATE", "RECEIVE_BOOT_COMPLETED", "WAKE_LOCK",
        "ACCESS_NETWORK_STATE", "FOREGROUND_SERVICE",
    )
} | {PACKAGE + ".DYNAMIC_RECEIVER_NOT_EXPORTED_PERMISSION"}


def verify_manifest(root):
    app = root.find("application")
    sdk = root.find("uses-sdk")
    if root.get("package") != PACKAGE or app is None or sdk is None:
        raise ValueError("Missing application, SDK or incorrect package")
    for node, attr, expected in [(root, "versionName", VERSION), (root, "versionCode", str(CODE)),
                                 (sdk, "minSdkVersion", "26"), (sdk, "targetSdkVersion", "36")]:
        if node.get(ANDROID + attr) != expected:
            raise ValueError(f"Expected {attr}={expected}, found {node.get(ANDROID + attr)}")
    for flag in ("debuggable", "testOnly"):
        if app.get(ANDROID + flag, "false") != "false":
            raise ValueError(f"Release cannot be {flag}")
    permissions = {node.attrib[ANDROID + "name"] for node in root if node.tag.startswith("uses-permission")}
    if permissions - PERMISSIONS:
        raise ValueError(f"Review unexpected permissions: {sorted(permissions - PERMISSIONS)}")
    if "android.permission.POST_NOTIFICATIONS" not in permissions:
        raise ValueError("Missing notification permission")
    print(f"{PACKAGE} {VERSION} ({CODE}), min 26, target 36")
    print("Permissions:", *sorted(permissions))


def check_alignment(output, name):
    loads = [int(line.split()[-1], 0) for line in output.splitlines() if line.strip().startswith("LOAD ")]
    if not loads or min(loads) < 16384:
        raise ValueError(f"Missing or misaligned ELF LOAD segments: {name}")


def verify_bundle(path):
    with ZipFile(path) as archive:
        if archive.testzip() is not None:
            raise ValueError("Corrupt AAB")
        expected = {"arm64-v8a", "x86_64"}
        checked = set()
        for name in archive.namelist():
            if name.upper().startswith("META-INF/") and name.upper().endswith((".SF", ".RSA", ".DSA", ".EC")):
                raise ValueError("Expected an unsigned AAB")
            abi = Path(name).parent.name
            if name.endswith(".so") and abi in expected:
                checked.add(abi)
                with tempfile.NamedTemporaryFile() as lib:
                    lib.write(archive.read(name))
                    lib.flush()
                    check_alignment(subprocess.check_output(["readelf", "-lW", lib.name], text=True), name)
                print("16 KiB aligned:", name)
        if expected - checked:
            raise ValueError(f"Missing expected native libraries for {sorted(expected - checked)}")


if __name__ == "__main__":
    verify_manifest(ET.parse(sys.argv[1]).getroot())
    verify_bundle(Path(sys.argv[2]))
