# iOS screenshot evidence

The iOS screenshot pack is produced by the manual GitHub Actions workflow
[**iOS Screenshots**](../.github/workflows/ios-screenshots.yml). It builds each
app from the checked-out commit on a hosted `macos-15` runner, installs the
unsigned simulator build, launches it, and captures one PNG.

The workflow does not commit generated PNGs to the repository. Download the
`ios-screenshot-evidence-<run id>` artifact from a completed run when a
reviewer needs the raw device evidence.

## Run it

1. Open the workflow and choose **Run workflow** against the commit or branch
   you want to document.
2. Wait for the run to finish. A complete evidence pack requires a green
   **Capture iOS screenshots** job.
3. Download the artifact and read `manifest.md` before using any image.
4. Only treat an image as verified when its app row says `status=ok` and the
   workflow conclusion is `success`.

The manifest records:

- the repository commit and Actions run;
- Xcode, simulator name, runtime, UDID, and capture host;
- each app's build, install, launch, and screenshot status;
- PNG dimensions and SHA-256 when a screenshot was written.

A failed run may still contain useful partial images. They remain explicitly
marked as partial in the manifest and are not evidence for apps whose status
is not `ok`.

## Evidence limits

This is simulator evidence, not a physical-device, App Store, TestFlight, or
signed-device claim. The capture uses an empty entitlements file so unsigned
simulator builds can install; product entitlements in the app projects are not
changed. It does not verify VoiceOver, Dynamic Type, camera hardware, push
notifications, widgets, Live Activities, CloudKit containers, or Firebase.

For a hiring packet, pair the artifact with:

- the exact successful workflow URL;
- the manifest's commit SHA and simulator details;
- [the accessibility checklist](accessibility.md);
- [the testing notes](testing.md).

If the workflow is not run, that workflow still produces no artifact. Committed frames under `docs/screenshots/<app>/ios.png` now cover all five apps. Focus Timer, Spot Journal, and Ledger Lite are the earlier `macos-15` / Xcode 16.4 / iPhone 17 Pro Max / iOS 26.2 frames. Pulse Weather and Sync Notes were captured on 29 Dec 2026 on macOS 26.6.2 with Xcode 27.2, simulator iPhone 27.2 / iOS 27.2. The [gallery](screenshots/README.md) links to the original frames. The manual workflow still has not been run.
