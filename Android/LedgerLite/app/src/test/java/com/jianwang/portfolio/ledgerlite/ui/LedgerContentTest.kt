package com.jianwang.portfolio.ledgerlite.ui

import com.jianwang.portfolio.ledgerlite.data.Expense
import java.util.Locale
import java.util.TimeZone
import org.junit.Assert.*
import org.junit.Test

class LedgerContentTest {
    private val tea = Expense("a", "Tea", 115, "FOOD", "", 0, 0)
    private val taxi = Expense("b", "Taxi", 1200, "TRANSPORT", "Station", 0, 0, "JPY")
    private val rows = prepareExpenses(
        listOf(tea, taxi, tea.copy(id = "c", amountCents = 5)), Locale.US, TimeZone.getTimeZone("UTC")
    )

    @Test fun alternatingCurrenciesRetainPrecisionInRowsAndChart() {
        val ledger = ledgerContent(rows, "", null, Locale.US)
        assertEquals(listOf("$1.15", "¥1,200", "$0.05"), ledger.rows.map { it.amount })
        assertEquals(listOf("USD", "JPY"), ledger.summaries.map { it.code })
        val usd = ledger.summaries.first()
        assertEquals(2, usd.count)
        assertEquals("$1.20", usd.amount)
        assertEquals(CategoryDisplay(120, "$1.20"), usd.categories["FOOD"])
        assertEquals(1200L, ledger.summaries.last().minor)
    }

    @Test fun filteringReusesRowsAndRecomputesOnlyVisibleTotals() {
        val filtered = ledgerContent(rows, "STATION", "TRANSPORT", Locale.US)
        assertSame(rows[1], filtered.rows.single())
        assertSame(taxi, filtered.rows.single().expense)
        assertEquals("JPY", filtered.summaries.single().code)
        assertEquals(LedgerContent(), ledgerContent(rows, "station", "FOOD", Locale.US))
    }

    @Test fun newSnapshotReplacesOldLabelsForTheSameId() {
        val updated = tea.copy(amountCents = 930)
        val row = prepareExpenses(listOf(updated), Locale.US, TimeZone.getTimeZone("America/Los_Angeles")).single()
        assertEquals("$9.30", row.amount)
        assertNotEquals(rows.first().date, row.date)
    }
}
