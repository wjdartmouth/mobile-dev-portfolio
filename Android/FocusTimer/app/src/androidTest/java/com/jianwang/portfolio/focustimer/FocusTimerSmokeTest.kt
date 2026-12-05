package com.jianwang.portfolio.focustimer

import android.Manifest
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithText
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
        compose.onNodeWithText(phase).assertIsDisplayed()
    }
}
