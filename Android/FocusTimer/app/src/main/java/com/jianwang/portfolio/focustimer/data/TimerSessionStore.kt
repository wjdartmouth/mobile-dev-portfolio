package com.jianwang.portfolio.focustimer.data

import android.content.Context
import com.jianwang.portfolio.focustimer.domain.TimerSnapshot

/** One atomic preferences edit per transition, never one per redraw. */
class TimerSessionStore(context: Context) {
    private val prefs = context.getSharedPreferences("active_timer_v1", Context.MODE_PRIVATE)

    fun load(): TimerSnapshot? {
        val id = prefs.getString("id", null) ?: return null
        val phase = TimerPhase.entries.find { it.name == prefs.getString("phase", null) } ?: return null
        val seconds = prefs.getInt("seconds", 0)
        val left = prefs.getLong("left", -1)
        if (seconds <= 0 || left !in 0L..seconds * 1000L) return null
        return TimerSnapshot(id, phase, seconds, prefs.getInt("count", 0), left,
            prefs.getLong("deadline", -1).takeIf { it >= 0 })
    }

    fun save(snapshot: TimerSnapshot) {
        prefs.edit()
            .putString("id", snapshot.id)
            .putString("phase", snapshot.phase.name)
            .putInt("seconds", snapshot.totalSeconds)
            .putInt("count", snapshot.count)
            .putLong("left", snapshot.remainingMillis)
            .putLong("deadline", snapshot.deadline ?: -1L)
            .apply()
    }
}
