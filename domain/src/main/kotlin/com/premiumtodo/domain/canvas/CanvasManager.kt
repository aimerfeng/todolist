package com.premiumtodo.domain.canvas

import com.premiumtodo.domain.model.BoundingBox
import com.premiumtodo.domain.model.CanvasState
import com.premiumtodo.domain.model.Stroke
import com.premiumtodo.domain.model.Viewport
import kotlinx.coroutines.flow.StateFlow

/**
 * Interface for managing canvas operations including strokes, viewport, and undo/redo.
 * 
 * Requirements: 6.1, 6.2, 13.1, 13.4, 13.5
 */
interface CanvasManager {
    /**
     * Current canvas state as a StateFlow.
     */
    val canvasState: StateFlow<CanvasState>

    /**
     * Current page ID being edited.
     */
    val currentPageId: String?

    /**
     * Initialize the canvas manager for a specific page.
     * @param pageId The page to load
     */
    suspend fun loadPage(pageId: String)

    /**
     * Add a stroke to the canvas.
     * @param stroke The stroke to add
     */
    suspend fun addStroke(stroke: Stroke)

    /**
     * Remove a stroke from the canvas.
     * @param strokeId The ID of the stroke to remove
     */
    suspend fun removeStroke(strokeId: String)

    /**
     * Set the viewport (zoom and pan).
     * Scale will be clamped to [0.25, 4.0] range.
     * @param viewport The new viewport state
     */
    fun setViewport(viewport: Viewport)

    /**
     * Get strokes within a specific region (for efficient rendering).
     * Uses spatial indexing for performance on infinite canvas.
     * @param region The bounding box region to query
     * @return List of strokes intersecting the region
     */
    suspend fun getStrokesInRegion(region: BoundingBox): List<Stroke>

    /**
     * Undo the last operation.
     * @return true if undo was successful, false if nothing to undo
     */
    suspend fun undo(): Boolean

    /**
     * Redo the last undone operation.
     * @return true if redo was successful, false if nothing to redo
     */
    suspend fun redo(): Boolean

    /**
     * Clear the undo/redo history.
     */
    fun clearHistory()

    /**
     * Get the number of operations that can be undone.
     */
    fun getUndoCount(): Int

    /**
     * Get the number of operations that can be redone.
     */
    fun getRedoCount(): Int
}
