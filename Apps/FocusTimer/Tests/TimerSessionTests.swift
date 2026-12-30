import XCTest

final class TimerSessionTests: XCTestCase {
    private var now = TimerInstant(elapsed: 0, wall: 1_000_000)

    private func advance(_ ms: Int64) {
        now.elapsed += ms
        now.wall += ms
    }

    func testDelayedTickAndFractionalPause() {
        var timer = TimerSession(phase: .focus, seconds: 1500)
        timer.start(at: now)
        advance(600_750)
        XCTAssertEqual(timer.secondsLeft(at: now), 900)
        timer.pause(at: now)
        advance(700_000)
        XCTAssertEqual(timer.secondsLeft(at: now), 900)
        timer.start(at: now)
        XCTAssertEqual(timer.delayMillis(at: now, displayedSeconds: 900), 250)
        advance(250)
        XCTAssertEqual(timer.secondsLeft(at: now), 899)
    }

    func testWallClockJumpAndReboot() throws {
        var timer = TimerSession(phase: .longBreak, seconds: 60, count: 4)
        timer.start(at: now)
        advance(12_000)
        now.wall -= 900_000
        XCTAssertEqual(timer.secondsLeft(at: now), 48)
        let data = try JSONEncoder().encode(timer.snapshot(at: now))
        let saved = try JSONDecoder().decode(TimerSnapshot.self, from: data)
        now.elapsed = 0
        now.wall += 10_000
        let restored = TimerSession(saved, at: now)
        XCTAssertEqual(restored.secondsLeft(at: now), 38)
        XCTAssertEqual(restored.id, timer.id)
        XCTAssertEqual(restored.phase, .longBreak)
        XCTAssertEqual(restored.count, 4)
        now.wall -= 100_000
        XCTAssertEqual(TimerSession(saved, at: now).secondsLeft(at: now), 48)
    }

    func testPausedRelaunchAndReset() {
        var timer = TimerSession(phase: .focus, seconds: 60)
        timer.start(at: now)
        advance(10_000)
        timer.pause(at: now)
        let saved = timer.snapshot(at: now)
        advance(120_000)
        let restored = TimerSession(saved, at: now)
        XCTAssertFalse(restored.running)
        XCTAssertEqual(restored.secondsLeft(at: now), 50)
        timer.reset(seconds: 90)
        XCTAssertFalse(timer.running)
        XCTAssertNotEqual(timer.id, saved.id)
        XCTAssertEqual(timer.secondsLeft(at: now), 90)
    }

    func testExpiredRelaunchDoesNotChainPhases() {
        var timer = TimerSession(phase: .focus, seconds: 60, count: 3)
        timer.start(at: now)
        let saved = timer.snapshot(at: now)
        advance(3_600_000)
        timer = TimerSession(saved, at: now)
        XCTAssertEqual(timer.secondsLeft(at: now), 0)
        XCTAssertEqual(timer.completionMillis(at: now), 1_060_000)
        timer.advance(at: now, cadence: 4, duration: { _ in 300 }, autoStart: true, recovering: true)
        XCTAssertEqual(timer.phase, .longBreak)
        XCTAssertEqual(timer.count, 4)
        XCTAssertFalse(timer.running)
        XCTAssertEqual(timer.secondsLeft(at: now), 300)
    }

    func testLateCheckpointPreservesOriginalDeadline() {
        var timer = TimerSession(phase: .focus, seconds: 60)
        timer.start(at: now)
        advance(65_000)
        let saved = timer.snapshot(at: now)
        XCTAssertEqual(saved.remainingMillis, 0)
        XCTAssertEqual(saved.deadline, 1_060_000)
        advance(10_000)
        let restored = TimerSession(saved, at: now)
        XCTAssertEqual(restored.completionMillis(at: now), 1_060_000)
    }

    func testSkipAndNormalAutoStart() {
        var timer = TimerSession(phase: .focus, seconds: 60)
        timer.start(at: now)
        advance(60_000)
        timer.advance(at: now, cadence: 4, duration: { _ in 300 }, autoStart: true)
        XCTAssertEqual(timer.phase, .shortBreak)
        XCTAssertTrue(timer.running)
        XCTAssertEqual(timer.count, 1)
        timer.advance(at: now, cadence: 4, duration: { _ in 60 }, autoStart: false)
        timer.advance(at: now, cadence: 4, duration: { _ in 300 }, autoStart: false)
        XCTAssertEqual(timer.count, 1)
        XCTAssertFalse(timer.running)
    }
}
