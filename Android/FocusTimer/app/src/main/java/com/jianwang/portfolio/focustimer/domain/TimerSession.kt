package com.jianwang.portfolio.focustimer.domain

import com.jianwang.portfolio.focustimer.data.TimerPhase
import java.util.UUID

/** Both fields are milliseconds. Only wall time crosses a process boundary. */
data class TimerInstant(val elapsed: Long, val wall: Long)

data class TimerSnapshot(
    val id: String,
    val phase: TimerPhase,
    val totalSeconds: Int,
    val count: Int,
    val remainingMillis: Long,
    val deadline: Long?
)

class TimerSession(phase: TimerPhase, seconds: Int, count: Int = 0) {
    var id = UUID.randomUUID().toString()
        private set
    var phase = phase
        private set
    var totalSeconds = seconds
        private set
    var count = count
        private set
    private var remainder = seconds * 1000L
    private var end: Long? = null

    val running get() = end != null
    val idle get() = !running && remainder == totalSeconds * 1000L

    constructor(saved: TimerSnapshot, now: TimerInstant) :
        this(saved.phase, saved.totalSeconds, saved.count) {
        id = saved.id
        remainder = saved.remainingMillis
        // A backward clock adjustment must never give back already spent time.
        end = saved.deadline?.let { now.elapsed + (it - now.wall).coerceAtMost(remainder) }
    }

    fun completionMillis(now: TimerInstant) = now.wall - (end?.let { (now.elapsed - it).coerceAtLeast(0) } ?: 0)

    fun delayMillis(now: TimerInstant, displayedSeconds: Int): Long {
        val nextBoundary = (displayedSeconds - 1) * 1000L
        return (millisLeft(now) - nextBoundary).coerceAtLeast(1)
    }

    private fun millisLeft(now: TimerInstant) = end?.let { (it - now.elapsed).coerceAtLeast(0) } ?: remainder

    fun secondsLeft(now: TimerInstant) = ((millisLeft(now) + 999) / 1000).toInt()

    fun snapshot(now: TimerInstant): TimerSnapshot {
        val left = millisLeft(now)
        return TimerSnapshot(id, phase, totalSeconds, count, left, end?.let { now.wall + (it - now.elapsed) })
    }

    fun start(now: TimerInstant) {
        if (!running) end = now.elapsed + remainder
    }

    fun pause(now: TimerInstant) {
        remainder = millisLeft(now)
        end = null
    }

    fun reset(seconds: Int) {
        id = UUID.randomUUID().toString()
        totalSeconds = seconds
        remainder = seconds * 1000L
        end = null
    }

    fun advance(
        now: TimerInstant,
        cadence: Int,
        duration: (TimerPhase) -> Int,
        autoStart: Boolean,
        recovering: Boolean = false
    ) {
        if (running && millisLeft(now) == 0L && phase == TimerPhase.FOCUS) count++
        phase = FocusCyclePolicy.nextPhase(phase, count, cadence)
        reset(duration(phase))
        if (autoStart && !recovering) start(now)
    }
}
