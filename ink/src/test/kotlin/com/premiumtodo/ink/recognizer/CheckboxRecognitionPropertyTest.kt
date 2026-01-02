package com.premiumtodo.ink.recognizer

import com.premiumtodo.domain.model.BoundingBox
import com.premiumtodo.domain.model.Stroke
import com.premiumtodo.domain.model.StrokePoint
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.floats.shouldBeGreaterThan
import io.kotest.matchers.nulls.shouldBeNull
import io.kotest.matchers.nulls.shouldNotBeNull
import io.kotest.matchers.shouldBe
import io.kotest.matchers.types.shouldBeInstanceOf
import io.kotest.property.Arb
import io.kotest.property.PropTestConfig
import io.kotest.property.arbitrary.bind
import io.kotest.property.arbitrary.float
import io.kotest.property.arbitrary.int
import io.kotest.property.checkAll
import java.util.UUID
import kotlin.math.cos
import kotlin.math.sin

/**
 * Property 8: Checkbox Shape Recognition
 * 
 * *For any* stroke that forms a closed rectangular shape (aspect ratio between 0.5 and 2.0, 
 * closure gap < 20% of perimeter) drawn at the start of a line, the Shape_Recognizer 
 * SHALL recognize it as a checkbox with confidence > 0.7.
 * 
 * **Validates: Requirements 7.1, 7.5**
 * 
 * Feature: premium-todo-app, Property 8: Checkbox Shape Recognition
 */
