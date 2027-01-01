"""Exercise iPhone selection without requiring Xcode or a booted simulator."""
from pathlib import Path
import runpy
import unittest

selector = Path(__file__).resolve().parents[1] / ".github/scripts/select-iphone-simulator.py"
select_iphone = runpy.run_path(str(selector))["select_iphone"]


class SimulatorTests(unittest.TestCase):
    devices = {"devices": {
        "com.apple.CoreSimulator.SimRuntime.iOS-18-5": [
            {"name": "iPhone 16", "udid": "plain"},
            {"name": "iPhone 16 Pro Max", "udid": "sdk"},
        ],
        "iOS 18.6": [{"name": "iPhone 16 Pro", "udid": "disabled", "isAvailable": False}],
        "iOS 26.2": [{"name": "iPhone 17 Pro Max", "udid": "latest"}],
    }}

    def test_default_still_picks_latest(self):
        self.assertEqual(select_iphone(self.devices)["udid"], "latest")

    def test_preferred_sdk_preserves_device_ranking(self):
        self.assertEqual(select_iphone(self.devices, "18.5")["udid"], "sdk")

    def test_unavailable_or_missing_runtime_falls_back(self):
        for sdk in ("18.6", "17.0"):
            self.assertEqual(select_iphone(self.devices, sdk)["udid"], "latest")
        self.assertIsNone(select_iphone({"devices": {}}, "18.5"))
