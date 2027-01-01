package com.jianwang.portfolio.ledgerlite.ui

import com.jianwang.portfolio.ledgerlite.data.Expense
import com.jianwang.portfolio.ledgerlite.data.toLedgerLine
import com.jianwang.portfolio.ledgerlite.domain.LedgerAnalytics
import com.jianwang.portfolio.ledgerlite.domain.Money
import java.text.DateFormat
import java.text.NumberFormat
import java.util.Currency
import java.util.Date
import java.util.Locale
import java.util.TimeZone

internal data class ExpenseDisplay(val expense: Expense, val date: String, val amount: String)
internal data class CategoryDisplay(val minor: Long, val amount: String)
internal data class CurrencySummary(
    val code: String,
    val count: Int,
    val minor: Long,
    val amount: String,
    val categories: Map<String, CategoryDisplay>
)
internal data class LedgerContent(
    val rows: List<ExpenseDisplay> = emptyList(),
    val summaries: List<CurrencySummary> = emptyList()
)

// NumberFormat is mutable. Keep one instance per currency within a single worker pass.
private class Amounts(private val locale: Locale) {
    private val formats = mutableMapOf<String, NumberFormat>()

    fun format(minor: Long, code: String): String {
        val value = Money.major(minor, code)
        val formatter = formats.getOrPut(code) {
            NumberFormat.getCurrencyInstance(locale).apply {
                currency = Currency.getInstance(code)
                minimumFractionDigits = value.scale()
                maximumFractionDigits = value.scale()
            }
        }
        return formatter.format(value)
    }
}

internal fun prepareExpenses(expenses: List<Expense>, locale: Locale, zone: TimeZone): List<ExpenseDisplay> {
    val dates = DateFormat.getDateInstance(DateFormat.MEDIUM, locale).apply { timeZone = zone }
    val amounts = Amounts(locale)
    return expenses.map {
        ExpenseDisplay(it, dates.format(Date(it.spentAt)), amounts.format(it.amountCents, it.currency))
    }
}

internal fun ledgerContent(
    rows: List<ExpenseDisplay>, query: String, category: String?, locale: Locale
): LedgerContent {
    val lines = LedgerAnalytics.filter(rows.map { it.expense.toLedgerLine() }, query, category)
    val ids = lines.mapTo(mutableSetOf()) { it.id }
    val amounts = Amounts(locale)
    val summaries = LedgerAnalytics.groups(lines).map { (code, group) ->
        val total = LedgerAnalytics.totalCents(group)
        val categories = LedgerAnalytics.categoryTotals(group).associate {
            it.category to CategoryDisplay(it.totalCents, amounts.format(it.totalCents, code))
        }
        CurrencySummary(code, group.size, total, amounts.format(total, code), categories)
    }
    return LedgerContent(rows.filter { it.expense.id in ids }, summaries)
}
