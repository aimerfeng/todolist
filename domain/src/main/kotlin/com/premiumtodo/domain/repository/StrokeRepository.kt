package com.premiumtodo.domain.repository

import com.premiumtodo.domain.model.BoundingBox
import com.premiumtodo.domain.model.Stroke
import kotlinx.coroutines.flow.Flow

/**
 * Repository interface for stroke data operations.
 */
interface StrokeRepository {
    /**
     * Get all strokes for a page.
     */
    fun getStrokesByPage(pageId: String): Flow<List<Stroke>>

    /**
     * Get strokes within a specific region (for viewport rendering).
     */
    suspend fun getStrokesInRegion(pageId: String, region: BoundingBox): List<Stroke>

    /**
     * Get a single stroke by ID.
     */
    suspend fun getStrokeById(strokeId: String): Stroke?

    /**
     * Insert a new stroke.
     */
    suspend fun insertStroke(stroke: Stroke)

    /**
     * Insert multiple strokes.
     */
    suspend fun insertStrokes(strokes: List<Stroke>)

    /**
     * Update an existing stroke.
     */
    suspend fun updateStroke(stroke: Stroke)

    /**
     * Delete a stroke by ID.
     */
    suspend fun deleteStroke(strokeId: String)

    /**
     * Delete all strokes for a page.
     */
    suspend fun deleteStrokesByPage(pageId: String)
}
