package com.jianwang.portfolio.focustimer.service

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.os.SystemClock
import com.jianwang.portfolio.focustimer.data.TimerSessionStore
import com.jianwang.portfolio.focustimer.domain.TimerSnapshot

/** One replaceable alarm. The receiver never advances a phase or writes history. */
class SessionAlarm : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val saved = TimerSessionStore(context).load() ?: return
        if (saved.id != intent.getStringExtra("session") || saved.deadline == null) return
        if (saved.deadline > System.currentTimeMillis()) {
            reconcile(context, saved)
        } else {
            deliver(context, saved)
        }
    }

    companion object {
        fun reconcile(context: Context, saved: TimerSnapshot) {
            val alarm = context.getSystemService(AlarmManager::class.java)
            val intent = Intent(context, SessionAlarm::class.java).putExtra("session", saved.id)
            val request = PendingIntent.getBroadcast(context, 0, intent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)
            alarm.cancel(request)
            context.getSystemService(android.app.NotificationManager::class.java).cancel(1001)
            val deadline = saved.deadline ?: return
            val delay = (deadline - System.currentTimeMillis()).coerceIn(0, saved.remainingMillis)
            alarm.setAndAllowWhileIdle(AlarmManager.ELAPSED_REALTIME_WAKEUP,
                SystemClock.elapsedRealtime() + delay, request)
        }

        fun deliver(context: Context, saved: TimerSnapshot) {
            val prefs = context.getSharedPreferences("timer_alerts", Context.MODE_PRIVATE)
            if (prefs.getString("last", null) == saved.id) return
            prefs.edit().putString("last", saved.id).apply()
            NotificationHelper.notifySessionEnd(context, saved.phase)
        }
    }
}
