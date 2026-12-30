package com.jianwang.portfolio.syncnotes.data

import com.jianwang.portfolio.syncnotes.domain.NoteConflictPolicy
import com.jianwang.portfolio.syncnotes.domain.NoteVersion
import com.jianwang.portfolio.syncnotes.sync.*
import java.util.UUID
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

class NoteRepository(private val dao: NoteDao, private val syncFactory: (SyncMode) -> NoteSyncing) {
    private val local = Mutex()
    private val reconciliation = Mutex()
    private var sync = syncFactory(SyncMode.LOCAL_ONLY)
    fun observe() = dao.observeActive()
    fun switchMode(mode: SyncMode) { sync = syncFactory(mode) }
    suspend fun accountStatus() = sync.accountStatus()
    suspend fun signIn(email: String, password: String) = sync.signIn(email, password)

    suspend fun upsert(title: String, body: String, existingId: String?, pinned: Boolean, untitled: String) =
        local.withLock {
            val old = existingId?.let { checkNotNull(dao.get(it)) }
            check(old?.isDeleted != true)
            val text = title.ifBlank { untitled }
            if (old != null && old.title == text && old.body == body && old.isPinned == pinned) return@withLock old
            val now = System.currentTimeMillis()
            val note = NoteEntity(existingId ?: UUID.randomUUID().toString(), text, body,
                old?.createdAt ?: now, now, pinned, (old?.revision ?: 0) + 1, false, old?.remoteId,
                UUID.randomUUID().toString(), true)
            dao.upsert(note)
            note
        }

    suspend fun delete(note: NoteEntity) = local.withLock {
        val current = dao.get(note.id) ?: return@withLock
        if (!current.isDeleted) dao.upsert(current.copy(isDeleted = true, title = "", body = "",
            updatedAt = System.currentTimeMillis(), revision = current.revision + 1,
            mutationId = UUID.randomUUID().toString(), pending = true))
    }

    suspend fun togglePin(note: NoteEntity, untitled: String) = local.withLock {
        val old = dao.get(note.id) ?: return@withLock
        if (!old.isDeleted) dao.upsert(old.copy(isPinned = !old.isPinned, revision = old.revision + 1,
            updatedAt = System.currentTimeMillis(), mutationId = UUID.randomUUID().toString(), pending = true))
    }

    private suspend fun merge(value: RemoteNote) = local.withLock {
        val old = dao.get(value.id)
        val version = old?.let { NoteVersion(it.revision, it.updatedAt, it.isDeleted, it.mutationId) }
        if (NoteConflictPolicy.shouldPreferRemote(version, value.version)) {
            dao.upsert(NoteEntity(value.id, value.title, value.body, value.createdAt, value.updatedAt,
                value.isPinned, value.revision, value.isDeleted, value.id, value.mutationId, false))
        } else if (old != null && old.pending && version == value.version && old.mutationId.isNotEmpty()) {
            dao.upsert(old.copy(pending = false, remoteId = value.id))
        }
    }

    suspend fun syncNow(): AccountSyncStatus = reconciliation.withLock {
        val backend = sync
        try {
            val status = backend.accountStatus()
            if (status != AccountSyncStatus.AVAILABLE) return@withLock status
            backend.fetchChanges().forEach { merge(it) }
            for (note in dao.all().filter { it.pending }) {
                if (backend !== sync) return@withLock AccountSyncStatus.DISABLED
                val winner = backend.push(RemoteNote(note.id, note.title, note.body, note.createdAt,
                    note.updatedAt, note.isPinned, note.revision, note.isDeleted, note.mutationId))
                merge(winner)
            }
            if (dao.all().any { it.pending }) AccountSyncStatus.PENDING else AccountSyncStatus.SYNCED
        } catch (cancelled: CancellationException) {
            throw cancelled
        } catch (_: Exception) {
            AccountSyncStatus.FAILED
        }
    }
}
