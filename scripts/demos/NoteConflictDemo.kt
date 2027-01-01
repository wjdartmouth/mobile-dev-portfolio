package com.jianwang.portfolio.syncnotes

import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.room.Room
import com.jianwang.portfolio.syncnotes.data.*
import com.jianwang.portfolio.syncnotes.domain.NoteConflictPolicy
import com.jianwang.portfolio.syncnotes.sync.*
import kotlinx.coroutines.runBlocking
import org.junit.Rule
import org.junit.Test

/** Two repositories, two Room stores, one simulated server. Only A is on screen. */
class NoteConflictDemo {
    @get:Rule val ui = createAndroidComposeRule<MainActivity>()

    private class Server : NoteSyncing {
        override val mode = SyncMode.FIRESTORE
        override suspend fun accountStatus() = AccountSyncStatus.AVAILABLE
        private var current: RemoteNote? = null
        override suspend fun fetchChanges() = listOfNotNull(current)
        override suspend fun push(note: RemoteNote): RemoteNote {
            if (NoteConflictPolicy.shouldPreferRemote(current?.version, note.version)) current = note
            return checkNotNull(current)
        }
    }

    private fun show(body: String) {
        ui.waitUntil(15_000) { ui.onNodeWithText(body).isDisplayed() }
        android.util.Log.i("DemoCue", body)
        Thread.sleep(4000)
    }

    @Test fun reconcile() {
        val app = ui.activity.application as SyncNotesApp
        val server = Server()
        val a = NoteRepository(app.database.notes()) { server }
        val other = Room.inMemoryDatabaseBuilder(app, AppDatabase::class.java).build()
        try {
            val b = NoteRepository(other.notes()) { server }
            runBlocking {
                val title = "読書会の集合場所"
                val first = a.upsert(title, "10時・駅前", null, false, title)
                check(a.syncNow() == AccountSyncStatus.SYNCED)
                check(b.syncNow() == AccountSyncStatus.SYNCED)
                show(first.body)
                val local = a.upsert(title, "10時・図書館", first.id, false, title)
                check(local.pending && local.revision == 2)
                b.upsert(title, "10時・公園", first.id, false, title)
                val remote = b.upsert(title, "11時・公園", first.id, false, title)
                check(b.syncNow() == AccountSyncStatus.SYNCED)
                show(local.body)
                repeat(2) { check(a.syncNow() == AccountSyncStatus.SYNCED) }
                val winner = checkNotNull(app.database.notes().get(first.id))
                check(winner == other.notes().get(first.id) && !winner.pending && winner.revision == 3)
                show(remote.body)
                ui.onNodeWithText(title).performClick()
                ui.waitUntil(10_000) { ui.onNode(hasSetTextAction() and hasText(remote.body)).isDisplayed() }
                Thread.sleep(3500)
            }
        } finally {
            other.close()
        }
    }
}
