"""Offline regression tests for release checks. No keystore or Android SDK needed."""
from pathlib import Path
from tempfile import TemporaryDirectory
import unittest
from unittest.mock import patch
from xml.etree import ElementTree as ET
from zipfile import ZipFile

from focus_timer.sign import sign
from focus_timer.verify import ANDROID, PACKAGE, check_alignment, verify_bundle, verify_manifest


class FocusTimerReleaseTests(unittest.TestCase):
    def setUp(self):
        tmp = TemporaryDirectory()
        self.addCleanup(tmp.cleanup)
        self.bundle = Path(tmp.name) / "fixture.aab"
        self.root = ET.fromstring(f'''
            <manifest xmlns:android="{ANDROID[1:-1]}" package="{PACKAGE}"
                      android:versionCode="2" android:versionName="1.0.1">
                <uses-sdk android:minSdkVersion="26" android:targetSdkVersion="36"/>
                <uses-permission android:name="android.permission.POST_NOTIFICATIONS"/>
                <application/>
            </manifest>''')

    def test_reject_debug_and_unreviewed_permissions(self):
        verify_manifest(self.root)
        self.root.find("application").set(ANDROID + "debuggable", "true")
        with self.assertRaisesRegex(ValueError, "debuggable"):
            verify_manifest(self.root)
        self.root.find("application").attrib.clear()
        ET.SubElement(self.root, "uses-permission-sdk-23", {ANDROID + "name": "android.permission.INTERNET"})
        with self.assertRaisesRegex(ValueError, "INTERNET"):
            verify_manifest(self.root)

    def test_reject_wrong_package_version_and_target(self):
        for old, new in [(PACKAGE, "com.example"), ('versionCode="2"', 'versionCode="1"'),
                         ('targetSdkVersion="36"', 'targetSdkVersion="34"')]:
            xml = ET.tostring(self.root, encoding="unicode")
            with self.subTest(old=old), self.assertRaises(ValueError):
                verify_manifest(ET.fromstring(xml.replace(old, new)))

    def test_every_load_segment_needs_alignment(self):
        check_alignment("  LOAD 0x00 0x4000", "test.so")
        for text in ("", " LOAD 0x00 0x4000\n LOAD 0x40 0x1000"):
            with self.assertRaises(ValueError):
                check_alignment(text, "test.so")

    def test_reject_missing_64_bit_libraries(self):
        with ZipFile(self.bundle, "w") as archive:
            archive.writestr("base/lib/x86/lib.so", "fixture")
        with self.assertRaisesRegex(ValueError, "arm64-v8a"):
            verify_bundle(self.bundle)

    def test_reject_signed_ci_bundle(self):
        with ZipFile(self.bundle, "w") as archive:
            archive.writestr("META-INF/DEBUG.SF", "fixture")
        with self.assertRaisesRegex(ValueError, "unsigned"):
            verify_bundle(self.bundle)

    @patch("focus_timer.sign.subprocess.run")
    def test_wrong_bundle_hash_stops_before_key_access(self, run):
        self.bundle.write_bytes(b"substituted")
        with self.assertRaisesRegex(ValueError, "SHA-256"):
            sign(self.bundle, self.bundle.with_suffix(".jks"), "upload", "0" * 64, "1" * 64)
        run.assert_not_called()
        self.assertFalse(self.bundle.with_name("focus-timer-upload.aab").exists())

    def test_listing_files(self):
        play = Path(__file__).resolve().parents[1] / "Android/FocusTimer/play"
        for locale in ("en-US", "ja-JP"):
            for name, limit in (("title", 30), ("short-description", 80),
                                ("full-description", 4000), ("release-notes", 500)):
                path = play / locale / f"{name}.txt"
                self.assertTrue(0 < len(path.read_text().strip()) <= limit, path)
