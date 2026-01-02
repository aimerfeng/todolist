package com.premiumtodo.domain.model

/**
 * Represents a rectangular bounding box for spatial queries.
 */
data class BoundingBox(
    val minX: Float,
    val minY: Float,
    val maxX: Float,
    val maxY: Float
) {
    /**
     * Checks if this bounding box intersects with another.
     */
    fun intersects(other: BoundingBox): Boolean {
        return maxX >= other.minX && minX <= other.maxX &&
               maxY >= other.minY && minY <= other.maxY
    }

    /**
     * Checks if this bounding box contains a point.
     */
    fun contains(x: Float, y: Float): Boolean {
        return x >= minX && x <= maxX && y >= minY && y <= maxY
    }

    companion object {
        /**
         * Empty bounding box at origin.
         */
        val EMPTY = BoundingBox(0f, 0f, 0f, 0f)

        /**
         * Creates a bounding box from a list of stroke points.
         */
        fun fromPoints(points: List<StrokePoint>): BoundingBox {
            if (points.isEmpty()) {
                return EMPTY
            }
            return BoundingBox(
                minX = points.minOf { it.x },
                minY = points.minOf { it.y },
                maxX = points.maxOf { it.x },
                maxY = points.maxOf { it.y }
            )
        }
    }
}
