package com.premiumtodo.ink.predictor

/**
 * Interface for stroke prediction using Kalman filter algorithm.
 * 
 * The predictor uses stylus velocity and acceleration to predict
 * the next 1-2 frames ahead, reducing perceived latency during writing.
 * 
 * Requirements: 1.1, 1.5
 */
interface StrokePredictor {
    /**
     * Initialize the predictor with default parameters.
     */
    fun initialize()
    
    /**
     * Input a new touch point and get predicted points.
     * 
     * @param x X coordinate of the touch point
     * @param y Y coordinate of the touch point
     * @param pressure Stylus pressure (0.0 to 1.0)
     * @param tiltX Tilt angle on X axis (-1.0 to 1.0)
     * @param tiltY Tilt angle on Y axis (-1.0 to 1.0)
     * @param timestamp Time of the touch event in milliseconds
     * @return List of points including the actual point and predicted points
     */
    fun predict(
        x: Float,
        y: Float,
        pressure: Float,
        tiltX: Float,
        tiltY: Float,
        timestamp: Long
    ): List<PredictedPoint>
    
    /**
     * Reset the predictor state when a stroke ends.
     * Should be called when the stylus is lifted.
     */
    fun reset()
    
    /**
     * Get the maximum prediction error bound in pixels.
     * Predicted points should be within this distance of actual points.
     */
    fun getMaxPredictionError(): Float
}
