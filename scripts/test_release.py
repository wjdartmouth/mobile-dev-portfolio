"""Regression cases for the offline release checks. No SDK or device required."""
from hashlib import sha256
import json
from pathlib import Path
from tempfile import TemporaryDirectory
import unittest

from release_checks import check_android, check_catalog, check_media


class ReleaseTests(unittest.TestCase):
    def setUp(self):
        directory = TemporaryDirectory()
        self.addCleanup(directory.cleanup)
        self.root = Path(directory.name)

    def write(self, path, text):
        file = self.root / path
        file.parent.mkdir(parents=True, exist_ok=True)
        file.write_text(text)
        return file

    def test_android_requires_matching_keys_even_when_counts_match(self):
        xml = '<resources><string name="start">Start</string></resources>'
        self.write("values/strings.xml", xml)
        self.write("values-ja/strings.xml", xml.replace("start", "stop"))
        with self.assertRaisesRegex(ValueError, "missing Japanese keys.*start"):
            check_android(self.root)

    def test_android_session_count_needs_localized_plural_forms(self):
        xml = '<resources><plurals name="sessions">{}</plurals></resources>'
        singular = '<item quantity="one">1 session</item>'
        plural = '<item quantity="other">%1$d sessions</item>'
        self.write("values-ja/strings.xml", xml.format('<item quantity="other">%1$d 回</item>'))
        self.write("values/strings.xml", xml.format(singular + plural))
        self.assertEqual(check_android(self.root), 1)
        self.write("values/strings.xml", xml.format(plural))
        with self.assertRaisesRegex(ValueError, "missing quantity"):
            check_android(self.root)

    def test_ios_rejects_unfinished_and_empty_translations(self):
        for state, text in [("needs_review", "開始"), ("translated", " ")]:
            with self.subTest(state=state):
                units = {"en": {"stringUnit": {"state": "translated", "value": "Start"}},
                         "ja": {"stringUnit": {"state": state, "value": text}}}
                data = {"sourceLanguage": "en", "strings": {"Start": {"localizations": units}}}
                path = self.write("Localizable.xcstrings", json.dumps(data))
                with self.assertRaisesRegex(ValueError, "ja translation.*Start"):
                    check_catalog(path)

    def test_reviewed_media_must_match(self):
        names = ["demos/focus-timer.gif", "demos/pulse-weather.gif", "demos/sync-notes.gif"]
        names += [f"screenshots/test/android-{mode}.png"
                  for mode in ("en", "en-font-1.3", "ja-dark", "ja-light")]
        files = {self.write(name, name) for name in names}
        alias = self.write("screenshots/test/android-ja.png", names[-1])
        # Preserve the independent alphabetical ordering of the checked-in manifest.
        rows = [f"{sha256(name.encode()).hexdigest()}  {name}\n" for name in sorted(names)]
        manifest = self.write("media.sha256", "".join(rows))
        files.update([manifest, alias])
        check_media(self.root, ["test"], files)
        for name in (names[0], names[3]):
            with self.subTest(name=name):
                self.write(name, "swapped")
                with self.assertRaisesRegex(ValueError, name):
                    check_media(self.root, ["test"], files)
                self.write(name, name)
        manifest.write_text("".join(rows[:-1]))
        with self.assertRaisesRegex(ValueError, "ja-light"):
            check_media(self.root, ["test"], files)

    def test_japanese_alias_cannot_drift(self):
        alias = self.write("screenshots/test/android-ja.png", "dark")
        light = self.write("screenshots/test/android-ja-light.png", "light")
        manifest = self.write("media.sha256", "")
        with self.assertRaisesRegex(ValueError, "Japanese light"):
            check_media(self.root, ["test"], {alias, light, manifest})
