"""Release checks for the portfolio's bilingual resources and reviewed media."""
from hashlib import sha256
import json
import xml.etree.ElementTree as ET


def android_keys(path):
    keys = set()
    for string in ET.parse(path).getroot():
        if string.tag not in ("string", "plurals"):
            continue
        if string.get("translatable") == "false":
            continue
        name = string.attrib["name"]
        if string.tag == "plurals":
            name = f"plurals/{name}"
            forms = {item.get("quantity"): "".join(item.itertext()).strip() for item in string.findall("item")}
            required = {"other"} if path.parent.name == "values-ja" else {"one", "other"}
            if not all(forms.get(key) for key in required):
                raise ValueError(f"{path}: missing quantity in {name}")
        if name in keys or not "".join(string.itertext()).strip():
            raise ValueError(f"{path}: duplicate or empty string {name}")
        keys.add(name)
    if not keys:
        raise ValueError(f"{path}: no translatable strings")
    return keys


def check_android(res):
    english = android_keys(res / "values/strings.xml")
    japanese = android_keys(res / "values-ja/strings.xml")
    if english != japanese:
        raise ValueError(f"{res}: missing Japanese keys {sorted(english - japanese)}, "
                         f"missing English keys {sorted(japanese - english)}")
    return len(english)


def check_catalog(path):
    catalog = json.loads(path.read_text())
    if catalog["sourceLanguage"] != "en" or not catalog["strings"]:
        raise ValueError(f"{path}: expected a nonempty English source catalog")
    for key, entry in catalog["strings"].items():
        if not entry.get("shouldTranslate", True):
            continue
        for language in ("en", "ja"):
            # The current catalogs store explicit string units for both languages.
            unit = entry.get("localizations", {}).get(language, {}).get("stringUnit", {})
            if unit.get("state") != "translated" or not unit.get("value", "").strip():
                raise ValueError(f"{path}: missing or unfinished {language} translation for {key!r}")
    return len(catalog["strings"])


def check_localizations(root, apps, tracked):
    android = ios = 0
    for app in apps:
        res = root / "Android" / app / "app/src/main/res"
        catalogs = [root / "Apps" / app / "Resources" / name
                    for name in ("Localizable.xcstrings", "InfoPlist.xcstrings")]
        if app == "FocusTimer":
            catalogs.append(root / "Apps/FocusTimer/Widgets/InfoPlist.xcstrings")
        for path in [res / "values/strings.xml", res / "values-ja/strings.xml", *catalogs]:
            if path not in tracked:
                raise ValueError(f"Missing or untracked translation file {path}")
        android += check_android(res)
        ios += sum(check_catalog(path) for path in catalogs)
    print(f"Checked English and Japanese resources for {android} Android and {ios} iOS keys")


def check_media(docs, folders, tracked):
    manifest = docs / "media.sha256"
    if manifest not in tracked:
        raise ValueError(f"Missing or untracked {manifest}")
    paths = [docs / "demos" / f"{slug}.gif" for slug in ("focus-timer", "pulse-weather", "sync-notes")]
    for folder in folders:
        gallery = docs / "screenshots" / folder
        paths.extend(gallery / f"android-{mode}.png" for mode in ("en", "en-font-1.3", "ja-dark", "ja-light"))
        alias = gallery / "android-ja.png"
        if alias not in tracked or alias.read_bytes() != (gallery / "android-ja-light.png").read_bytes():
            raise ValueError(f"{alias} must match the Japanese light frame")

    # Only open the known gallery and demo paths, never paths supplied by a manifest.
    expected = []
    for path in sorted(paths):
        if path not in tracked:
            raise ValueError(f"Missing or untracked {path}")
        expected.append(f"{sha256(path.read_bytes()).hexdigest()}  {path.relative_to(docs)}")
    actual = manifest.read_text().splitlines()
    if actual != expected:
        changed = [row.split("  ", 1)[1] for row in expected if row not in actual]
        raise ValueError(f"Check {manifest} for extra or out-of-order rows or changed media: {changed}")
    print(f"Verified {len(paths)} media digests and the Japanese light aliases")
