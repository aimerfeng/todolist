package com.premiumtodo.data.local.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

/**
 * Room entity representing a page within a notebook.
 */
@Entity(
    tableName = "pages",
    indices = [Index(value = ["notebookId"])],
    foreignKeys = [
        ForeignKey(
            entity = NotebookEntity::class,
            parentColumns = ["id"],
            childColumns = ["notebookId"],
            onDelete = ForeignKey.CASCADE
        )
    ]
)
data class PageEntity(
    @PrimaryKey
    val id: String,
    val notebookId: String,
    val paperType: String,
    val orderIndex: Int,
    val thumbnailPath: String?,
    val createdAt: Long
)
