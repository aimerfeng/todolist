package com.premiumtodo.domain.model

/**
 * Domain model representing a page within a notebook.
 */
data class Page(
    val id: String,
    val notebookId: String,
    val paperType: PaperType,
    val orderIndex: Int,
    val thumbnailPath: String?,
    val createdAt: Long
)
