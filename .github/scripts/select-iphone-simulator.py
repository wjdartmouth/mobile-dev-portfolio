#!/usr/bin/env python3
"""Pick a recent available iPhone simulator from simctl JSON.

Reads `xcrun simctl list devices available -j` on stdin.
Prints the chosen UDID on stdout and a one-line description on stderr.
When GITHUB_OUTPUT is set, also appends name, udid, and runtime for Actions.
PREFERRED_IOS_RUNTIME optionally prefers a major.minor version, e.g. 18.5.
Exits 1 when no iPhone simulator is available.
"""

from __future__ import annotations

import json
import os
import re
import sys


def runtime_version(runtime_id: str) -> tuple[int, int] | None:
    match = re.search(r"iOS-(\d+)-(\d+)", runtime_id)
    if not match:
        match = re.search(r"iOS (\d+)\.(\d+)", runtime_id)
    if not match:
        return None
    return int(match.group(1)), int(match.group(2))


def iphone_rank(name: str) -> tuple[int, int] | None:
    """Return (generation, variant) for an iPhone name, or None for other devices.

    Higher sorts later and wins. Variant order on the same generation:
    Pro Max, Pro, Plus, plain, Air / other, *e, SE.
    iPhone Air has no number; treat it as a 17-class phone so it beats
    iPhone 16 and loses to a numbered iPhone 17.
    """
    if "iPhone" not in name:
        return None

    numbered = re.search(r"iPhone\s+(\d+)", name)
    generation = int(numbered.group(1)) if numbered else 0

    if re.search(r"iPhone\s+\d+e\b", name):
        return generation, 0
    if "Pro Max" in name:
        return generation, 5
    if "Pro" in name:
        return generation, 4
    if "Plus" in name:
        return generation, 3
    if "SE" in name:
        return 0, -1
    if "Air" in name and generation == 0:
        return 17, 1
    if numbered:
        return generation, 2
    return generation, 1


def select_iphone(payload: dict, preferred: str | None = None) -> dict | None:
    candidates: list[tuple] = []
    for runtime_id, devices in payload.get("devices", {}).items():
        version = runtime_version(runtime_id)
        if version is None:
            continue
        for device in devices:
            if not device.get("isAvailable", True):
                continue
            name = device.get("name") or ""
            rank = iphone_rank(name)
            udid = device.get("udid") or ""
            if rank is None or not udid:
                continue
            candidates.append((version, rank, name, udid))
    if not candidates:
        return None
    # Prefer a matching SDK only among usable iPhones. Keep the existing
    # newest-runtime fallback when a runner drops the matching devices.
    wanted = runtime_version(f"iOS {preferred}") if preferred else None
    version, _rank, name, udid = max(candidates, key=lambda item: (item[0] == wanted, item))
    major, minor = version
    return {
        "name": name,
        "udid": udid,
        "runtime": f"iOS {major}.{minor}",
    }


def main() -> int:
    try:
        payload = json.load(sys.stdin)
    except json.JSONDecodeError as exc:
        print(f"Could not parse simctl JSON: {exc}", file=sys.stderr)
        print(
            "No available iPhone simulator. "
            "`xcrun simctl list devices available -j` did not return JSON.",
            file=sys.stderr,
        )
        return 1

    chosen = select_iphone(payload, os.environ.get("PREFERRED_IOS_RUNTIME"))
    if chosen is None:
        print(
            "No available iPhone simulator. "
            "`xcrun simctl list devices available` listed no iPhone device. "
            "Install an iOS Simulator runtime, or select an Xcode that has one.",
            file=sys.stderr,
        )
        return 1

    message = (
        f"Selected simulator: {chosen['name']} ({chosen['runtime']}) "
        f"id={chosen['udid']}"
    )
    print(message, file=sys.stderr)

    output_path = os.environ.get("GITHUB_OUTPUT")
    if output_path:
        with open(output_path, "a", encoding="utf-8") as handle:
            handle.write(f"name={chosen['name']}\n")
            handle.write(f"udid={chosen['udid']}\n")
            handle.write(f"runtime={chosen['runtime']}\n")

    print(chosen["udid"])
    return 0


if __name__ == "__main__":
    sys.exit(main())
