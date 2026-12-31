package com.jianwang.portfolio.focustimer

import android.Manifest
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.rule.GrantPermissionRule
import org.junit.Rule
import org.junit.Test
import org.junit.rules.RuleChain
import org.junit.rules.TestRule
import org.junit.runner.RunWith

/**
 * Launches Focus Timer and checks the focus phase label is on the first screen.
 * The label is read from resources, so the assertion follows the device locale.
 */
@RunWith(AndroidJUnit4::class)
class FocusTimerSmokeTest {
    private val compose = createAndroidComposeRule<MainActivity>()

    @get:Rule
    val chain: TestRule = RuleChain
        .outerRule(GrantPermissionRule.grant(Manifest.permission.POST_NOTIFICATIONS))
        .around(compose)

    @Test
    fun showsFocusPhaseOnLaunch() {
        val phase = compose.activity.getString(R.string.phase_focus)
        compose.waitUntil(15_000) { compose.onAllNodesWithText(phase).fetchSemanticsNodes().isNotEmpty() }
        compose.onNodeWithText(phase).assertIsDisplayed()
        val start = compose.activity.getString(R.string.cd_start)
        val pause = compose.activity.getString(R.string.cd_pause)
        val reset = compose.activity.getString(R.string.cd_reset)
        compose.onNodeWithContentDescription(start).performClick()
        compose.waitUntil(8_000) { compose.onAllNodesWithText("25:00").fetchSemanticsNodes().isEmpty() }
        compose.onNodeWithContentDescription(pause).performClick()
        compose.onNodeWithContentDescription(start).assertIsDisplayed()
        compose.onNodeWithContentDescription(reset).performClick()
        compose.onNodeWithText("25:00").assertIsDisplayed()
    }
}
