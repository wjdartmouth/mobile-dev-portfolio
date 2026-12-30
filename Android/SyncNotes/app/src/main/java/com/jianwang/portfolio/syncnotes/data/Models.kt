package com.jianwang.portfolio.syncnotes.data

import java.util.UUID
import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "notes")
data class NoteEntity(
    @PrimaryKey val id: String,
    val title: String,
    val body: String,
    val createdAt: Long,
    val updatedAt: Long,
    val isPinned: Boolean,
    val revision: Int,
    val isDeleted: Boolean,
    val remoteId: String?,
    @androidx.room.ColumnInfo(defaultValue = "''") val mutationId: String = UUID.randomUUID().toString(),
    @androidx.room.ColumnInfo(defaultValue = "1") val pending: Boolean = true
)
