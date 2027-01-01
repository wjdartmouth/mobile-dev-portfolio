package com.jianwang.portfolio.spotjournal.ui

import com.jianwang.portfolio.spotjournal.data.JournalEntry
import java.text.DateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone
import org.junit.Assert.*
import org.junit.Test

class JournalRowTest {
    private val first = JournalEntry("a", "Lake", "", "photo.jpg", 0.0, 0.0, "Park", 0, 90000000)
    private val utc = TimeZone.getTimeZone("UTC")

    @Test fun rowsKeepIdentityAndShowCreationTimeAfterEdits() {
        val other = first.copy(id = "b", photoPath = null, updatedAt = 0)
        val rows = prepareEntries(listOf(first, other), Locale.US, utc)
        assertSame(first, rows[0].entry)
        assertSame(other, rows[1].entry)
        assertEquals(rows[1].date, rows[0].date)
        assertTrue(prepareEntries(emptyList(), Locale.US, utc).isEmpty())
    }

    @Test fun displayFollowsLocaleAndTimeZone() {
        val tokyo = TimeZone.getTimeZone("Asia/Tokyo")
        val format = DateFormat.getDateTimeInstance(DateFormat.MEDIUM, DateFormat.SHORT, Locale.JAPAN)
        format.timeZone = tokyo
        val japanese = prepareEntries(listOf(first), Locale.JAPAN, tokyo).single()
        assertEquals(format.format(Date(0)), japanese.date)
        assertNotEquals(japanese.date, prepareEntries(listOf(first), Locale.US, tokyo).single().date)
        assertNotEquals(japanese.date, prepareEntries(listOf(first), Locale.JAPAN, utc).single().date)
    }
}
