package com.premiumtodo.ink.predictor

import javax.inject.Inject
import javax.inject.Singleton
import kotlin.math.abs
import kotlin.math.sqrt

/**
 * Kalman filter-based stroke predictor implementation.
 * 
 * Uses separate Kalman filters for X and Y coordinates to predict
 * stylus position 1-2 frames ahead, reducing perceived latency.
 * 
 * The predictor also implements error correction by smoothly adjusting
 * predictions when actual points arrive.
 * 
 * Requirements: 1.1, 1.5, 1.6
 */
@Singleton
class KalmanStrokePredictor @Inject constructor() : StrokePredictor {
    
    companion object {
        // Prediction parameters
        private const val PREDICTION_FRAMES = 2
        private const val FRAME_TIME_MS = 8L // ~120fps
        private const val MAX_PREDICTION_ERROR_PIXELS = 5f
        
        // Kalman filter tuning
        private const val PROCESS_NOISE = 0.005f
        private const val MEASUREMENT_NOISE = 0.05f
        
        // Error correction parameters
        private const val ERROR_CORRECTION_FACTOR = 0.3f
        private const val MAX_VELOCITY_CHANGE = 1000f // pixels per second
    }
    
    private var xFilter = KalmanFilter(PROCESS_NOISE, MEASUREMENT_NOISE)
    private var yFilter = KalmanFilter(PROCESS_NOISE, MEASUREMENT_NOISE)
    
    // Store last predicted points for error correction
    private var lastPredictions = mutableListOf<PredictedPoint>()
    private var lastActualPoint: PredictedPoint? = null
    
    // Accumulated error for correction
    private var accumulatedErrorX = 0f
    private var accumulatedErrorY = 0f
    
    private var initialized = false
    
    override fun initialize() {
        reset()
        initialized = true
    }
    
    override fun predict(
        x: Float,
        y: Float,
        pressure: Float,
        tiltX: Float,
        tiltY: Float,
        timestamp: Long
    ): List<PredictedPoint> {
        if (!initialized) {
            initialize()
        }
        
        // Calculate prediction error from last prediction
        calculateAndCorrectError(x, y)
        
        // Update Kalman filters with new measurement
        val (estX, velX) = xFilter.update(x, timestamp)
        val (estY, velY) = yFilter.update(y, timestamp)
        
        val result = mutableListOf<PredictedPoint>()
        
        // Add the actual point (with Kalman-smoothed position)
        val actualPoint = PredictedPoint(
            x = estX,
            y = estY,
            pressure = pressure,
            tiltX = tiltX,
            tiltY = tiltY,
            timestamp = timestamp,
            isPredicted = false
        )
        result.add(actualPoint)
        lastActualPoint = actualPoint
        
        // Generate predicted points for future frames
        lastPredictions.clear()
        for (frame in 1..PREDICTION_FRAMES) {
            val dt = (frame * FRAME_TIME_MS) / 1000f
            
            // Predict future position
            var predX = xFilter.predict(dt)
            var predY = yFilter.predict(dt)
            
            // Apply error correction to predictions
            predX -= accumulatedErrorX * ERROR_CORRECTION_FACTOR * frame
            predY -= accumulatedErrorY * ERROR_CORRECTION_FACTOR * frame
            
            // Clamp prediction to reasonable bounds
            val maxDelta = MAX_PREDICTION_ERROR_PIXELS * frame
            predX = predX.coerceIn(estX - maxDelta, estX + maxDelta)
            predY = predY.coerceIn(estY - maxDelta, estY + maxDelta)
            
            // Interpolate pressure and tilt (assume constant for short predictions)
            val predictedPoint = PredictedPoint(
                x = predX,
                y = predY,
                pressure = pressure,
                tiltX = tiltX,
                tiltY = tiltY,
                timestamp = timestamp + frame * FRAME_TIME_MS,
                isPredicted = true
            )
            result.add(predictedPoint)
            lastPredictions.add(predictedPoint)
        }
        
        return result
    }

    
    override fun reset() {
        xFilter = KalmanFilter(PROCESS_NOISE, MEASUREMENT_NOISE)
        yFilter = KalmanFilter(PROCESS_NOISE, MEASUREMENT_NOISE)
        lastPredictions.clear()
        lastActualPoint = null
        accumulatedErrorX = 0f
        accumulatedErrorY = 0f
    }
    
    override fun getMaxPredictionError(): Float = MAX_PREDICTION_ERROR_PIXELS
    
    /**
     * Calculate prediction error and update accumulated error for correction.
     * 
     * This implements smooth error correction as per Requirement 1.6:
     * "WHEN prediction error occurs, THE Ink_Engine SHALL smoothly correct 
     * the stroke path without visible artifacts"
     */
    private fun calculateAndCorrectError(actualX: Float, actualY: Float) {
        if (lastPredictions.isEmpty() || lastActualPoint == null) {
            return
        }
        
        // Find the prediction that corresponds to this actual point
        // (the first predicted point from the last prediction)
        val prediction = lastPredictions.firstOrNull() ?: return
        
        // Calculate error
        val errorX = prediction.x - actualX
        val errorY = prediction.y - actualY
        
        // Update accumulated error with exponential smoothing
        accumulatedErrorX = accumulatedErrorX * 0.7f + errorX * 0.3f
        accumulatedErrorY = accumulatedErrorY * 0.7f + errorY * 0.3f
        
        // Clamp accumulated error to prevent runaway correction
        val maxError = MAX_PREDICTION_ERROR_PIXELS * 2
        accumulatedErrorX = accumulatedErrorX.coerceIn(-maxError, maxError)
        accumulatedErrorY = accumulatedErrorY.coerceIn(-maxError, maxError)
    }
    
    /**
     * Get the current prediction error magnitude.
     * Useful for debugging and testing.
     */
    fun getCurrentPredictionError(): Float {
        return sqrt(accumulatedErrorX * accumulatedErrorX + accumulatedErrorY * accumulatedErrorY)
    }
    
    /**
     * Get the current estimated velocity magnitude.
     * Useful for adaptive prediction.
     */
    fun getCurrentVelocity(): Float {
        val vx = xFilter.getVelocity()
        val vy = yFilter.getVelocity()
        return sqrt(vx * vx + vy * vy)
    }
}
