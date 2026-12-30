package com.jianwang.portfolio.syncnotes.sync

import com.jianwang.portfolio.syncnotes.R

enum class SyncMode { LOCAL_ONLY, FIRESTORE }

enum class AccountSyncStatus {
    CHECKING, AVAILABLE, NO_ACCOUNT, DISABLED, FAILED, PENDING, SYNCED;

    val labelRes: Int
        get() = when (this) {
            CHECKING -> R.string.status_checking
            AVAILABLE -> R.string.status_available
            NO_ACCOUNT -> R.string.status_no_account
            DISABLED -> R.string.status_disabled
            PENDING -> R.string.status_pending
            SYNCED -> R.string.status_synced
            FAILED -> R.string.status_failed
        }
}

data class RemoteNote(
    val id: String,
    val title: String,
    val body: String,
    val createdAt: Long,
    val updatedAt: Long,
    val isPinned: Boolean,
    val revision: Int,
    val isDeleted: Boolean,
    val mutationId: String
) {
    val version get() = com.jianwang.portfolio.syncnotes.domain.NoteVersion(revision, updatedAt, isDeleted, mutationId)
}

interface NoteSyncing {
    val mode: SyncMode
    suspend fun accountStatus(): AccountSyncStatus
    suspend fun signIn(email: String, password: String) { error("Cloud unavailable") }
    suspend fun push(note: RemoteNote): RemoteNote
    suspend fun fetchChanges(): List<RemoteNote>
}
