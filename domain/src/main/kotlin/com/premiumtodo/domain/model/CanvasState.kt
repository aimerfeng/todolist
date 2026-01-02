package com.premiumtodo.domain.model

/**
 * Represents the complete state of the canvas.
 */
data class CanvasState(
    val strokes: List<Stroke>,
    val viewport: Viewport,
    val canUndo: Boolean,
    val canRedo: Boolean
) {
    companion object {
        /**
         * Empty canvas state with default viewport.
         */
        val EMPTY = CanvasState(
            strokes = emptyList(),
            viewport = Viewport.DEFAULT,
            canUndo = false,
            canRedo = false
        )
    }
}
