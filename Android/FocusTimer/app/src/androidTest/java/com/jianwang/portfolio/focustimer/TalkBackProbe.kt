package com.jianwang.portfolio.focustimer

import android.app.UiAutomation
import android.os.ParcelFileDescriptor
import android.os.SystemClock
import android.util.Log
import android.view.accessibility.AccessibilityNodeInfo
import androidx.test.platform.app.InstrumentationRegistry
import org.junit.Assume.assumeTrue
import org.junit.Test

/** Optional probe for the disposable portfolio emulator. Never run on user data. */
class TalkBackProbe {
    @Test fun inspectSwipeFocus() {
        assumeTrue(InstrumentationRegistry.getArguments().getString("portfolioProbe") == "true")
        val automation = InstrumentationRegistry.getInstrumentation()
            .getUiAutomation(UiAutomation.FLAG_DONT_SUPPRESS_ACCESSIBILITY_SERVICES)

        fun shell(command: String) {
            val descriptor = automation.executeShellCommand(command)
            ParcelFileDescriptor.AutoCloseInputStream(descriptor).use { it.readBytes() }
        }

        for (app in listOf("focustimer", "ledgerlite", "pulseweather", "spotjournal", "syncnotes")) {
            val pkg = "com.jianwang.portfolio.$app"
            shell("am start -W -n $pkg/.MainActivity")
            SystemClock.sleep(1500)
            val labels = mutableListOf<String>()
            for (direction in listOf("220 900 850 900", "220 900 850 900", "220 900 850 900", "850 900 220 900")) {
                if (automation.rootInActiveWindow?.packageName != pkg) break
                shell("input touchscreen swipe $direction 180")
                SystemClock.sleep(750)
                val focus = automation.findFocus(AccessibilityNodeInfo.FOCUS_ACCESSIBILITY)
                if (focus?.packageName == pkg) {
                    labels += (focus.contentDescription ?: focus.text ?: focus.className).toString()
                }
            }
            Log.i("PortfolioProbe", "$app focus after swipes = $labels")
        }
    }
}
