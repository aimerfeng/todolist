package com.premiumtodo.data.local.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

/**
 * Room entity representing a stroke (handwriting).
 * 
 * Uses binary storage for point data to optimize performance:
 * - pointsBlob: Binary serialized stroke points (6 floats per point = 24 bytes)
 * - Bounding box columns enable spatial indexing for efficient viewport queries
 */
@Entity(
    tableName = "strokes",
    indices = [
        Index(value = ["pageId"]),
        Index(value = ["minX", "maxX"]),  // Spatial index X axis
        Index(value = ["minY", "maxY"])   // Spatial index Y axis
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
data class StrokeEntity(
    @PrimaryKey
    val id: String,
    val pageId: String,
    val brushId: String,
    val color: Int,
    
    // Binary storage for stroke points (Protocol Buffers or ByteArray)
    @ColumnInfo(typeAffinity = ColumnInfo.BLOB)
    val pointsBlob: ByteArray,
    
    // Bounding box for spatial indexing
    val minX: Float,
    val minY: Float,
    val maxX: Float,
    val maxY: Float,
    
    val createdAt: Long
) {
    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (javaClass != other?.javaClass) return false

        other as StrokeEntity

        if (id != other.id) return false
        if (pageId != other.pageId) return false
        if (brushId != other.brushId) return false
        if (color != other.color) return false
        if (!pointsBlob.contentEquals(other.pointsBlob)) return false
        if (minX != other.minX) return false
        if (minY != other.minY) return false
        if (maxX != other.maxX) return false
        if (maxY != other.maxY) return false
        if (createdAt != other.createdAt) return false

        return true
    }

    override fun hashCode(): Int {
        var result = id.hashCode()
        result = 31 * result + pageId.hashCode()
        result = 31 * result + brushId.hashCode()
        result = 31 * result + color
        result = 31 * result + pointsBlob.contentHashCode()
        result = 31 * result + minX.hashCode()
        result = 31 * result + minY.hashCode()
        result = 31 * result + maxX.hashCode()
        result = 31 * result + maxY.hashCode()
        result = 31 * result + createdAt.hashCode()
        return result
    }
}
