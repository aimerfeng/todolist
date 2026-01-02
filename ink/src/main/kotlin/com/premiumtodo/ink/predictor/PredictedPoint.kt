package com.premiumtodo.ink.predictor

/**
 * Represents a point in a stroke, either actual or predicted.
 * 
 * @property x X coordinate of the point
 * @property y Y coordinate of the point
 * @property pressure Stylus pressure (0.0 to 1.0)
 * @property tiltX Tilt angle on X axis (-1.0 to 1.0)
 * @property tiltY Tilt angle on Y axis (-1.0 to 1.0)
 * @property timestamp Time when the point was recorded/predicted
 * @property isPredicted true if this is a predicted point, false if actual
 */
data class PredictedPoint(
    val x: Float,
    val y: Float,
    val pressure: Float,
    val tiltX: Float,
    val tiltY: Float,
    val timestamp: Long,
    val isPredicted: Boolean
)
