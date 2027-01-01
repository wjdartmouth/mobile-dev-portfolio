"""Compare two non-debug builds on the same disposable API 34 device."""
import os
from pathlib import Path
import re
from statistics import median
import time

from capture import OUT, adb, install, launch, shell, visible_tree
from gallery import scroll


def measure(app, package, version, trial, first_title):
    root = Path(os.environ["RUNNER_TEMP"]) / f"scroll-{version}"
    apk = root / "Android" / app / "app/build/outputs/apk/release/app-release.apk"
    shell("am", "force-stop", package)
    adb("install", "-r", str(apk))
    flags = shell("dumpsys", "package", package)
    assert "DEBUGGABLE" not in flags, "Expected a release build"
    # Match ahead-of-time compilation across installs instead of timing the JIT.
    compiled = shell("cmd", "package", "compile", "-m", "speed", "-f", package)
    assert "Success" in compiled, compiled
    shell("cmd", "locale", "set-app-locales", package, "--locales", "ja-JP")
    launch(package)
    for _ in range(6):
        tree = visible_tree(package)
        if any(node.get("text") == first_title for node in tree.iter("node")):
            break
        time.sleep(1)
    else:
        raise AssertionError(f"{app}: expected seeded list at the top")
    return scroll(f"{app}-{version}-{trial}", package)


def main():
    assert shell("getprop", "ro.kernel.qemu") == "1", "Requires a disposable emulator"
    assert shell("getprop", "ro.build.version.sdk") == "34"
    print(shell("getprop", "ro.build.fingerprint"))
    shell("cmd", "uimode", "night", "yes")
    shell("settings", "put", "system", "font_scale", "1.0")
    shell("wm", "dismiss-keyguard")
    summary = ["| App | Revision | Swipes | Janky / total | Median janky share | Median swipe p90 |",
               "| --- | --- | ---: | ---: | ---: | ---: |"]
    for app, seed, title in [("LedgerLite", "LedgerSeed", "ランチ"),
                             ("SpotJournal", "JournalSeed", "隅田川の夕暮れ")]:
        package = install(app, test=True)
        result = shell("am", "instrument", "-w", "-e", "class", f"{package}.{seed}",
                       f"{package}.test/androidx.test.runner.AndroidJUnitRunner")
        assert "OK (1 test)" in result, result
        adb("uninstall", package + ".test")
        samples = {"baseline": [], "candidate": []}
        # Reverse the order on the second pass to reduce first-run bias.
        for trial, order in enumerate([list(samples), list(reversed(samples))], start=1):
            for version in order:
                samples[version].extend(measure(app, package, version, trial, title))
        for version, rows in samples.items():
            slow = sum(s for s, _, _ in rows)
            total = sum(n for _, n, _ in rows)
            share = median(s / n for s, n, _ in rows)
            p90 = median(int(re.search(r"90th percentile: (\d+)ms", raw)[1]) for _, _, raw in rows)
            summary.append(f"| {app} | {version} | {len(rows)} | {slow}/{total} | {share:.1%} | {p90:g} ms |")
            print(summary[-1])
    report = "\n".join(summary) + "\n"
    (OUT / "summary.md").write_text(report)
    with open(os.environ["GITHUB_STEP_SUMMARY"], "a") as stream:
        stream.write(report)


if __name__ == "__main__":
    main()
