package com.jianwang.portfolio.syncnotes.domain

import com.jianwang.portfolio.syncnotes.data.*
import com.jianwang.portfolio.syncnotes.sync.*
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.runBlocking
import org.junit.Assert.*
import org.junit.Test

class SyncRecoveryTest {
    private class Store : NoteDao {
        val rows = mutableMapOf<String, NoteEntity>()
        override fun observeActive() = flowOf(rows.values.filterNot { it.isDeleted })
        override suspend fun all() = rows.values.toList()
        override suspend fun get(id: String) = rows[id]
        override suspend fun upsert(note: NoteEntity) { rows[note.id] = note }
        override suspend fun upsertAll(notes: List<NoteEntity>) = notes.forEach { upsert(it) }
    }

    private class Remote : NoteSyncing {
        override val mode = SyncMode.FIRESTORE
        override suspend fun accountStatus() = AccountSyncStatus.AVAILABLE
        var current: RemoteNote? = null
        var fail = false
        var writes = 0
        var duringWrite: suspend () -> Unit = {}
        override suspend fun fetchChanges() = listOfNotNull(current, current)
        override suspend fun push(note: RemoteNote): RemoteNote {
            writes++
            check(!fail)
            duringWrite()
            if (NoteConflictPolicy.shouldPreferRemote(current?.version, note.version)) current = note
            return current!!
        }
    }

    @Test fun staleClientAndRetriedDelete() = runBlocking {
        val cloud = Remote()
        val first = Store()
        val second = Store()
        fun client(store: Store) = NoteRepository(store) { cloud }
        val a = client(first)
        val b = client(second)
        val note = a.upsert("Tokyo", "", null, false, "")
        first.upsert(note.copy(revision = 5))
        second.upsert(note.copy(revision = 3, title = "stale", mutationId = "old"))
        a.syncNow()
        b.syncNow()
        assertEquals(5, second.get(note.id)!!.revision)
        assertEquals(1, cloud.writes)
        b.delete(second.get(note.id)!!)
        cloud.fail = true
        assertEquals(AccountSyncStatus.FAILED, b.syncNow())
        assertTrue(second.get(note.id)!!.pending)
        cloud.fail = false
        client(second).syncNow()
        a.syncNow()
        assertTrue(first.get(note.id)!!.isDeleted)
        assertFalse(second.get(note.id)!!.pending)
        assertEquals(3, cloud.writes)
    }

    @Test fun lateAcknowledgementCannotClearNewerEdit() = runBlocking {
        val store = Store()
        val cloud = Remote()
        val client = NoteRepository(store) { cloud }
        val note = client.upsert("first", "", null, false, "")
        cloud.duringWrite = { client.upsert("second", "", note.id, false, "") }
        assertEquals(AccountSyncStatus.PENDING, client.syncNow())
        assertTrue(store.get(note.id)!!.pending)
        assertEquals("second", store.get(note.id)!!.title)
    }
}
