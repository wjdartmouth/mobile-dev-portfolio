"""Exercise the screen dump retry loop without an emulator."""
import unittest
from unittest.mock import patch

import capture

PACKAGE = "example.timer"
SUCCESS = "UI hierchary dumped to: /sdcard/window.xml"
SCREEN = f'<hierarchy><node package="{PACKAGE}"/></hierarchy>'


@patch("capture.time.sleep")
@patch("capture.adb")
@patch("capture.shell")
class ScreenDumpTests(unittest.TestCase):
    def test_null_root_skips_stale_file(self, shell, adb, sleep):
        # The diagnostic may go to stderr, leaving stdout empty.
        shell.side_effect = ["", "ERROR: null root node returned by UiTestAutomationBridge.", SUCCESS]
        adb.return_value = SCREEN
        self.assertEqual(capture.visible_tree(PACKAGE)[0].get("package"), PACKAGE)
        self.assertEqual(shell.call_count, 3)
        adb.assert_called_once_with("exec-out", "cat", "/sdcard/window.xml")

    def test_incomplete_file_is_retried(self, shell, adb, sleep):
        shell.return_value = SUCCESS
        adb.side_effect = ["<hierarchy>", SCREEN]
        self.assertEqual(capture.visible_tree(PACKAGE)[0].get("package"), PACKAGE)
        self.assertEqual(adb.call_count, 2)

    def test_persistent_failure_still_fails(self, shell, adb, sleep):
        shell.return_value = ""
        adb.return_value = SCREEN
        with patch.object(capture, "OUT"), self.assertRaises(AssertionError):
            capture.visible_tree(PACKAGE)
        self.assertEqual(shell.call_count, 6)
        adb.assert_not_called()
