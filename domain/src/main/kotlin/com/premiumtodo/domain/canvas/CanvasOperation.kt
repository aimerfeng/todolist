package com.premiumtodo.domain.canvas

import com.premiumtodo.domain.model.Stroke

/**
 * Sealed class representing canvas operations for undo/redo functionality.
 * 
 * Requirements: 13.1, 13.4, 13.5
 */
sealed class CanvasOperation {
    /**
     * Operation representing adding a stroke.
     */
    data class AddStroke(val stroke: Stroke) : CanvasOperation()

    /**
     * Operation representing removing a stroke.
     */
    data class RemoveStroke(val stroke: Stroke) : CanvasOperation()

    /**
     * Returns the inverse operation for undo/redo.
     */
    fun inverse(): CanvasOperation = when (this) {
        is AddStroke -> RemoveStroke(stroke)
        is RemoveStroke -> AddStroke(stroke)
    }
}
