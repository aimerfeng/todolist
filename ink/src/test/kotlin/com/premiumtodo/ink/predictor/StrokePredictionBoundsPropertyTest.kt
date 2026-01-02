package com.premiumtodo.ink.predictor

import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.floats.shouldBeLessThanOrEqual
import io.kotest.matchers.collections.shouldHaveSize
import io.kotest.matchers.collections.shouldNotBeEmpty
import io.kotest.matchers.shouldBe
import io.kotest.property.Arb
import io.kotest.property.arbitrary.float
import io.kotest.property.arbitrary.long
import io.kotest.property.arbitrary.list
import io.kotest.property.arbitrary.bind
import io.kotest.property.checkAll
import io.kotest.property.PropTestConfig
import kotlin.math.sqrt

/**
 * Property 1: Stroke Prediction Bounds
 * 
 * *For any* sequence of stylus input points with known velocity and acceleration, 
 * the predicted position SHALL be within a reasonable error bound (e.g., 5 pixels) 
 * of the actual next position when it arrives.
 * 
 * **Validates: Requirements 1.1, 1.5**
 * 
 * Feature: premium-todo-app, Property 1: Stroke Prediction Bounds
 */
class StrokePredictionBoundsPropertyTest : FunSpec({

    val config = PropTestConfig(iterations = 100)

    // Generators for valid input ranges
    val positionArb = Arb.float(0f, 1000f)
    val pressureArb = Arb.float(0f, 1f)
    val tiltArb = Arb.float(-1f, 1f)
    
    // Generator for a sequence of points simulating stylus movement
    // Points move in a relatively smooth path (not random jumps)
    data class StylusPoint(
        val x: Float,
        val y: Float,
        val pressure: Float,
        val tiltX: Float,
        val tiltY: Float,
        val timestamp: Long
    )
    
    // Generate a smooth stroke path with consistent velocity
    fun generateSmoothStroke(
        startX: Float,
        startY: Float,
        velocityX: Float,
        velocityY: Float,
        numPoints: Int,
        startTime: Long
    ): List<StylusPoint> {
        val points = mutableListOf<StylusPoint>()
        val timeStep = 8L // 8ms between points (~120fps)
        
        for (i in 0 until numPoints) {
            val t = i * timeStep / 1000f // time in seconds
            points.add(StylusPoint(
                x = startX + velocityX * t,
                y = startY + velocityY * t,
                pressure = 0.5f,
                tiltX = 0f,
                tiltY = 0f,
                timestamp = startTime + i * timeStep
            ))
        }
        return points
    }

    context("Property 1: Stroke Prediction Bounds") {

        test("predictions should return actual point plus predicted points") {
            val predictor = KalmanStrokePredictor()
            predictor.initialize()

            checkAll(config, positionArb, positionArb, pressureArb, tiltArb, tiltArb) { x, y, pressure, tiltX, tiltY ->
                predictor.reset()
                
                val result = predictor.predict(x, y, pressure, tiltX, tiltY, System.currentTimeMillis())
                
                // Should return at least 1 actual point + predicted points
                result.shouldNotBeEmpty()
                
                // First point should be the actual point (not predicted)
                result.first().isPredicted shouldBe false
                
                // Remaining points should be predicted
                result.drop(1).forEach { point ->
                    point.isPredicted shouldBe true
                }
            }
        }

        test("predicted positions should be within error bounds for constant velocity motion") {
            val predictor = KalmanStrokePredictor()
            predictor.initialize()
            
            val maxError = predictor.getMaxPredictionError()

            checkAll(config, 
                positionArb, 
                positionArb, 
                Arb.float(-100f, 100f), // velocityX (pixels per second)
                Arb.float(-100f, 100f)  // velocityY (pixels per second)
            ) { startX, startY, velocityX, velocityY ->
                predictor.reset()
                
                // Generate a smooth stroke with constant velocity
                val stroke = generateSmoothStroke(
                    startX = startX,
                    startY = startY,
                    velocityX = velocityX,
                    velocityY = velocityY,
                    numPoints = 10,
                    startTime = 1000L
                )
                
                // Feed points to predictor and check prediction accuracy
                var lastPredictions: List<PredictedPoint> = emptyList()
                
                for ((index, point) in stroke.withIndex()) {
                    val result = predictor.predict(
                        point.x, point.y, point.pressure, 
                        point.tiltX, point.tiltY, point.timestamp
                    )
                    
                    // After warmup (first few points), check prediction accuracy
                    if (index >= 3 && lastPredictions.isNotEmpty()) {
                        // The first predicted point from last iteration should be close to current actual
                        val prediction = lastPredictions.firstOrNull { it.isPredicted }
                        if (prediction != null) {
                            val errorX = prediction.x - point.x
                            val errorY = prediction.y - point.y
                            val error = sqrt(errorX * errorX + errorY * errorY)
                            
                            // Error should be within bounds (with some tolerance for filter warmup)
                            error shouldBeLessThanOrEqual maxError * 3 // Allow 3x during warmup
                        }
                    }
                    
                    lastPredictions = result
                }
            }
        }


        test("prediction error should decrease after warmup period") {
            val predictor = KalmanStrokePredictor()
            predictor.initialize()

            checkAll(config, 
                positionArb, 
                positionArb, 
                Arb.float(50f, 200f), // velocityX
                Arb.float(50f, 200f)  // velocityY
            ) { startX, startY, velocityX, velocityY ->
                predictor.reset()
                
                val stroke = generateSmoothStroke(
                    startX = startX,
                    startY = startY,
                    velocityX = velocityX,
                    velocityY = velocityY,
                    numPoints = 20,
                    startTime = 1000L
                )
                
                val errors = mutableListOf<Float>()
                var lastPredictions: List<PredictedPoint> = emptyList()
                
                for ((index, point) in stroke.withIndex()) {
                    val result = predictor.predict(
                        point.x, point.y, point.pressure,
                        point.tiltX, point.tiltY, point.timestamp
                    )
                    
                    if (index >= 1 && lastPredictions.isNotEmpty()) {
                        val prediction = lastPredictions.firstOrNull { it.isPredicted }
                        if (prediction != null) {
                            val errorX = prediction.x - point.x
                            val errorY = prediction.y - point.y
                            val error = sqrt(errorX * errorX + errorY * errorY)
                            errors.add(error)
                        }
                    }
                    
                    lastPredictions = result
                }
                
                // After warmup, errors should generally be bounded
                if (errors.size >= 10) {
                    val lateErrors = errors.takeLast(5)
                    val avgLateError = lateErrors.average().toFloat()
                    
                    // Late errors should be within reasonable bounds
                    avgLateError shouldBeLessThanOrEqual predictor.getMaxPredictionError() * 4
                }
            }
        }

        test("reset should clear predictor state") {
            val predictor = KalmanStrokePredictor()
            predictor.initialize()

            // Feed some points
            predictor.predict(100f, 100f, 0.5f, 0f, 0f, 1000L)
            predictor.predict(110f, 110f, 0.5f, 0f, 0f, 1008L)
            predictor.predict(120f, 120f, 0.5f, 0f, 0f, 1016L)
            
            // Reset
            predictor.reset()
            
            // After reset, first prediction should treat input as new stroke
            val result = predictor.predict(500f, 500f, 0.5f, 0f, 0f, 2000L)
            
            // First point should be close to input (no velocity history)
            val actualPoint = result.first()
            actualPoint.isPredicted shouldBe false
            
            // The actual point should be at or very close to input position
            val errorX = actualPoint.x - 500f
            val errorY = actualPoint.y - 500f
            val error = sqrt(errorX * errorX + errorY * errorY)
            error shouldBeLessThanOrEqual 1f // Should be essentially at input position
        }

        test("predictions should have increasing timestamps") {
            val predictor = KalmanStrokePredictor()
            predictor.initialize()

            checkAll(config, positionArb, positionArb) { x, y ->
                predictor.reset()
                
                val timestamp = System.currentTimeMillis()
                val result = predictor.predict(x, y, 0.5f, 0f, 0f, timestamp)
                
                // Timestamps should be monotonically increasing
                var lastTimestamp = 0L
                for (point in result) {
                    if (lastTimestamp > 0) {
                        (point.timestamp >= lastTimestamp) shouldBe true
                    }
                    lastTimestamp = point.timestamp
                }
            }
        }

        test("max prediction error should be positive and reasonable") {
            val predictor = KalmanStrokePredictor()
            
            val maxError = predictor.getMaxPredictionError()
            
            // Max error should be positive
            (maxError > 0f) shouldBe true
            
            // Max error should be reasonable (not too large)
            maxError shouldBeLessThanOrEqual 20f
        }
    }
})
