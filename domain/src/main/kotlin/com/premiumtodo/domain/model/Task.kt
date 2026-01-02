package com.premiumtodo.domain.model

import java.time.Instant
import java.time.LocalDate

/**
 * Domain model representing a task created from handwriting.
 */
data class Task(
    val id: String,
    val checkboxStrokeId: String,
    val descriptionStrokeIds: List<String>,
    val canvasPosition: PointF,
    val isCompleted: Boolean,
    val isImportant: Boolean,
    val dueDate: LocalDate?,
    val createdAt: Instant,
    val completedAt: Instant?,
    val notebookId: String,
    val pageId: String
)
