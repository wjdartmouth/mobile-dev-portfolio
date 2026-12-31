package com.jianwang.portfolio.spotjournal

import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class EntryFlowTest {
    @get:Rule val ui = createAndroidComposeRule<MainActivity>()

    @Test fun savesAndReopens() {
        val title = "Lake-" + System.currentTimeMillis()
        val add = ui.activity.getString(R.string.cd_new_entry)
        ui.onNodeWithContentDescription(add).performClick()
        fun field(id: Int) = ui.onNode(hasSetTextAction() and hasText(ui.activity.getString(id)))
        field(R.string.title).performTextInput(title)
        ui.onNodeWithText(ui.activity.getString(R.string.save)).performClick()
        ui.waitUntil(15_000) {
            ui.onAllNodes(hasText(title) and !hasSetTextAction()).fetchSemanticsNodes().isNotEmpty()
        }
        ui.activityRule.scenario.recreate()
        // A recreated activity can publish semantics before its first visible frame.
        ui.waitUntil(15_000) { ui.onNodeWithText(title).isDisplayed() }
        ui.onNodeWithText(title).assertIsDisplayed()
        ui.onNodeWithText(title).performClick()
        field(R.string.title).assertTextContains(title)
    }
}
