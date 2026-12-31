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

    fun save(snapshot: TimerSnapshot, completed: FocusSession? = null) {
        // Publish the next phase and a replayable history item in one edit.
        val edit = prefs.edit()
        if (completed != null) {
            val data = org.json.JSONArray(listOf(completed.phase, completed.plannedSeconds,
                completed.completedSeconds, completed.completedAt, completed.wasCompleted))
            edit.putString("history." + completed.sessionId, data.toString())
        }
        edit
            .putString("id", snapshot.id)
            .putString("phase", snapshot.phase.name)
            .putInt("seconds", snapshot.totalSeconds)
            .putInt("count", snapshot.count)
            .putLong("left", snapshot.remainingMillis)
            .putLong("deadline", snapshot.deadline ?: -1L)
            .apply()
    }

    suspend fun drainHistory(dao: FocusSessionDao) {
        for ((key, value) in prefs.all) {
            if (!key.startsWith("history.")) continue
            val data = org.json.JSONArray(value as String)
            dao.insert(FocusSession(phase = data.getString(0), plannedSeconds = data.getInt(1),
                completedSeconds = data.getInt(2), completedAt = data.getLong(3),
                wasCompleted = data.getBoolean(4), sessionId = key.removePrefix("history.")))
            prefs.edit().remove(key).apply()
        }
    }
}
