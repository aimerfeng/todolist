package com.premiumtodo.data.local.entity

import androidx.room.Entity
import androidx.room.Fts4

/**
 * FTS4 virtual table for full-text search on OCR content.
 * 
 * Note: Using FTS4 instead of FTS5 for broader compatibility.
 * The content is stored in OcrContentEntity and this table
 * provides the full-text search index.
 */
@Entity(tableName = "ocr_index")
@Fts4(contentEntity = OcrContentEntity::class)
data class OcrIndexEntity(
    val text: String
)
