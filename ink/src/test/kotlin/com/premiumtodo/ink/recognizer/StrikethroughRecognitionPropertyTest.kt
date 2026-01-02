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
import io.kotest.property.arbitrary.float
import io.kotest.property.arbitrary.int
import io.kotest.property.checkAll
import java.util.UUID
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/**
 * Property 11: Strikethrough Recognition
 * 
 * *For any* horizontal stroke (angle within ±15° of horizontal) that passes through 
 * the bounding box of existing task text, the Shape_Recognizer SHALL recognize it 
 * as a strikethrough.
 * 
 * **Validates: Requirements 8.1**
 * 
 * Feature: premium-todo-app, Property 11: Strikethrough Recognition
 */
class StrikethroughRecognitionPropertyTest : FunSpec({

    val config = PropTestConfig(iterations = 100)
    
    // Generators
    val positionArb = Arb.float(50f, 400f)
    val lengthArb = Arb.float(50f, 200f)
    val pointCountArb = Arb.int(5, 20)
    // Angle within ±15 degrees of horizontal (in radians)
    val horizontalAngleArb = Arb.float(-15f * PI.toFloat() / 180f, 15f * PI.toFloat() / 180f)

    /**
     * Generates a horizontal line stroke.
     */
    fun generateHorizontalLine(
        startX: Float,
        startY: Float,
        length: Float,
        angleRadians: Float,
        pointCount: Int
    ): Stroke {
        val points = mutableListOf<StrokePoint>()
        var timestamp = 0L
        
        val dx = cos(angleRadians) * length / pointCount
        val dy = sin(angleRadians) * length / pointCount
        
        var x = startX
        var y = startY
        
        repeat(pointCount) {
            points.add(StrokePoint(
                x = x,
                y = y,
                pressure = 0.5f,
                tiltX = 0f,
                tiltY = 0f,
                timestamp = timestamp
            ))
            x += dx
            y += dy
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
     * Creates a task bounding box that the strikethrough should pass through.
     */
    fun createTaskBoundingInfo(
        taskId: String,
        minX: Float,
        minY: Float,
        maxX: Float,
        maxY: Float
    ): TaskBoundingInfo {
        return TaskBoundingInfo(
            taskId = taskId,
            strokeIds = listOf("stroke-1", "stroke-2"),
            boundingBox = BoundingBox(minX, minY, maxX, maxY)
        )
    }

    context("Property 11: Strikethrough Recognition") {

        test("horizontal lines through task bounding boxes are recognized as strikethroughs") {
            val recognizer = ShapeRecognizerImpl()

            checkAll(config, positionArb, positionArb, lengthArb, horizontalAngleArb, pointCountArb) { 
                taskX, taskY, length, angle, pointCount ->
                
                // Create a task bounding box
                val taskWidth = 150f
                val taskHeight = 30f
                val taskInfo = createTaskBoundingInfo(
                    taskId = "task-1",
                    minX = taskX,
                    minY = taskY,
                    maxX = taskX + taskWidth,
                    maxY = taskY + taskHeight
                )
                
                // Create a horizontal line that passes through the task
                val lineY = taskY + taskHeight / 2  // Middle of task
                val lineStartX = taskX - 10f  // Start before task
                
                val stroke = generateHorizontalLine(
                    startX = lineStartX,
                    startY = lineY,
                    length = taskWidth + 20f,  // Extend past task
                    angleRadians = angle,
                    pointCount = pointCount
                )
                
                val context = RecognitionContext(
                    pageStrokes = emptyList(),
                    taskBoundingBoxes = listOf(taskInfo),
                    isAtLineStart = false
                )
                
                val result = recognizer.recognizeStrikethrough(stroke, context)
                
                result.shouldNotBeNull()
                result.shouldBeInstanceOf<RecognitionResult.Strikethrough>()
                result.targetTaskId shouldBe "task-1"
                result.confidence shouldBeGreaterThan 0.5f
            }
        }

        test("horizontal lines not passing through any task are still recognized as strikethroughs") {
            val recognizer = ShapeRecognizerImpl()

            checkAll(config, positionArb, positionArb, lengthArb, horizontalAngleArb, pointCountArb) { 
                startX, startY, length, angle, pointCount ->
                
                // Create a horizontal line with no tasks nearby
                val stroke = generateHorizontalLine(
                    startX = startX,
                    startY = startY,
                    length = length,
                    angleRadians = angle,
                    pointCount = pointCount
                )
                
                val context = RecognitionContext(
                    pageStrokes = emptyList(),
                    taskBoundingBoxes = emptyList(),
                    isAtLineStart = false
                )
                
                val result = recognizer.recognizeStrikethrough(stroke, context)
                
                // Should still be recognized as a strikethrough (just without a target task)
                if (length >= 30f) {  // Minimum length requirement
                    result.shouldNotBeNull()
                    result.shouldBeInstanceOf<RecognitionResult.Strikethrough>()
                    result.targetTaskId.shouldBeNull()
                }
            }
        }

        test("vertical lines are not recognized as strikethroughs") {
            val recognizer = ShapeRecognizerImpl()
            
            // Generate a vertical line (90 degrees)
            val verticalStroke = generateHorizontalLine(
                startX = 100f,
                startY = 100f,
                length = 100f,
                angleRadians = PI.toFloat() / 2,  // 90 degrees
                pointCount = 10
            )
            
            val context = RecognitionContext(
                pageStrokes = emptyList(),
                taskBoundingBoxes = emptyList(),
                isAtLineStart = false
            )
            
            val result = recognizer.recognizeStrikethrough(verticalStroke, context)
            result.shouldBeNull()
        }

        test("diagonal lines beyond 15 degrees are not recognized as strikethroughs") {
            val recognizer = ShapeRecognizerImpl()

            // Generate a diagonal line at 30 degrees
            val diagonalStroke = generateHorizontalLine(
                startX = 100f,
                startY = 100f,
                length = 100f,
                angleRadians = 30f * PI.toFloat() / 180f,  // 30 degrees
                pointCount = 10
            )
            
            val context = RecognitionContext(
                pageStrokes = emptyList(),
                taskBoundingBoxes = emptyList(),
                isAtLineStart = false
            )
            
            val result = recognizer.recognizeStrikethrough(diagonalStroke, context)
            result.shouldBeNull()
        }

        test("very short horizontal lines are not recognized as strikethroughs") {
            val recognizer = ShapeRecognizerImpl()

            // Generate a very short horizontal line (less than 30 pixels)
            val shortStroke = generateHorizontalLine(
                startX = 100f,
                startY = 100f,
                length = 20f,  // Too short
                angleRadians = 0f,
                pointCount = 5
            )
            
            val context = RecognitionContext(
                pageStrokes = emptyList(),
                taskBoundingBoxes = emptyList(),
                isAtLineStart = false
            )
            
            val result = recognizer.recognizeStrikethrough(shortStroke, context)
            result.shouldBeNull()
        }

        test("strikethrough returns correct target stroke IDs") {
            val recognizer = ShapeRecognizerImpl()

            val taskInfo = createTaskBoundingInfo(
                taskId = "task-123",
                minX = 100f,
                minY = 100f,
                maxX = 250f,
                maxY = 130f
            )
            
            val stroke = generateHorizontalLine(
                startX = 90f,
                startY = 115f,  // Middle of task
                length = 170f,
                angleRadians = 0f,
                pointCount = 10
            )
            
            val context = RecognitionContext(
                pageStrokes = emptyList(),
                taskBoundingBoxes = listOf(taskInfo),
                isAtLineStart = false
            )
            
            val result = recognizer.recognizeStrikethrough(stroke, context)
            
            result.shouldNotBeNull()
            result.targetTaskId shouldBe "task-123"
            result.targetStrokeIds shouldBe listOf("stroke-1", "stroke-2")
        }
    }
})
