package com.premiumtodo.data.local.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.premiumtodo.data.local.entity.StrokeEntity
import kotlinx.coroutines.flow.Flow

/**
 * Data Access Object for stroke operations.
 * Includes spatial query support for efficient viewport rendering.
 */
@Dao
interface StrokeDao {

    @Query("SELECT * FROM strokes WHERE pageId = :pageId ORDER BY createdAt ASC")
    fun getStrokesByPageFlow(pageId: String): Flow<List<StrokeEntity>>

    @Query("SELECT * FROM strokes WHERE pageId = :pageId ORDER BY createdAt ASC")
    suspend fun getStrokesByPage(pageId: String): List<StrokeEntity>

    @Query("SELECT * FROM strokes WHERE id = :id")
    suspend fun getStrokeById(id: String): StrokeEntity?

    /**
     * Efficient spatial query - returns only strokes intersecting the viewport region.
     * Uses indexed bounding box columns to avoid full table scan.
     */
    @Query("""
        SELECT * FROM strokes 
        WHERE pageId = :pageId 
          AND maxX >= :left AND minX <= :right 
          AND maxY >= :top AND minY <= :bottom
        ORDER BY createdAt ASC
    """)
    suspend fun getStrokesInRegion(
        pageId: String,
        left: Float,
        top: Float,
        right: Float,
        bottom: Float
    ): List<StrokeEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertStroke(stroke: StrokeEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertStrokes(strokes: List<StrokeEntity>)

    @Delete
    suspend fun deleteStroke(stroke: StrokeEntity)

    @Query("DELETE FROM strokes WHERE id = :id")
    suspend fun deleteStrokeById(id: String)

    @Query("DELETE FROM strokes WHERE pageId = :pageId")
    suspend fun deleteStrokesByPage(pageId: String)
}
