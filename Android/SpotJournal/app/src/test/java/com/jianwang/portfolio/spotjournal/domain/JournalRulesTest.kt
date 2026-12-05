package com.jianwang.portfolio.spotjournal.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class JournalRulesTest {
    @Test
    fun saveAllowsTitleOrNoteOrPhotoAndRejectsABlankDraft() {
        assertFalse(JournalDraft.canSave("  ", "", false))
        assertFalse(JournalDraft.canSave("", " \n", false))
        assertTrue(JournalDraft.canSave("Park", "", false))
        assertTrue(JournalDraft.canSave("", "A short note", false))
        assertTrue(JournalDraft.canSave(" ", " ", true))
    }

    @Test
    fun blankTitleUsesTheFallbackAndARealTitleIsKept() {
        assertEquals("無題のスポット", JournalDraft.resolvedTitle("  ", "無題のスポット"))
        assertEquals("Untitled spot", JournalDraft.resolvedTitle("", "Untitled spot"))
        assertEquals("  Park  ", JournalDraft.resolvedTitle("  Park  ", "Untitled spot"))
    }

    @Test
    fun blankQueryKeepsOrderAndSearchMatchesTitleNoteOrPlace() {
        val entries = listOf(
            row("park", "Morning", "Quiet", "Yoyogi Park"),
            row("cafe", "COFFEE", "Espresso", null),
            row("other", "Train", "Delay", "Shibuya")
        )
        assertEquals(listOf("park", "cafe", "other"), ids(JournalQuery.filter(entries, "  ", Row::title, Row::note, Row::place)))
        assertEquals(listOf("park"), ids(JournalQuery.filter(entries, " yoyogi ", Row::title, Row::note, Row::place)))
        assertEquals(listOf("cafe"), ids(JournalQuery.filter(entries, "ESPRESSO", Row::title, Row::note, Row::place)))
        assertEquals(listOf("cafe"), ids(JournalQuery.filter(entries, "coffee", Row::title, Row::note, Row::place)))
        assertEquals(emptyList<String>(), ids(JournalQuery.filter(entries, "kyoto", Row::title, Row::note, Row::place)))
        assertFalse(JournalQuery.matches("A", "B", null, "missing"))
    }

    @Test
    fun pinRequiresBothCoordinatesAndKeepsZero() {
        assertFalse(JournalPin.hasCoordinate(null, null))
        assertFalse(JournalPin.hasCoordinate(35.6, null))
        assertFalse(JournalPin.hasCoordinate(null, 139.7))
        assertTrue(JournalPin.hasCoordinate(0.0, 0.0))
        assertTrue(JournalPin.hasCoordinate(35.6, 139.7))
    }

    private data class Row(val id: String, val title: String, val note: String, val place: String?)

    private fun row(id: String, title: String, note: String, place: String?) =
        Row(id, title, note, place)

    private fun ids(rows: List<Row>) = rows.map { it.id }
}
