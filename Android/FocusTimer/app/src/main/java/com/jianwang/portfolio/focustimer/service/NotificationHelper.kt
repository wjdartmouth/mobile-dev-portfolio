package com.jianwang.portfolio.focustimer.service

import android.Manifest
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import com.jianwang.portfolio.focustimer.FocusTimerApp
import com.jianwang.portfolio.focustimer.MainActivity
import com.jianwang.portfolio.focustimer.R
import com.jianwang.portfolio.focustimer.data.TimerPhase

object NotificationHelper {
    fun notifySessionEnd(context: Context, phase: TimerPhase) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            context.checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED
        ) return

        val title = context.getString(
            when (phase) {
                TimerPhase.FOCUS -> R.string.notify_focus_title
                TimerPhase.SHORT_BREAK -> R.string.notify_short_title
                TimerPhase.LONG_BREAK -> R.string.notify_long_title
            }
        )
        val body = context.getString(
            if (phase == TimerPhase.FOCUS) R.string.notify_focus_body else R.string.notify_break_body
        )
        val intent = Intent(context, MainActivity::class.java)
        val pi = PendingIntent.getActivity(
            context, 0, intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        val notification = NotificationCompat.Builder(context, FocusTimerApp.CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_notification)
            .setContentTitle(title)
            .setContentText(body)
            .setContentIntent(pi)
            .setAutoCancel(true)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .build()
        val nm = context.getSystemService(NotificationManager::class.java)
        try {
            nm.notify(1001, notification)
        } catch (_: SecurityException) {
            // The user can revoke notification permission between the check and the post.
        }
    }
}
