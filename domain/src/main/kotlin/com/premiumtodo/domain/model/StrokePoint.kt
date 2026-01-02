package com.premiumtodo.domain.model

/**
 * Represents a single point in a stroke with pressure and tilt data.
 */
data class StrokePoint(
    val x: Float,
    val y: Float,
    val pressure: Float,
    val tiltX: Float,
    val tiltY: Float,
    val timestamp: Long
)
