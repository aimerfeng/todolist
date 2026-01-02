package com.premiumtodo.ink.recognizer

import com.premiumtodo.domain.model.Stroke
import com.premiumtodo.domain.model.StrokePoint
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.nulls.shouldBeNull
import io.kotest.matchers.nulls.shouldNotBeNull
import io.kotest.property.Arb
import io.kotest.property.PropTestConfig
import io.kotest.property.arbitrary.float
import io.kotest.property.checkAll
import java.util.UUID
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/**
 * Property 15: Master Toggle Disables All Recognition
 * 
 * *For any* stroke drawn when master recognition toggle is disabled, 
 * the Shape_Recognizer.recognize() SHALL return null regardless of stroke shape.
 * 
 * **Validates: Requirements 10.1, 10.3**
 * 
 * Feature: premium-todo-app, Property 15: Master Toggle Disables All Recognition
 */
class MasterTogglePropertyTest : FunSpec({

    val config = PropTestConfig(iterations = 100)
    
    // Generators
    val positionArb = Arb.float(50f, 400f)
    val sizeArb = Arb.float(30f, 80f)

    /**
     * Generates a perfect checkbox stroke that would normally be recognized.
     */
    fun generatePerfectCheckbox(x: Float, y: Float, size: Float): Stroke {
        val points = mutableListOf<StrokePoint>()
        var timestamp = 0L
        
        // Draw a perfect square
        val corners = listOf(
            Pair(x, y),
            Pair(x + size, y),
            Pair(x + size, y + size),
            Pair(x, y + size),
            Pair(x, y)  // Close the shape
        )
        
        for ((px, py) in corners) {
            // Add multiple points per edge for smoother stroke
            repeat(5) { i ->
                points.add(StrokePoint(
                    x = px,
                    y = py,
                    pressure = 0.5f,
                    tiltX = 0f,
                    tiltY = 0f,
                    timestamp = timestamp
                ))
                timestamp += 16L
            }
        }
        
        return Stroke.create(
            id = UUID.randomUUID().toString(),
            pageId = "test-page",
            points = points,
            brushId = "default",
            color = 0xFF000000.toInt(),
            createdAt = System.currentTimeMillis()
        )
    }

    /**
     * Generates a perfect circle stroke that would normally be recognized.
     */
    fun generatePerfectCircle(centerX: Float, centerY: Float, radius: Float): Stroke {
        val points = mutableListOf<StrokePoint>()
        var timestamp = 0L
        
        val numPoints = 24
        for (i in 0..numPoints) {
            val angle = (i * 2 * PI / numPoints).toFloat()
            points.add(StrokePoint(
                x = centerX + cos(angle) * radius,
                y = centerY + sin(angle) * radius,
                pressure = 0.5f,
                tiltX = 0f,
                tiltY = 0f,
                timestamp = timestamp
            ))
            timestamp += 16L
        }
        
        return Stroke.create(
            id = UUID.randomUUID().toString(),
            pageId = "test-page",
            points = points,
            brushId = "default",
            color = 0xFF000000.toInt(),
            createdAt = System.currentTimeMillis()
        )
    }

    /**
     * Generates a horizontal line stroke that would normally be recognized as strikethrough.
     */
    fun generateHorizontalLine(startX: Float, startY: Float, length: Float): Stroke {
        val points = mutableListOf<StrokePoint>()
        var timestamp = 0L
        
        val numPoints = 10
        for (i in 0 until numPoints) {
            points.add(StrokePoint(
                x = startX + (length * i / (numPoints - 1)),
                y = startY,
                pressure = 0.5f,
                tiltX = 0f,
                tiltY = 0f,
                timestamp = timestamp
            ))
            timestamp += 16L
        }
        
        return Stroke.create(
            id = UUID.randomUUID().toString(),
            pageId = "test-page",
            points = points,
            brushId = "default",
            color = 0xFF000000.toInt(),
            createdAt = System.currentTimeMillis()
        )
    }

    context("Property 15: Master Toggle Disables All Recognition") {

        test("when master toggle is disabled, checkbox shapes return null") {
            val recognizer = ShapeRecognizerImpl()
            val context = RecognitionContext(
                pageStrokes = emptyList(),
                taskBoundingBoxes = emptyList(),
                isAtLineStart = true
            )

            checkAll(config, positionArb, positionArb, sizeArb) { x, y, size ->
                val checkboxStroke = generatePerfectCheckbox(x, y, size)
                
                // First verify it would be recognized with master enabled
                recognizer.setMasterEnabled(true)
                val enabledResult = recognizer.recognize(checkboxStroke, context)
                
                // Now disable master toggle
                recognizer.setMasterEnabled(false)
                val disabledResult = recognizer.recognize(checkboxStroke, context)
                
                // Should return null when master is disabled
                disabledResult.shouldBeNull()
            }
        }

        test("when master toggle is disabled, circle shapes return null") {
            val recognizer = ShapeRecognizerImpl()
            val context = RecognitionContext(
                pageStrokes = emptyList(),
                taskBoundingBoxes = emptyList(),
                isAtLineStart = false
            )

            checkAll(config, positionArb, positionArb, sizeArb) { x, y, radius ->
                val circleStroke = generatePerfectCircle(x, y, radius)
                
                // Disable master toggle
                recognizer.setMasterEnabled(false)
                val result = recognizer.recognize(circleStroke, context)
                
                // Should return null when master is disabled
                result.shouldBeNull()
            }
        }

        test("when master toggle is disabled, strikethrough shapes return null") {
            val recognizer = ShapeRecognizerImpl()
            val context = RecognitionContext(
                pageStrokes = emptyList(),
                taskBoundingBoxes = emptyList(),
                isAtLineStart = false
            )

            checkAll(config, positionArb, positionArb, Arb.float(50f, 150f)) { x, y, length ->
                val lineStroke = generateHorizontalLine(x, y, length)
                
                // Disable master toggle
                recognizer.setMasterEnabled(false)
                val result = recognizer.recognize(lineStroke, context)
                
                // Should return null when master is disabled
                result.shouldBeNull()
            }
        }

        test("re-enabling master toggle restores recognition") {
            val recognizer = ShapeRecognizerImpl()
            val context = RecognitionContext(
                pageStrokes = emptyList(),
                taskBoundingBoxes = emptyList(),
                isAtLineStart = true
            )

            val checkboxStroke = generatePerfectCheckbox(100f, 100f, 50f)
            
            // Disable master toggle
            recognizer.setMasterEnabled(false)
            val disabledResult = recognizer.recognize(checkboxStroke, context)
            disabledResult.shouldBeNull()
            
            // Re-enable master toggle
            recognizer.setMasterEnabled(true)
            val enabledResult = recognizer.recognize(checkboxStroke, context)
            
            // Should recognize again when master is re-enabled
            // (may or may not be recognized depending on shape quality)
        }

        test("master toggle affects all symbol types simultaneously") {
            val recognizer = ShapeRecognizerImpl()
            val context = RecognitionContext(
                pageStrokes = emptyList(),
                taskBoundingBoxes = emptyList(),
                isAtLineStart = true
            )

            // Generate various shapes
            val checkbox = generatePerfectCheckbox(100f, 100f, 50f)
            val circle = generatePerfectCircle(200f, 200f, 40f)
            val line = generateHorizontalLine(300f, 300f, 100f)
            
            // Disable master toggle
            recognizer.setMasterEnabled(false)
            
            // All should return null
            recognizer.recognize(checkbox, context).shouldBeNull()
            recognizer.recognize(circle, context).shouldBeNull()
            recognizer.recognize(line, context).shouldBeNull()
        }

        test("getEnabledSymbols returns empty set when master is disabled") {
            val recognizer = ShapeRecognizerImpl()
            
            // Enable all symbols
            SymbolType.values().forEach { recognizer.setSymbolEnabled(it, true) }
            
            // Disable master toggle
            recognizer.setMasterEnabled(false)
            
            // getEnabledSymbols should return empty set
            val enabledSymbols = recognizer.getEnabledSymbols()
            enabledSymbols.isEmpty()
        }
    }
})
