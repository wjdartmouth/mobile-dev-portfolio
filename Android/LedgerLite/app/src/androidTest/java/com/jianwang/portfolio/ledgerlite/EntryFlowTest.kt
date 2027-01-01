package com.jianwang.portfolio.ledgerlite

import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.test.ext.junit.runners.AndroidJUnit4
import kotlinx.coroutines.flow.first
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class EntryFlowTest {
    @get:Rule val ui = createAndroidComposeRule<MainActivity>()

    @Test fun savesAndReopens() {
        val title = "Expense-" + System.currentTimeMillis()
        val add = ui.activity.getString(R.string.cd_add)
        ui.onNodeWithContentDescription(add).performClick()
        fun field(id: Int) = ui.onNode(hasSetTextAction() and hasText(ui.activity.getString(id)))
        field(R.string.field_title).performTextInput(title)
        field(R.string.field_amount).performTextInput("1.15")
        ui.onNodeWithText(ui.activity.getString(R.string.save)).performClick()
        ui.waitUntil(15_000) {
            ui.onAllNodes(hasText(title) and !hasSetTextAction()).fetchSemanticsNodes().isNotEmpty()
        }
        ui.activityRule.scenario.recreate()
        // A recreated activity can publish semantics before its first visible frame.
        ui.waitUntil(15_000) { ui.onNodeWithText(title).isDisplayed() }
        ui.onNodeWithText(title).assertIsDisplayed()
        val app = ui.activity.application as LedgerLiteApp
        val row = kotlinx.coroutines.runBlocking { app.database.expenses().observeAll().first() }
            .single { it.title == title }
        org.junit.Assert.assertEquals(115L, row.amountCents)
        org.junit.Assert.assertEquals("USD", row.currency)
    }
}
