package com.jianwang.portfolio.syncnotes.sync

class LocalNoteSyncService : NoteSyncing {
    override val mode: SyncMode = SyncMode.LOCAL_ONLY
    override suspend fun accountStatus(): AccountSyncStatus = AccountSyncStatus.DISABLED
    override suspend fun push(note: RemoteNote): RemoteNote = error("Local only")
    override suspend fun fetchChanges(): List<RemoteNote> = emptyList()
}
