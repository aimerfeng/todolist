package com.premiumtodo.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Room entity representing a notebook.
 */
@Entity(tableName = "notebooks")
data class NotebookEntity(
    @PrimaryKey
    val id: String,
    val name: String,
    val coverColor: Int,
    val createdAt: Long
)
