package com.jianwang.portfolio.focustimer.widget

import android.content.Context
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.glance.GlanceId
import androidx.glance.GlanceModifier
import androidx.glance.GlanceTheme
import androidx.glance.LocalContext
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.GlanceAppWidgetReceiver
import androidx.glance.appwidget.provideContent
import androidx.glance.background
import androidx.glance.layout.Alignment
import androidx.glance.layout.Column
import androidx.glance.layout.fillMaxSize
import androidx.glance.layout.padding
import androidx.glance.semantics.contentDescription
import androidx.glance.semantics.semantics
import androidx.glance.text.FontWeight
import androidx.glance.text.Text
import androidx.glance.text.TextStyle
import androidx.glance.unit.ColorProvider
import com.jianwang.portfolio.focustimer.R

class FocusTimerWidget : GlanceAppWidget() {
    override suspend fun provideGlance(context: Context, id: GlanceId) {
        provideContent {
            GlanceTheme {
                WidgetContent()
            }
        }
    }
}

@Composable
private fun WidgetContent() {
    val context = LocalContext.current
    val snapshot = com.jianwang.portfolio.focustimer.data.TimerSessionStore(context).load()
    val left = snapshot?.let {
        val remaining = it.deadline?.minus(System.currentTimeMillis()) ?: it.remainingMillis
        ((remaining.coerceIn(0, it.remainingMillis) + 999) / 1000).toInt()
    } ?: 1500
    val phase = context.getString(
        when (snapshot?.phase?.name) {
            "SHORT_BREAK" -> R.string.phase_short_break
            "LONG_BREAK" -> R.string.phase_long_break
            else -> R.string.phase_focus
        }
    )
    val time = com.jianwang.portfolio.focustimer.domain.TimerMath.clockDisplay(left)
    val running = context.getString(if (snapshot?.deadline != null && left > 0) R.string.running else R.string.paused)
    val summary = context.getString(R.string.cd_widget, context.getString(R.string.app_name), time, context.getString(R.string.widget_phase_line, phase, running))
    Column(
        modifier = GlanceModifier
            .fillMaxSize()
            .background(ColorProvider(Color(0xFF143028)))
            .padding(16.dp)
            .semantics { contentDescription = summary },
        verticalAlignment = Alignment.CenterVertically,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(text = context.getString(R.string.app_name), style = TextStyle(color = ColorProvider(Color.White), fontSize = 14.sp))
        Text(
            text = time,
            style = TextStyle(color = ColorProvider(Color.White), fontSize = 32.sp, fontWeight = FontWeight.Bold)
        )
        Text(
            text = context.getString(R.string.widget_phase_line, phase, running),
            style = TextStyle(color = ColorProvider(Color(0xFFE8A838)), fontSize = 14.sp)
        )
    }
}

class FocusTimerWidgetReceiver : GlanceAppWidgetReceiver() {
    override val glanceAppWidget: GlanceAppWidget = FocusTimerWidget()
}
