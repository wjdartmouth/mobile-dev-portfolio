package com.jianwang.portfolio.spotjournal.ui

import android.app.Application
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.jianwang.portfolio.spotjournal.R
import com.jianwang.portfolio.spotjournal.SpotJournalApp
import com.jianwang.portfolio.spotjournal.data.JournalEntry
import com.jianwang.portfolio.spotjournal.data.LocationHelper
import com.jianwang.portfolio.spotjournal.data.PhotoStore
import com.jianwang.portfolio.spotjournal.domain.JournalDraft
import com.jianwang.portfolio.spotjournal.domain.JournalQuery
import java.util.Locale
import java.util.TimeZone
import java.util.UUID
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch

data class EditorState(
    val id: String? = null,
    val title: String = "",
    val note: String = "",
    val photoPath: String? = null,
    val latitude: Double? = null,
    val longitude: Double? = null,
    val placeLabel: String? = null,
    val locating: Boolean = false,
    val saving: Boolean = false,
    val error: String? = null
)

class JournalViewModel(app: Application) : AndroidViewModel(app) {
    private val dao = (app as SpotJournalApp).database.journal()
    private val photos = PhotoStore(app)
    private val location = LocationHelper(app)

    private val query = MutableStateFlow("")
    val searchQuery: StateFlow<String> = query.asStateFlow()

    internal fun rows(locale: Locale, zone: TimeZone) = dao.observeAll()
        .map { prepareEntries(it, locale, zone) }
        .combine(query) { rows, raw ->
            JournalQuery.filter(rows, raw, { it.entry.title }, { it.entry.note }, { it.entry.placeLabel })
        }
        .flowOn(Dispatchers.Default)

    private val _editor = MutableStateFlow(EditorState())
    val editor: StateFlow<EditorState> = _editor.asStateFlow()

    fun setQuery(q: String) { query.value = q }

    fun startNew() {
        _editor.value = EditorState()
        captureLocation()
    }

    fun edit(entry: JournalEntry) {
        _editor.value = EditorState(
            id = entry.id,
            title = entry.title,
            note = entry.note,
            photoPath = entry.photoPath,
            latitude = entry.latitude,
            longitude = entry.longitude,
            placeLabel = entry.placeLabel
        )
    }

    fun updateTitle(v: String) { _editor.value = _editor.value.copy(title = v) }
    fun updateNote(v: String) { _editor.value = _editor.value.copy(note = v) }

    fun onPickedPhoto(uri: Uri) {
        viewModelScope.launch {
            val path = photos.persistFromUri(uri)
            _editor.value = _editor.value.copy(photoPath = path)
        }
    }

    fun onCapturedPhoto(filePath: String) {
        _editor.value = _editor.value.copy(photoPath = filePath)
    }

    fun createCaptureUri(): Pair<java.io.File, Uri> = photos.createCaptureUri()

    fun captureLocation() {
        viewModelScope.launch {
            _editor.value = _editor.value.copy(locating = true, error = null)
            val loc = location.current()
            _editor.value = if (loc != null) {
                _editor.value.copy(
                    locating = false,
                    latitude = loc.lat,
                    longitude = loc.lng,
                    placeLabel = loc.label
                )
            } else {
                _editor.value.copy(locating = false, error = getApplication<Application>().getString(R.string.error_location))
            }
        }
    }

    fun save(onDone: () -> Unit) {
        viewModelScope.launch {
            val e = _editor.value
            if (!JournalDraft.canSave(e.title, e.note, e.photoPath != null)) {
                _editor.value = e.copy(error = getApplication<Application>().getString(R.string.error_empty))
                return@launch
            }
            _editor.value = e.copy(saving = true)
            val now = System.currentTimeMillis()
            val id = e.id ?: UUID.randomUUID().toString()
            val existing = e.id?.let { dao.get(it) }
            dao.upsert(
                JournalEntry(
                    id = id,
                    title = JournalDraft.resolvedTitle(e.title, getApplication<Application>().getString(R.string.untitled_spot)),
                    note = e.note,
                    photoPath = e.photoPath,
                    latitude = e.latitude,
                    longitude = e.longitude,
                    placeLabel = e.placeLabel,
                    createdAt = existing?.createdAt ?: now,
                    updatedAt = now
                )
            )
            _editor.value = e.copy(saving = false)
            onDone()
        }
    }

    fun delete(entry: JournalEntry) {
        viewModelScope.launch {
            photos.delete(entry.photoPath)
            dao.delete(entry)
        }
    }

    fun hasLocationPermission(): Boolean = location.hasPermission()
}