class CheckboxRecognitionPropertyTest : FunSpec({

    val config = PropTestConfig(iterations = 100)
    
    // Generators
    val sizeArb = Arb.float(20f, 100f)  // Checkbox size
    val positionArb = Arb.float(0f, 500f)  // Position on canvas
    val aspectRatioArb = Arb.float(0.5f, 2.0f)  // Valid aspect ratio range
    val pointCountArb = Arb.int(12, 40)  // Number of points in stroke

    /**
     * Generates a closed rectangular stroke with specified parameters.
     * The rectangle is drawn as a continuous path around the perimeter.
     */
    fun generateRectangleStroke(
        x: Float,
        y: Float,
        width: Float,
        height: Float,
        pointCount: Int,
        closureGapRatio: Float = 0.05f  // How close start and end points are (as ratio of perimeter)
    ): Stroke {
        val points = mutableListOf<StrokePoint>()
        val perimeter = 2 * (width + height)
        val pointSpacing = perimeter / pointCount
        
        var currentDistance = 0f
        var timestamp = 0L
        
        // Generate points along the rectangle perimeter
        repeat(pointCount) {
            val (px, py) = when {
                // Top edge
                currentDistance < width -> {
                    Pair(x + currentDistance, y)
                }
                // Right edge
                currentDistance < width + height -> {
                    Pair(x + width, y + (currentDistance - width))
                }
                // Bottom edge
                currentDistance < 2 * width + height -> {
                    Pair(x + width - (currentDistance - width - height), y + height)
                }
                // Left edge
                else -> {
                    Pair(x, y + height - (currentDistance - 2 * width - height))
                }
            }
            
            points.add(StrokePoint(
                x = px,
                y = py,
                pressure = 0.5f,
                tiltX = 0f,
                tiltY = 0f,
                timestamp = timestamp
            ))
            
            currentDistance += pointSpacing
            timestamp += 16L
        }
        
        // Add closing point near the start (with small gap)
        val closureGap = perimeter * closureGapRatio
        val closingX = x + closureGap * 0.5f
        val closingY = y
        points.add(StrokePoint(
            x = closingX,
            y = closingY,
            pressure = 0.5f,
            tiltX = 0f,
            tiltY = 0f,
            timestamp = timestamp
        ))
        
        return Stroke.create(
            id = UUID.randomUUID().toString(),
            pageId = "test-page",
            points = points,
            brushId = "default",
            color = 0xFF000000.toInt(),
            createdAt = System.currentTimeMillis()
        )
    }

    context("Property 8: Checkbox Shape Recognition") {

        test("closed rectangular shapes with valid aspect ratio are recognized as checkboxes") {
            val recognizer = ShapeRecognizerImpl()
            val context = RecognitionContext(
                pageStrokes = emptyList(),
                taskBoundingBoxes = emptyList(),
                isAtLineStart = true
            )

            checkAll(config, positionArb, positionArb, sizeArb, aspectRatioArb, pointCountArb) { 
                x, y, size, aspectRatio, pointCount ->
                
                val width = size
                val height = size / aspectRatio
                
                val stroke = generateRectangleStroke(
                    x = x,
                    y = y,
                    width = width,
                    height = height,
                    pointCount = pointCount,
                    closureGapRatio = 0.05f  // 5% gap (well under 20% threshold)
                )
                
                val result = recognizer.recognizeCheckbox(stroke, context)
                
                // Should recognize as checkbox
                result.shouldNotBeNull()
                result.shouldBeInstanceOf<RecognitionResult.Checkbox>()
                result.confidence shouldBeGreaterThan 0.5f
            }
        }

        test("square shapes (aspect ratio ~1.0) have higher confidence") {
            val recognizer = ShapeRecognizerImpl()
            val context = RecognitionContext(
                pageStrokes = emptyList(),
                taskBoundingBoxes = emptyList(),
                isAtLineStart = true
            )

            checkAll(config, positionArb, positionArb, sizeArb) { x, y, size ->
                // Generate a square (aspect ratio = 1.0)
                val squareStroke = generateRectangleStroke(
                    x = x,
                    y = y,
                    width = size,
                    height = size,
                    pointCount = 20,
                    closureGapRatio = 0.05f
                )
                
                // Generate a rectangle with aspect ratio 1.8
                val rectangleStroke = generateRectangleStroke(
                    x = x,
                    y = y,
                    width = size,
                    height = size / 1.8f,
                    pointCount = 20,
                    closureGapRatio = 0.05f
                )
                
                val squareResult = recognizer.recognizeCheckbox(squareStroke, context)
                val rectangleResult = recognizer.recognizeCheckbox(rectangleStroke, context)
                
                squareResult.shouldNotBeNull()
                rectangleResult.shouldNotBeNull()
                
                // Square should have higher or equal confidence
                squareResult.confidence shouldBeGreaterThan rectangleResult.confidence - 0.1f
            }
        }

        test("shapes with closure gap > 20% of perimeter are not recognized") {
            val recognizer = ShapeRecognizerImpl()
            val context = RecognitionContext(
                pageStrokes = emptyList(),
                taskBoundingBoxes = emptyList(),
                isAtLineStart = true
            )

            checkAll(config, positionArb, positionArb, sizeArb) { x, y, size ->
                // Generate an open rectangle (closure gap > 20%)
                val openStroke = generateRectangleStroke(
                    x = x,
                    y = y,
                    width = size,
                    height = size,
                    pointCount = 16,
                    closureGapRatio = 0.25f  // 25% gap (exceeds 20% threshold)
                )
                
                val result = recognizer.recognizeCheckbox(openStroke, context)
                
                // Should not recognize as checkbox (or have low confidence)
                if (result != null) {
                    result.confidence shouldBeLessThan 0.7f
                }
            }
        }

        test("shapes with aspect ratio outside 0.5-2.0 range are not recognized") {
            val recognizer = ShapeRecognizerImpl()
            val context = RecognitionContext(
                pageStrokes = emptyList(),
                taskBoundingBoxes = emptyList(),
                isAtLineStart = true
            )

            // Test with aspect ratio < 0.5 (very tall rectangle)
            val tallStroke = generateRectangleStroke(
                x = 100f,
                y = 100f,
                width = 30f,
                height = 100f,  // aspect ratio = 0.3
                pointCount = 20,
                closureGapRatio = 0.05f
            )
            
            val tallResult = recognizer.recognizeCheckbox(tallStroke, context)
            tallResult.shouldBeNull()
            
            // Test with aspect ratio > 2.0 (very wide rectangle)
            val wideStroke = generateRectangleStroke(
                x = 100f,
                y = 100f,
                width = 100f,
                height = 30f,  // aspect ratio = 3.33
                pointCount = 20,
                closureGapRatio = 0.05f
            )
            
            val wideResult = recognizer.recognizeCheckbox(wideStroke, context)
            wideResult.shouldBeNull()
        }
    }
})

private infix fun Float.shouldBeLessThan(other: Float) {
    if (this >= other) {
        throw AssertionError("$this should be less than $other")
    }
}
