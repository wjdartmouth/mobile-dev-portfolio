import Foundation

/// Both fields are milliseconds. Only wall time crosses a process boundary.
struct TimerInstant {
    var elapsed: Int64
    var wall: Int64

    private static let origin = ContinuousClock.now
    static func now() -> Self {
        let delta = origin.duration(to: .now).components
        return Self(
            elapsed: delta.seconds * 1000 + delta.attoseconds / 1_000_000_000_000_000,
            wall: Int64(Date().timeIntervalSince1970 * 1000)
        )
    }
}

struct TimerSnapshot: Codable {
    let id: UUID
    let phase: TimerPhase
    let totalSeconds: Int
    let count: Int
    let remainingMillis: Int64
    let deadline: Int64?
}

struct TimerSession {
    let id: UUID
    let phase: TimerPhase
    let totalSeconds: Int
    let count: Int
    private var remainder: Int64
    private var end: Int64?

    var running: Bool { end != nil }
    var idle: Bool { !running && remainder == Int64(totalSeconds) * 1000 }

    init(phase: TimerPhase, seconds: Int, count: Int = 0) {
        id = UUID()
        self.phase = phase
        totalSeconds = seconds
        self.count = count
        remainder = Int64(seconds) * 1000
    }

    init(_ saved: TimerSnapshot, at now: TimerInstant) {
        id = saved.id
        phase = saved.phase
        totalSeconds = saved.totalSeconds
        count = saved.count
        remainder = saved.remainingMillis
        if let deadline = saved.deadline {
            // A backward clock adjustment must never give back already spent time.
            end = now.elapsed + min(remainder, deadline - now.wall)
        }
    }

    func completionMillis(at now: TimerInstant) -> Int64 {
        guard let end else { return now.wall }
        return now.wall - max(0, now.elapsed - end)
    }

    func delayMillis(at now: TimerInstant, displayedSeconds: Int) -> UInt64 {
        let nextBoundary = Int64(displayedSeconds - 1) * 1000
        return UInt64(max(1, millisLeft(at: now) - nextBoundary))
    }

    private func millisLeft(at now: TimerInstant) -> Int64 {
        end.map { max(0, $0 - now.elapsed) } ?? remainder
    }

    func secondsLeft(at now: TimerInstant) -> Int {
        Int((millisLeft(at: now) + 999) / 1000)
    }

    func snapshot(at now: TimerInstant) -> TimerSnapshot {
        let left = millisLeft(at: now)
        return TimerSnapshot(id: id, phase: phase, totalSeconds: totalSeconds, count: count,
                             remainingMillis: left, deadline: end.map { now.wall + ($0 - now.elapsed) })
    }

    mutating func start(at now: TimerInstant) {
        guard !running else { return }
        end = now.elapsed + remainder
    }

    mutating func pause(at now: TimerInstant) {
        remainder = millisLeft(at: now)
        end = nil
    }

    mutating func reset(seconds: Int) {
        self = TimerSession(phase: phase, seconds: seconds, count: count)
    }

    mutating func advance(at now: TimerInstant, cadence: Int, duration: (TimerPhase) -> Int,
                          autoStart: Bool, recovering: Bool = false) {
        let completed = running && millisLeft(at: now) == 0
        let updated = count + (completed && phase == .focus ? 1 : 0)
        let next = FocusCyclePolicy.nextPhase(after: phase, completedFocusCount: updated,
                                              sessionsUntilLongBreak: cadence)
        self = TimerSession(phase: next, seconds: duration(next), count: updated)
        if autoStart && !recovering { start(at: now) }
    }
}
