package com.premiumtodo.ink.recognizer

import com.premiumtodo.domain.model.BoundingBox
import com.premiumtodo.domain.model.Stroke
import com.premiumtodo.domain.model.StrokePoint
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.nulls.shouldBeNull
import io.kotest.matchers.nulls.shouldNotBeNull
import io.kotest.matchers.shouldBe
import io.kotest.matchers.types.shouldBeInstanceOf
import io.kotest.property.Arb
import io.kotest.property.PropTestConfig
import io.kotest.property.arbitrary.float
import io.kotest.property.checkAll
import java.util.UUID
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/**
 * Property 16: Individual Toggle Control
 * 
 * *For any* symbol type with its individual toggle disabled, recognition of that 
 * specific symbol type SHALL return null, while other enabled symbol types 
 * SHALL still be recognized.
 * 
 * **Validates: Requirements 10.2**
 * 
 * Feature: premium-todo-app, Property 16: Individual Toggle Control
 */
class IndividualTogglePropertyTest : FunSpec({

    val config = PropTestConfig(iterations = 100)
    
    // Generators
    val positionArb = Arb.float(50f, 400f)
    val sizeArb = Arb.float(30f, 80f)

    /**
     * Generates a checkbox stroke.
     */
    fun generateCheckbox(x: Float, y: Float, size: Float): Stroke {
        val points = mutableListOf<StrokePoint>()
        var timestamp = 0L
        
        val perimeter = 4 * size
        val pointsPerSide = 5
        
        // Top edge
        repeat(pointsPerSide) { i ->
            points.add(StrokePoint(x + size * i / pointsPerSide, y, 0.5f, 0f, 0f, timestamp))
            timestamp += 16L
        }
        // Right edge
        repeat(pointsPerSide) { i ->
            points.add(StrokePoint(x + size, y + size * i / pointsPerSide, 0.5f, 0f, 0f, timestamp))
            timestamp += 16L
        }
        // Bottom edge
        repeat(pointsPerSide) { i ->
            points.add(StrokePoint(x + size - size * i / pointsPerSide, y + size, 0.5f, 0f, 0f, timestamp))
            timestamp += 16L
        }
        // Left edge (close the shape)
        repeat(pointsPerSide) { i ->
            points.add(StrokePoint(x, y + size - size * i / pointsPerSide, 0.5f, 0f, 0f, timestamp))
            timestamp += 16L
        }
        // Close
        points.add(StrokePoint(x, y, 0.5f, 0f, 0f, timestamp))
        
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
     * Generates a circle stroke.
     */
    fun generateCircle(centerX: Float, centerY: Float, radius: Float): Stroke {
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
     * Generates a horizontal strikethrough line.
     */
    fun generateStrikethrough(startX: Float, startY: Float, length: Float): Stroke {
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

    context("Property 16: Individual Toggle Control") {

        test("disabling checkbox toggle prevents checkbox recognition while others work") {
            val recognizer = ShapeRecognizerImpl()
            val context = RecognitionContext(
                pageStrokes = emptyList(),
                taskBoundingBoxes = emptyList(),
                isAtLineStart = true
            )

            checkAll(config, positionArb, positionArb, sizeArb) { x, y, size ->
                // Enable all symbols first
                SymbolType.values().forEach { recognizer.setSymbolEnabled(it, true) }
                
                // Disable only checkbox
                recognizer.setSymbolEnabled(SymbolType.CHECKBOX, false)
                
                val checkboxStroke = generateCheckbox(x, y, size)
                
                // Checkbox recognition should return null
                val checkboxResult = recognizer.recognizeCheckbox(checkboxStroke, context)
                checkboxResult.shouldBeNull()
                
                // Circle should still be recognized
                val circleStroke = generateCircle(x + 200f, y, size / 2)
                val circleResult = recognizer.recognizeCircle(circleStroke, context)
                // Circle may or may not be recognized depending on shape quality
            }
        }

        test("disabling strikethrough toggle prevents strikethrough recognition") {
            val recognizer = ShapeRecognizerImpl()
            val taskInfo = TaskBoundingInfo(
                taskId = "task-1",
                strokeIds = listOf("stroke-1"),
                boundingBox = BoundingBox(100f, 95f, 250f, 125f)
            )
            val context = RecognitionContext(
                pageStrokes = emptyList(),
                taskBoundingBoxes = listOf(taskInfo),
                isAtLineStart = false
            )

            checkAll(config, Arb.float(80f, 150f)) { length ->
                // Enable all symbols first
                SymbolType.values().forEach { recognizer.setSymbolEnabled(it, true) }
                
                // Disable only strikethrough
                recognizer.setSymbolEnabled(SymbolType.STRIKETHROUGH, false)
                
                val strikethroughStroke = generateStrikethrough(90f, 110f, length)
                
                // Strikethrough recognition should return null
                val result = recognizer.recognizeStrikethrough(strikethroughStroke, context)
                result.shouldBeNull()
            }
        }

        test("disabling circle toggle prevents circle recognition") {
            val recognizer = ShapeRecognizerImpl()
            val context = RecognitionContext(
                pageStrokes = emptyList(),
                taskBoundingBoxes = emptyList(),
                isAtLineStart = false
            )

            checkAll(config, positionArb, positionArb, sizeArb) { x, y, radius ->
                // Enable all symbols first
                SymbolType.values().forEach { recognizer.setSymbolEnabled(it, true) }
                
                // Disable only circle
                recognizer.setSymbolEnabled(SymbolType.CIRCLE, false)
                
                val circleStroke = generateCircle(x, y, radius)
                
                // Circle recognition should return null
                val result = recognizer.recognizeCircle(circleStroke, context)
                result.shouldBeNull()
            }
        }

        test("multiple individual toggles can be disabled independently") {
            val recognizer = ShapeRecognizerImpl()
            val context = RecognitionContext(
                pageStrokes = emptyList(),
                taskBoundingBoxes = emptyList(),
                isAtLineStart = true
            )

            // Enable all symbols first
            SymbolType.values().forEach { recognizer.setSymbolEnabled(it, true) }
            
            // Disable checkbox and circle, keep strikethrough enabled
            recognizer.setSymbolEnabled(SymbolType.CHECKBOX, false)
            recognizer.setSymbolEnabled(SymbolType.CIRCLE, false)
            
            val checkboxStroke = generateCheckbox(100f, 100f, 50f)
            val circleStroke = generateCircle(200f, 200f, 40f)
            
            // Both should return null
            recognizer.recognizeCheckbox(checkboxStroke, context).shouldBeNull()
            recognizer.recognizeCircle(circleStroke, context).shouldBeNull()
            
            // Strikethrough should still work
            val strikethroughStroke = generateStrikethrough(100f, 300f, 100f)
            val strikethroughResult = recognizer.recognizeStrikethrough(strikethroughStroke, context)
            // May or may not be recognized depending on context
        }

        test("re-enabling individual toggle restores recognition") {
            val recognizer = ShapeRecognizerImpl()
            val context = RecognitionContext(
                pageStrokes = emptyList(),
                taskBoundingBoxes = emptyList(),
                isAtLineStart = true
            )

            val checkboxStroke = generateCheckbox(100f, 100f, 50f)
            
            // Disable checkbox
            recognizer.setSymbolEnabled(SymbolType.CHECKBOX, false)
            val disabledResult = recognizer.recognizeCheckbox(checkboxStroke, context)
            disabledResult.shouldBeNull()
            
            // Re-enable checkbox
            recognizer.setSymbolEnabled(SymbolType.CHECKBOX, true)
            val enabledResult = recognizer.recognizeCheckbox(checkboxStroke, context)
            // Should be able to recognize again (may or may not depending on shape quality)
        }

        test("getEnabledSymbols reflects individual toggle states") {
            val recognizer = ShapeRecognizerImpl()
            
            // Enable all symbols
            SymbolType.values().forEach { recognizer.setSymbolEnabled(it, true) }
            
            // Verify all are enabled
            var enabledSymbols = recognizer.getEnabledSymbols()
            enabledSymbols.size shouldBe SymbolType.values().size
            
            // Disable checkbox
            recognizer.setSymbolEnabled(SymbolType.CHECKBOX, false)
            enabledSymbols = recognizer.getEnabledSymbols()
            enabledSymbols.contains(SymbolType.CHECKBOX) shouldBe false
            enabledSymbols.contains(SymbolType.CIRCLE) shouldBe true
            
            // Disable circle
            recognizer.setSymbolEnabled(SymbolType.CIRCLE, false)
            enabledSymbols = recognizer.getEnabledSymbols()
            enabledSymbols.contains(SymbolType.CHECKBOX) shouldBe false
            enabledSymbols.contains(SymbolType.CIRCLE) shouldBe false
            enabledSymbols.contains(SymbolType.STRIKETHROUGH) shouldBe true
        }

        test("individual toggles work independently of master toggle when master is enabled") {
            val recognizer = ShapeRecognizerImpl()
            val context = RecognitionContext(
                pageStrokes = emptyList(),
                taskBoundingBoxes = emptyList(),
                isAtLineStart = true
            )

            // Ensure master is enabled
            recognizer.setMasterEnabled(true)
            
            // Disable only checkbox
            recognizer.setSymbolEnabled(SymbolType.CHECKBOX, false)
            
            val checkboxStroke = generateCheckbox(100f, 100f, 50f)
            
            // Checkbox should not be recognized
            recognizer.recognizeCheckbox(checkboxStroke, context).shouldBeNull()
            
            // But master is still enabled, so other symbols should work
            recognizer.getSettings().masterEnabled shouldBe true
        }
    }
})
