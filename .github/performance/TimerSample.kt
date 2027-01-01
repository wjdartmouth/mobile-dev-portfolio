package com.jianwang.portfolio.focustimer

import android.os.SystemClock
import android.util.Log
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import org.junit.Rule
import org.junit.Test

class TimerSample {
    @get:Rule val ui = createAndroidComposeRule<MainActivity>()

    @Test fun startPauseReset() {
        val start = ui.onNodeWithContentDescription("Start")
        val pause = ui.onNodeWithContentDescription("Pause")
        val reset = ui.onNodeWithContentDescription("Reset timer")
        ui.waitUntil(15_000) { ui.onAllNodesWithContentDescription("Start").fetchSemanticsNodes().isNotEmpty() }
        repeat(6) { index ->
            reset.performClick()
            start.assertIsDisplayed()
            val before = SystemClock.elapsedRealtimeNanos()
            start.performClick()
            pause.assertIsDisplayed()
            val ms = (SystemClock.elapsedRealtimeNanos() - before) / 1_000_000.0
            Log.i("TimerSample", "SAMPLE $index $ms")
            pause.performClick()
            start.assertIsDisplayed()
        }
        reset.performClick()
    }
}
