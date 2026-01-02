package com.premiumtodo.data.local.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

/**
 * Room entity for storing OCR content with spatial information.
 * This is the content table that backs the FTS index.
 */
@Entity(
    tableName = "ocr_content",
    indices = [
        Index(value = ["pageId"]),
        Index(value = ["minX", "maxX"]),
        Index(value = ["minY", "maxY"])
    ],
    foreignKeys = [
        ForeignKey(
            entity = PageEntity::class,
            parentColumns = ["id"],
            childColumns = ["pageId"],
            onDelete = ForeignKey.CASCADE
        )
    ]
)
data class OcrContentEntity(
    @PrimaryKey
    val id: String,
    val pageId: String,
    val text: String,
    val minX: Float,
    val minY: Float,
    val maxX: Float,
    val maxY: Float,
    val strokeIdsJson: String,
    val confidence: Float,
    val createdAt: Long
)
