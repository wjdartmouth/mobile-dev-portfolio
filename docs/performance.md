# Performance and instrumentation

## Focus Timer results on 31 December 2026

[Paired run](https://github.com/wjdartmouth/mobile-dev-portfolio/actions/runs/52945987312) compared `4c4a732` with PR revision `434763d` (test merge `1591d72`). Times are milliseconds from Start to the Pause control. One excluded warm-up and five retained samples per row.

| Device and build | Revision | Warm-up | Samples in order | Median |
| --- | --- | ---: | --- | ---: |
| Android 14 API 34, Pixel 6 AVD, Debug | Baseline | 178.83 | 179.63, 265.59, 201.52, 156.61, 100.80 | 179.63 |
| Same emulator | Candidate | 147.81 | 172.41, 147.88, 144.80, 121.59, 170.47 | 147.88 |
| iOS 26.2, iPhone 17 Pro Max simulator, Debug | Baseline | 3657.15 | 2183.50, 1652.52, 1759.62, 1581.22, 1575.71 | 1652.52 |
| Same simulator | Candidate | 3399.89 | 1602.15, 1628.02, 1524.77, 1575.86, 1530.82 | 1575.86 |

### iOS trace review

The [macOS job](https://github.com/wjdartmouth/mobile-dev-portfolio/actions/runs/52945987312/job/163923571635) used Xcode 16.4 on a virtual Apple M1 and simulator runtime 23C54. The Instruments 16.0 Time Profiler recordings lasted 46.32 and 46.23 seconds. XCTest started its separate replays approximately 26 and 18 seconds into those recordings. Both traces cover initial interactions and stop before the final tap. The trace tables of contents identify the widget but do not establish app-specific CPU attribution. There is no CPU improvement claim. Future recordings request 90 seconds to allow for test runner setup. This does not change the five timings collected before each replay.

### Android trace review

The [Linux job](https://github.com/wjdartmouth/mobile-dev-portfolio/actions/runs/52945987312/job/163923571180) used Google APIs x86_64 image `UE1A.230829.050/12077443`. Both 18-second Perfetto replays completed. Trace Processor v60 reported no data-loss counters. The longest main-thread traversal in each replay occurred at startup, before the measured loop. It took 312.0 ms on the baseline and 578.9 ms on the candidate.

[Inspecting scheduler states](../.github/performance/first-traversal.sql) showed 75.0 versus 288.4 ms runnable but waiting for CPU (R and R+), 137.7 versus 189.7 ms running, and 99.3 versus 100.8 ms sleeping. Scheduler delay accounts for about 213 ms of the 267 ms startup gap. The remaining CPU difference warrants repeated cold-launch profiling on dedicated hardware. A single startup in each replay cannot establish a launch regression.

## Repeating the Focus Timer comparison

The [measurement workflow](../.github/workflows/performance.yml) extracts the Phase 1 baseline `4c4a732` and runs it before the candidate on one freshly booted virtual device per platform. Run it from Actions with **Focus Timer measurements** on the desired revision. The scripts assume a disposable checkout and emulator. They install and remove Focus Timer and write test sources into the checkout.

Both builds use Debug, English, a fresh installation, the default focus duration and no prior sessions. The iOS harness uses the same project specification and test source for both revisions. It skips the notification prompt. Android grants the notification permission and disables the network. The test resets the timer, waits for Start, taps it, observes Pause, pauses, and repeats. It never finishes a session or builds up history.

- Android uses elapsed realtime from immediately before Compose `performClick` through the Pause visibility assertion.
- iOS uses system uptime from immediately before XCUITest `tap` through Pause appearing in the accessibility tree.
- Sample zero warms up the process. The [summary script](../.github/performance/summarize.py) checks for six distinct iterations and reports the median of samples 1–5. Filtering the logs for `TIMINGS` gives the raw values.
- A separate replay collects a Perfetto system trace on Android and attempts Instruments Time Profiler on iOS. The workflow retains logs and traces for seven days. Do not use real user data.

The measured interval includes test synchronization, animation and accessibility queries. It does not measure frame presentation or pure application CPU time. Compare only within a platform. The fixed baseline-first order, host scheduling and shared caches can affect the second run. Five observations do not support a tail percentile or a speedup claim. This timer scenario does not measure peak memory. Measure allocations separately for photo decoding.

## Scenarios

Use a fresh checkout of the commit being measured. Record the app, commit,
build configuration, device or simulator, OS version, locale, and date.

| Scenario | App | Cold path | Warm/offline path | Primary signal |
| --- | --- | --- | --- | --- |
| Weather launch and refresh | Pulse Weather | Launch with no cache, fetch current + forecast | Disable network after a successful fetch and relaunch | launch-to-first-content, refresh latency, cache fallback |
| Ledger list interaction | Ledger Lite | Open a representative seeded dataset | Filter, search, and clear filters repeatedly | frame pacing, main-thread work, allocations |
| Journal image presentation | Spot Journal | Open a representative photo entry | Reopen the same entry from local storage | decode latency, peak memory, image dimensions |
| Timer interaction | Focus Timer | Start, pause, skip, and complete a cycle | Reopen with history present | action-to-render latency, timer update work |
| Note conflict flow | Sync Notes | Load local notes and trigger a sync attempt | Sync unavailable, then retry | local-first render, merge latency, retry behavior |

Use the same scenario steps for each baseline and follow-up build. Do not
compare a simulator result with a physical-device result as if they were the
same measurement.

## iOS procedure

On a Mac with Xcode:

1. Generate the app project with XcodeGen.
2. Use a fixed simulator or a developer-owned device and record its model,
   runtime, OS, and power state.
3. Run one warm-up iteration that is excluded from the sample.
4. Capture at least five timed iterations for the selected scenario.
5. Use Instruments Time Profiler for CPU and allocations for memory.
6. Use Points of Interest or os_signpost around a user-visible operation when
   a boundary is not obvious.
7. Save the trace outside the repository if it contains environment details;
   commit a short result table and the exact reproduction steps.

Example instrumentation for a local debug build:

~~~swift
import OSLog

private let log = Logger(subsystem: "com.jianwang.portfolio", category: "performance")

let signpostID = OSSignpostID(log: log)
os_signpost(.begin, log: log, name: "WeatherRefresh", signpostID: signpostID)
// await the refresh operation
os_signpost(.end, log: log, name: "WeatherRefresh", signpostID: signpostID)
~~~

This snippet is a measurement aid, not a claim that it is currently wired
into the apps. Keep it behind a debug-only path and do not log user content,
locations, note text, or photo data.

## Android procedure

On a developer-owned emulator or device:

1. Build the same commit with the documented JDK and SDK.
2. Warm up once, then repeat the scenario with the same data and system state.
3. Use Android Studio Profiler for CPU, memory, and network inspection.
4. Use a Macrobenchmark module for startup or scroll work when the scenario
   needs frame timing rather than a single stopwatch.
5. Use Trace.beginSection only around short, meaningful boundaries and remove
   or guard noisy logging before release packaging.
6. Record the exact Gradle task, device, API level, and result summary.

Example debug-only boundary:

~~~kotlin
Trace.beginSection("PulseWeather.refresh")
try {
    // refresh and cache decision
} finally {
    Trace.endSection()
}
~~~

## Interpretation rules

- Compare a build with its own baseline on the same device and OS.
- Report a distribution, not only the best run.
- Separate cold start, warm start, cache hit, and offline fallback.
- A simulator result can reveal regressions but is not a battery or radio measurement for physical hardware.
- If the scenario is not repeatable, document the confounder instead of publishing a precise-looking number.
- Do not add analytics SDKs or production endpoints just to obtain portfolio evidence.
