package com.jianwang.portfolio.spotjournal.ui

import com.jianwang.portfolio.spotjournal.data.JournalEntry
import java.text.DateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone

internal data class JournalRow(val entry: JournalEntry, val date: String)

internal fun prepareEntries(entries: List<JournalEntry>, locale: Locale, zone: TimeZone): List<JournalRow> {
    val dates = DateFormat.getDateTimeInstance(DateFormat.MEDIUM, DateFormat.SHORT, locale)
        .apply { timeZone = zone }
    return entries.map { JournalRow(it, dates.format(Date(it.createdAt))) }
}
