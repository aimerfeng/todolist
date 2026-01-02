package com.premiumtodo.domain.model

/**
 * Represents the current viewport state for the canvas.
 * 
 * @property offsetX Horizontal offset of the viewport
 * @property offsetY Vertical offset of the viewport
 * @property scale Zoom scale factor (0.25 - 4.0)
 */
data class Viewport(
    val offsetX: Float,
    val offsetY: Float,
    val scale: Float
) {
    companion object {
        const val MIN_SCALE = 0.25f
        const val MAX_SCALE = 4.0f
        
        /**
         * Default viewport at origin with 100% scale.
         */
        val DEFAULT = Viewport(0f, 0f, 1f)
    }

    /**
     * Returns a new viewport with scale clamped to valid range.
     */
    fun withClampedScale(): Viewport {
        val clampedScale = scale.coerceIn(MIN_SCALE, MAX_SCALE)
        return if (clampedScale == scale) this else copy(scale = clampedScale)
    }

    /**
     * Converts the viewport to a bounding box representing the visible region.
     */
    fun toBoundingBox(screenWidth: Float, screenHeight: Float): BoundingBox {
        val scaledWidth = screenWidth / scale
        val scaledHeight = screenHeight / scale
        return BoundingBox(
            minX = offsetX,
            minY = offsetY,
            maxX = offsetX + scaledWidth,
            maxY = offsetY + scaledHeight
        )
    }
}
