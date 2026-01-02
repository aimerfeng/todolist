package com.premiumtodo.domain.model

/**
 * Domain model representing a handwritten stroke.
 * 
 * @property color ARGB color value as Int
 */
data class Stroke(
    val id: String,
    val pageId: String,
    val points: List<StrokePoint>,
    val brushId: String,
    val color: Int,
    val boundingBox: BoundingBox,
    val createdAt: Long
) {
    companion object {
        /**
         * Creates a Stroke with auto-calculated bounding box.
         */
        fun create(
            id: String,
            pageId: String,
            points: List<StrokePoint>,
            brushId: String,
            color: Int,
            createdAt: Long
        ): Stroke {
            return Stroke(
                id = id,
                pageId = pageId,
                points = points,
                brushId = brushId,
                color = color,
                boundingBox = BoundingBox.fromPoints(points),
                createdAt = createdAt
            )
        }
    }
}
