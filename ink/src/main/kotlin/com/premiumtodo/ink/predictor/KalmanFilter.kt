package com.premiumtodo.ink.predictor

import kotlin.math.sqrt

/**
 * 1D Kalman filter for position and velocity estimation.
 * 
 * State vector: [position, velocity]
 * Measurement: position only
 * 
 * This filter estimates both position and velocity from noisy position measurements,
 * enabling prediction of future positions based on current velocity.
 */
class KalmanFilter(
    private val processNoise: Float = 0.01f,
    private val measurementNoise: Float = 0.1f
) {
    // State estimate [position, velocity]
    private var x = floatArrayOf(0f, 0f)
    
    // Error covariance matrix (2x2)
    private var p = arrayOf(
        floatArrayOf(1f, 0f),
        floatArrayOf(0f, 1f)
    )
    
    // Process noise covariance
    private val q = arrayOf(
        floatArrayOf(processNoise, 0f),
        floatArrayOf(0f, processNoise)
    )
    
    // Measurement noise
    private val r = measurementNoise
    
    // Measurement matrix H = [1, 0] (we only measure position)
    private val h = floatArrayOf(1f, 0f)
    
    private var lastTimestamp: Long = 0
    private var initialized = false
    
    /**
     * Reset the filter state.
     */
    fun reset() {
        x = floatArrayOf(0f, 0f)
        p = arrayOf(
            floatArrayOf(1f, 0f),
            floatArrayOf(0f, 1f)
        )
        lastTimestamp = 0
        initialized = false
    }
    
    /**
     * Update the filter with a new measurement.
     * 
     * @param measurement The measured position
     * @param timestamp Time of measurement in milliseconds
     * @return Pair of (estimated position, estimated velocity)
     */
    fun update(measurement: Float, timestamp: Long): Pair<Float, Float> {
        if (!initialized) {
            x[0] = measurement
            x[1] = 0f
            lastTimestamp = timestamp
            initialized = true
            return Pair(x[0], x[1])
        }
        
        // Calculate time delta in seconds
        val dt = (timestamp - lastTimestamp).coerceAtLeast(1) / 1000f
        lastTimestamp = timestamp
        
        // State transition matrix F
        val f = arrayOf(
            floatArrayOf(1f, dt),
            floatArrayOf(0f, 1f)
        )
        
        // Predict step
        // x_pred = F * x
        val xPred = floatArrayOf(
            f[0][0] * x[0] + f[0][1] * x[1],
            f[1][0] * x[0] + f[1][1] * x[1]
        )
        
        // P_pred = F * P * F^T + Q
        val pPred = multiplyAndAddQ(f, p, q)
        
        // Update step
        // Innovation: y = z - H * x_pred
        val y = measurement - (h[0] * xPred[0] + h[1] * xPred[1])
        
        // Innovation covariance: S = H * P_pred * H^T + R
        val s = h[0] * pPred[0][0] * h[0] + h[0] * pPred[0][1] * h[1] +
                h[1] * pPred[1][0] * h[0] + h[1] * pPred[1][1] * h[1] + r
        
        // Kalman gain: K = P_pred * H^T / S
        val k = floatArrayOf(
            (pPred[0][0] * h[0] + pPred[0][1] * h[1]) / s,
            (pPred[1][0] * h[0] + pPred[1][1] * h[1]) / s
        )
        
        // Update state: x = x_pred + K * y
        x[0] = xPred[0] + k[0] * y
        x[1] = xPred[1] + k[1] * y
        
        // Update covariance: P = (I - K * H) * P_pred
        p[0][0] = (1 - k[0] * h[0]) * pPred[0][0] - k[0] * h[1] * pPred[1][0]
        p[0][1] = (1 - k[0] * h[0]) * pPred[0][1] - k[0] * h[1] * pPred[1][1]
        p[1][0] = -k[1] * h[0] * pPred[0][0] + (1 - k[1] * h[1]) * pPred[1][0]
        p[1][1] = -k[1] * h[0] * pPred[0][1] + (1 - k[1] * h[1]) * pPred[1][1]
        
        return Pair(x[0], x[1])
    }

    
    /**
     * Predict future position based on current state.
     * 
     * @param dt Time delta in seconds for prediction
     * @return Predicted position
     */
    fun predict(dt: Float): Float {
        return x[0] + x[1] * dt
    }
    
    /**
     * Get current estimated velocity.
     */
    fun getVelocity(): Float = x[1]
    
    /**
     * Get current estimated position.
     */
    fun getPosition(): Float = x[0]
    
    /**
     * Get the uncertainty (standard deviation) of the position estimate.
     */
    fun getPositionUncertainty(): Float = sqrt(p[0][0])
    
    private fun multiplyAndAddQ(
        f: Array<FloatArray>,
        p: Array<FloatArray>,
        q: Array<FloatArray>
    ): Array<FloatArray> {
        // F * P
        val fp = arrayOf(
            floatArrayOf(
                f[0][0] * p[0][0] + f[0][1] * p[1][0],
                f[0][0] * p[0][1] + f[0][1] * p[1][1]
            ),
            floatArrayOf(
                f[1][0] * p[0][0] + f[1][1] * p[1][0],
                f[1][0] * p[0][1] + f[1][1] * p[1][1]
            )
        )
        
        // (F * P) * F^T + Q
        return arrayOf(
            floatArrayOf(
                fp[0][0] * f[0][0] + fp[0][1] * f[0][1] + q[0][0],
                fp[0][0] * f[1][0] + fp[0][1] * f[1][1] + q[0][1]
            ),
            floatArrayOf(
                fp[1][0] * f[0][0] + fp[1][1] * f[0][1] + q[1][0],
                fp[1][0] * f[1][0] + fp[1][1] * f[1][1] + q[1][1]
            )
        )
    }
}
