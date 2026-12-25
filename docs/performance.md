# Performance and instrumentation protocol

This document defines how to collect performance evidence for the portfolio.
It is a measurement plan and evidence template; it does not report results that
have not been observed.

## Current status

As of 21 December 2026:

- No performance numbers are claimed for iOS or Android.
- No Instruments or Macrobenchmark run has been committed.
- The repository contains no production analytics or production credentials.
- CI proves the documented build/test jobs, not frame pacing, memory, or battery behavior.
- The screenshot workflow proves simulator image provenance only; it is not a performance test.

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

This is an example for a future instrumentation pass. The existing Android CI
does not run a Macrobenchmark or a connected performance test.

## Evidence table

Complete this table only after the run. Use medians and state the sample size.
A blank or TBD cell is preferable to an estimate.

| Commit | App / scenario | Platform + device | Build | n | Median | P95 | Memory peak | Artifact / notes |
| --- | --- | --- | --- | ---: | ---: | ---: | ---: | --- |
| TBD | TBD | TBD | TBD | TBD | TBD | TBD | TBD | TBD |

## Interpretation rules

- Compare a build with its own baseline on the same device and OS.
- Report a distribution, not only the best run.
- Separate cold start, warm start, cache hit, and offline fallback.
- A simulator result can reveal regressions but is not a battery or radio measurement for physical hardware.
- If the scenario is not repeatable, document the confounder instead of publishing a precise-looking number.
- Do not add analytics SDKs or production endpoints just to obtain portfolio evidence.

## Interview framing

A defensible answer is:

> "I defined repeatable cold, warm, offline, list, image, and sync scenarios
> first. I would capture Instruments and Macrobenchmark traces on a fixed
> device, publish medians with sample size and environment, and keep the
> instrumentation debug-only. The repository currently documents the protocol;
> it does not claim measurements that have not been run."

Next step: run one iOS scenario and one Android scenario, then replace the
template row with observed values and links to sanitized trace notes.
