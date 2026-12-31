package com.jianwang.portfolio.syncnotes.sync

import android.content.Context
import com.google.firebase.FirebaseApp
import com.google.firebase.FirebaseOptions
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Source
import com.jianwang.portfolio.syncnotes.BuildConfig
import com.jianwang.portfolio.syncnotes.domain.NoteConflictPolicy
import kotlinx.coroutines.tasks.await

class FirestoreNoteSyncService(context: Context) : NoteSyncing {
    override val mode = SyncMode.FIRESTORE
    private val owner = context.getSharedPreferences("notes_owner", Context.MODE_PRIVATE)
    private val app = FirebaseApp.initializeApp(context, FirebaseOptions.Builder()
        .setProjectId(BuildConfig.PROJECT_ID).setApplicationId(BuildConfig.FIREBASE_APP_ID)
        .setApiKey(BuildConfig.WEB_KEY).build(), "notes")
    private val auth = FirebaseAuth.getInstance(app)
    private val db = FirebaseFirestore.getInstance(app)

    init {
        if (BuildConfig.USE_EMULATOR) {
            auth.useEmulator("10.0.2.2", 9099)
            db.useEmulator("10.0.2.2", 8081)
        }
    }

    override suspend fun signIn(email: String, password: String) {
        val user = checkNotNull(auth.signInWithEmailAndPassword(email, password).await().user)
        val key = BuildConfig.PROJECT_ID + "/" + user.uid
        if (owner.getString("account", key) != key) {
            auth.signOut()
            error("Local notes belong to a different account")
        }
        owner.edit().putString("account", key).apply()
    }

    override suspend fun accountStatus(): AccountSyncStatus {
        val id = auth.currentUser?.uid ?: return AccountSyncStatus.NO_ACCOUNT
        return if (owner.getString("account", null) == BuildConfig.PROJECT_ID + "/" + id)
            AccountSyncStatus.AVAILABLE else AccountSyncStatus.NO_ACCOUNT
    }

    private fun collection() = db.collection("users").document(checkNotNull(auth.currentUser?.uid)).collection("notes")

    private fun decode(doc: DocumentSnapshot) = RemoteNote(
        doc.id, checkNotNull(doc.getString("title")), checkNotNull(doc.getString("body")),
        checkNotNull(doc.getLong("createdAt")), checkNotNull(doc.getLong("updatedAt")),
        checkNotNull(doc.getBoolean("isPinned")), Math.toIntExact(checkNotNull(doc.getLong("revision"))),
        checkNotNull(doc.getBoolean("isDeleted")), checkNotNull(doc.getString("mutationId"))
    )

    override suspend fun fetchChanges() = collection().get(Source.SERVER).await().documents.map(::decode)

    override suspend fun push(note: RemoteNote): RemoteNote {
        val ref = collection().document(note.id)
        return db.runTransaction { tx ->
            val doc = tx.get(ref)
            if (doc.exists()) {
                val existing = decode(doc)
                if (!NoteConflictPolicy.shouldPreferRemote(existing.version, note.version)) {
                    return@runTransaction existing
                }
            }
            tx.set(ref, mapOf("title" to note.title, "body" to note.body, "createdAt" to note.createdAt,
                "updatedAt" to note.updatedAt, "isPinned" to note.isPinned, "revision" to note.revision,
                "isDeleted" to note.isDeleted, "mutationId" to note.mutationId))
            note
        }.await()
    }
}
