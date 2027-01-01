#!/usr/bin/env python3
"""Offline checks for the staged or checked-out interview packet. Python 3.10+."""
import argparse
from hashlib import sha256
from pathlib import Path
import re
import struct
import subprocess
from urllib.parse import unquote, urlsplit

from release_checks import check_localizations, check_media

ROOT = Path(__file__).resolve().parents[1]
GALLERY = ROOT / "docs/screenshots"
APPS = {
    "FocusTimer": "focus-timer", "LedgerLite": "ledger-lite",
    "SpotJournal": "spot-journal", "PulseWeather": "pulse-weather",
    "SyncNotes": "sync-notes",
}


def check_links(files):
    # The portfolio uses inline Markdown links and HTML thumbnails.
    anchors = {}
    for path in files:
        if path.suffix == ".md":
            headings = re.findall(r"^#+ +(.+)$", path.read_text(), re.MULTILINE)
            anchors[path] = {re.sub(r"[^\w -]", "", h.lower()).replace(" ", "-") for h in headings}

    targets = set(files)
    for path in files:
        targets.update(path.parents)
    count = 0
    for path in anchors:
        for link in re.findall(r'(?:\]\(|(?:src|href)=")([^" )\n]+)', path.read_text()):
            url = urlsplit(link)
            if url.scheme or url.netloc:
                continue
            dest = (path.parent / unquote(url.path)).resolve() if url.path else path
            if dest not in targets or not dest.exists():
                raise ValueError(f"{path.relative_to(ROOT)} references missing or untracked {link}")
            if url.fragment and dest in anchors and unquote(url.fragment) not in anchors[dest]:
                raise ValueError(f"{path.relative_to(ROOT)} references missing heading {link}")
            count += 1
    print(f"{count} relative links and image references resolved")


def check_gallery(folder_root, manifest, files=None):
    rows = {}
    for line in manifest.read_text().splitlines():
        if line.startswith("| ") and not line.startswith(("| App |", "| ---")):
            name, status, size, digest = (field.strip(" `") for field in line.strip("|").split("|"))
            if name in rows or status != "ok":
                raise ValueError(f"Duplicate or failed iOS capture for {name}")
            rows[name] = size, digest
    if rows.keys() != APPS.keys():
        raise ValueError(f"Expected all five iOS apps, found {list(rows)}")

    modes = ["ios"]
    if files is not None:
        modes.extend(["android-en", "android-en-font-1.3", "android-ja-light", "android-ja-dark"])
    for app, folder in APPS.items():
        for mode in modes:
            path = folder_root / folder / f"{mode}.png"
            if files is not None and path not in files:
                raise ValueError(f"Untracked or missing {path}")
            data = path.read_bytes()
            if not data.startswith(b"\x89PNG\r\n\x1a\n") or data[12:16] != b"IHDR":
                raise ValueError(f"Invalid PNG header in {path}")
            width, height = struct.unpack(">II", data[16:24])
            if mode == "ios":
                if rows[app] != (f"{width}x{height}", sha256(data).hexdigest()):
                    raise ValueError(f"{app} differs from the iOS workflow manifest")
            elif (width, height) != (1080, 2400):
                raise ValueError(f"Unexpected emulator dimensions for {path}")
    print(f"Five iOS hashes and {len(modes) * len(APPS)} screenshot dimensions verified")


if __name__ == "__main__":
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("--ios-capture", type=Path, help="Check a fresh iOS workflow output directory")
    capture = parser.parse_args().ios_capture
    if capture:
        check_gallery(capture, capture / "manifest.md")
        raise SystemExit(0)
    paths = subprocess.check_output(["git", "ls-files", "-z"], cwd=ROOT).decode().split("\0")
    tracked = {ROOT / p for p in paths if p}
    check_links(tracked)
    manifest = GALLERY / "ios-manifest.md"
    if manifest not in tracked:
        raise ValueError("Missing iOS capture manifest")
    check_gallery(GALLERY, manifest, tracked)
    check_media(ROOT / "docs", APPS.values(), tracked)
    check_localizations(ROOT, APPS, tracked)
