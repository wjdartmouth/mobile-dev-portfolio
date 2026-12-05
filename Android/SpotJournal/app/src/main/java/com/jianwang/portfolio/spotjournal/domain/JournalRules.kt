package com.jianwang.portfolio.spotjournal.domain

/**
 * Android save rule: a spot can be stored when it has a title, a note, or a photo.
 * A blank title is replaced with the localized untitled fallback at save time.
 * This is not the iOS rule (iOS requires a trimmed title).
 */
object JournalDraft {
    fun canSave(title: String, note: String, hasPhoto: Boolean): Boolean =
        title.isNotBlank() || note.isNotBlank() || hasPhoto

    fun resolvedTitle(title: String, untitledFallback: String): String =
        if (title.isBlank()) untitledFallback else title
}

/**
 * Case-insensitive substring match on title, note, or place.
 * A blank or whitespace query keeps the list unchanged, including its order.
 */
object JournalQuery {
    fun <T> filter(
        entries: List<T>,
        rawQuery: String,
        title: (T) -> String,
        note: (T) -> String,
        placeLabel: (T) -> String?
    ): List<T> {
        val query = rawQuery.trim()
        if (query.isEmpty()) return entries
        return entries.filter { matches(title(it), note(it), placeLabel(it), query) }
    }

    fun matches(title: String, note: String, placeLabel: String?, query: String): Boolean {
        if (query.isEmpty()) return true
        return title.contains(query, ignoreCase = true) ||
            note.contains(query, ignoreCase = true) ||
            (placeLabel?.contains(query, ignoreCase = true) == true)
    }
}

/** A map pin exists only when both coordinates are stored. Zero is a real coordinate. */
object JournalPin {
    fun hasCoordinate(latitude: Double?, longitude: Double?): Boolean =
        latitude != null && longitude != null
}
