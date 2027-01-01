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

## First capture and correction

The [initial workflow on main](https://github.com/wjdartmouth/mobile-dev-portfolio/actions/runs/53069862046) produced five PNGs and five successful TSV rows. The Markdown renderer used a literal backslash and the letter t as separators, splitting app names and losing the status fields. The Pulse Weather frame also showed a loading state. That run is excluded from the release evidence.

The updated workflow uses a tab separator, an explicit English Debug build, the offline Pulse Weather launch argument and local-only Sync Notes. The [validator](../scripts/verify-portfolio.py) rejects missing, duplicate or unsuccessful app rows, and checks each image against its recorded dimensions and SHA-256. Run `python3 scripts/verify-portfolio.py --ios-capture ios-screenshot-out` against the extracted artifact, or omit the argument to check the committed gallery and repository links.
