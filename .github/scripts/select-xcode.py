#!/usr/bin/env python3
"""Print the Xcode.app to use for iOS CI.

Prefer /Applications/Xcode_16.4.app (the macos-15 image default as of late 2026).
Otherwise the newest Xcode 16.x, otherwise the newest Xcode 16 or newer.
Prints the bundle path on stdout. Exits 1 when nothing qualifies.
"""

from __future__ import annotations

import plistlib
import sys
from pathlib import Path


def version_of(app: Path) -> tuple[tuple[int, ...], str] | None:
    plist_path = app / "Contents" / "Info.plist"
    if not plist_path.exists():
        return None
    with plist_path.open("rb") as handle:
        info = plistlib.load(handle)
    version = str(info.get("CFBundleShortVersionString", "0"))
    parts: list[int] = []
    for piece in version.split("."):
        parts.append(int(piece) if piece.isdigit() else 0)
    return tuple(parts), version


def select_xcode(applications: Path = Path("/Applications")) -> Path | None:
    preferred = applications / "Xcode_16.4.app"
    if preferred.is_dir():
        return preferred

    found: list[tuple[tuple[int, ...], Path]] = []
    for app in sorted(applications.glob("Xcode*.app")):
        parsed = version_of(app)
        if parsed is None:
            continue
        parts, version = parsed
        print(f"found {app.name} {version}", file=sys.stderr)
        found.append((parts, app))

    xcode16 = [item for item in found if item[0][:1] == (16,)]
    if xcode16:
        xcode16.sort(key=lambda item: item[0])
        return xcode16[-1][1]

    newer = [item for item in found if item[0] and item[0][0] >= 16]
    if newer:
        newer.sort(key=lambda item: item[0])
        return newer[-1][1]
    return None


def main() -> int:
    chosen = select_xcode()
    if chosen is None:
        print("No Xcode 16 or newer under /Applications.", file=sys.stderr)
        return 1
    print(chosen)
    return 0


if __name__ == "__main__":
    sys.exit(main())
