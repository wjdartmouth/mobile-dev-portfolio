package com.jianwang.portfolio.focustimer.domain

import com.jianwang.portfolio.focustimer.data.TimerPhase
import org.junit.Assert.*
import org.junit.Test

class TimerSessionTest {
    private var now = TimerInstant(0, 1_000_000)

    private fun advance(ms: Long) {
        now = TimerInstant(now.elapsed + ms, now.wall + ms)
    }

    @Test fun delayedTickAndFractionalPause() {
        val timer = TimerSession(TimerPhase.FOCUS, 1500)
        timer.start(now)
        advance(600_750)
        assertEquals(900, timer.secondsLeft(now))
        timer.pause(now)
        advance(700_000)
        assertEquals(900, timer.secondsLeft(now))
        timer.start(now)
        assertEquals(250L, timer.delayMillis(now, 900))
        advance(250)
        assertEquals(899, timer.secondsLeft(now))
    }

    @Test fun wallClockJumpAndReboot() {
        val timer = TimerSession(TimerPhase.LONG_BREAK, 60, 4)
        timer.start(now)
        advance(12_000)
        now = now.copy(wall = now.wall - 900_000)
        assertEquals(48, timer.secondsLeft(now))
        val saved = timer.snapshot(now)
        now = TimerInstant(0, now.wall + 10_000)
        val restored = TimerSession(saved, now)
        assertEquals(38, restored.secondsLeft(now))
        assertEquals(timer.id, restored.id)
        assertEquals(TimerPhase.LONG_BREAK, restored.phase)
        assertEquals(4, restored.count)
        now = now.copy(wall = now.wall - 100_000)
        assertEquals(48, TimerSession(saved, now).secondsLeft(now))
    }

    @Test fun pausedRelaunchAndReset() {
        val timer = TimerSession(TimerPhase.FOCUS, 60)
        timer.start(now)
        advance(10_000)
        timer.pause(now)
        val saved = timer.snapshot(now)
        advance(120_000)
        val restored = TimerSession(saved, now)
        assertFalse(restored.running)
        assertEquals(50, restored.secondsLeft(now))
        timer.reset(90)
        assertFalse(timer.running)
        assertNotEquals(saved.id, timer.id)
        assertEquals(90, timer.secondsLeft(now))
    }

    @Test fun expiredRelaunchDoesNotChainPhases() {
        val timer = TimerSession(TimerPhase.FOCUS, 60, 3)
        timer.start(now)
        val saved = timer.snapshot(now)
        advance(3_600_000)
        val restored = TimerSession(saved, now)
        assertEquals(0, restored.secondsLeft(now))
        assertEquals(1_060_000L, restored.completionMillis(now))
        restored.advance(now, 4, { 300 }, autoStart = true, recovering = true)
        assertEquals(TimerPhase.LONG_BREAK, restored.phase)
        assertEquals(4, restored.count)
        assertFalse(restored.running)
        assertEquals(300, restored.secondsLeft(now))
    }

    @Test fun lateCheckpointPreservesOriginalDeadline() {
        val timer = TimerSession(TimerPhase.FOCUS, 60)
        timer.start(now)
        advance(65_000)
        val saved = timer.snapshot(now)
        assertEquals(0L, saved.remainingMillis)
        assertEquals(1_060_000L, saved.deadline)
        advance(10_000)
        val restored = TimerSession(saved, now)
        assertEquals(1_060_000L, restored.completionMillis(now))
    }

    @Test fun skipAndNormalAutoStart() {
        val timer = TimerSession(TimerPhase.FOCUS, 60)
        timer.start(now)
        advance(60_000)
        timer.advance(now, 4, { 300 }, autoStart = true)
        assertEquals(TimerPhase.SHORT_BREAK, timer.phase)
        assertTrue(timer.running)
        assertEquals(1, timer.count)
        timer.advance(now, 4, { 60 }, autoStart = false)
        timer.advance(now, 4, { 300 }, autoStart = false)
        assertEquals(1, timer.count)
        assertFalse(timer.running)
    }
}
