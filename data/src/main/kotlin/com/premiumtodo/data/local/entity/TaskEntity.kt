package com.premiumtodo.data.local.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

/**
 * Room entity representing a task created from handwriting.
 */
@Entity(
    tableName = "tasks",
    indices = [
        Index(value = ["pageId"]),
        Index(value = ["notebookId"]),
        Index(value = ["isCompleted"]),
        Index(value = ["dueDate"])
    ],
    foreignKeys = [
        ForeignKey(
            entity = PageEntity::class,
            parentColumns = ["id"],
            childColumns = ["pageId"],
            onDelete = ForeignKey.CASCADE
        ),
        ForeignKey(
            entity = NotebookEntity::class,
            parentColumns = ["id"],
            childColumns = ["notebookId"],
            onDelete = ForeignKey.CASCADE
        )
    ]
)
data class TaskEntity(
    @PrimaryKey
    val id: String,
    val checkboxStrokeId: String,
    val descriptionStrokeIdsJson: String,  // JSON array of stroke IDs
    val canvasX: Float,
    val canvasY: Float,
    val isCompleted: Boolean,
    val isImportant: Boolean,
    val dueDate: Long?,
    val createdAt: Long,
    val completedAt: Long?,
    val notebookId: String,
    val pageId: String
)
