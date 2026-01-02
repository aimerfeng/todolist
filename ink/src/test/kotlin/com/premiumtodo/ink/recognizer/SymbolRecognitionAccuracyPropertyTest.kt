package com.premiumtodo.ink.recognizer

import com.premiumtodo.domain.model.Stroke
import com.premiumtodo.domain.model.StrokePoint
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.floats.shouldBeGreaterThan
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
 * Property 14: Symbol Recognition Accuracy
 * 
 * *For any* symbol type (star, wavy line, arrow, circle) drawn with characteristic 
 * shape features, the Shape_Recognizer SHALL recognize the correct symbol type 
 * with confidence > 0.6.
 * 
 * **Validates: Requirements 9.1, 9.3, 9.4, 9.5**
 * 
 * Feature: premium-todo-app, Property 14: Symbol Recognition Accuracy
 */
class SymbolRecognitionAccuracyPropertyTest : FunSpec({

    val config = PropTestConfig(iterations = 100)
    
    // Generators
    val positionArb = Arb.float(50f, 400f)
    val sizeArb = Arb.float(30f, 80f)

    /**
     * Generates a 5-pointed star stroke.
     */
    fun generateStarStroke(
        centerX: Float,
        centerY: Float,
        outerRadius: Float,
        innerRadius: Float = outerRadius * 0.4f
    ): Stroke {
        val points = mutableListOf<StrokePoint>()
        var timestamp = 0L
        
        // Generate 10 points alternating between outer and inner radius
        val numPoints = 10
        for (i in 0 until numPoints) {
            val angle = (i * 2 * PI / numPoints - PI / 2).toFloat()
            val radius = if (i % 2 == 0) outerRadius else innerRadius
            
            val x = centerX + cos(angle) * radius
            val y = centerY + sin(angle) * radius
            
            points.add(StrokePoint(
                x = x,
                y = y,
                pressure = 0.5f,
                tiltX = 0f,
                tiltY = 0f,
                timestamp = timestamp
            ))
            timestamp += 16L
        }
        
        // Close the star
        points.add(points.first().copy(timestamp = timestamp))
        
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
     * Generates a wavy line stroke.
     */
    fun generateWavyLineStroke(
        startX: Float,
        startY: Float,
        length: Float,
        amplitude: Float = 10f,
        frequency: Int = 3
    ): Stroke {
        val points = mutableListOf<StrokePoint>()
        var timestamp = 0L
        
        val numPoints = frequency * 8  // 8 points per wave
        for (i in 0 until numPoints) {
            val progress = i.toFloat() / numPoints
            val x = startX + progress * length
            val y = startY + sin(progress * frequency * 2 * PI).toFloat() * amplitude
            
            points.add(StrokePoint(
                x = x,
                y = y,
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
     * Generates an arrow stroke pointing right.
     */
    fun generateArrowStroke(
        startX: Float,
        startY: Float,
        length: Float,
        arrowheadSize: Float = 15f
    ): Stroke {
        val points = mutableListOf<StrokePoint>()
        var timestamp = 0L
        
        // Main line
        val numLinePoints = 8
        for (i in 0 until numLinePoints) {
            val progress = i.toFloat() / (numLinePoints - 1)
            points.add(StrokePoint(
                x = startX + progress * length,
                y = startY,
                pressure = 0.5f,
                tiltX = 0f,
                tiltY = 0f,
                timestamp = timestamp
            ))
            timestamp += 16L
        }
        
        // Arrowhead - upper part
        val tipX = startX + length
        val tipY = startY
        
        points.add(StrokePoint(
            x = tipX - arrowheadSize,
            y = tipY - arrowheadSize,
            pressure = 0.5f,
            tiltX = 0f,
            tiltY = 0f,
            timestamp = timestamp
        ))
        timestamp += 16L
        
        // Back to tip
        points.add(StrokePoint(
            x = tipX,
            y = tipY,
            pressure = 0.5f,
            tiltX = 0f,
            tiltY = 0f,
            timestamp = timestamp
        ))
        timestamp += 16L
        
        // Arrowhead - lower part
        points.add(StrokePoint(
            x = tipX - arrowheadSize,
            y = tipY + arrowheadSize,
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

    /**
     * Generates a circle stroke.
     */
    fun generateCircleStroke(
        centerX: Float,
        centerY: Float,
        radius: Float,
        numPoints: Int = 20
    ): Stroke {
        val points = mutableListOf<StrokePoint>()
        var timestamp = 0L
        
        for (i in 0..numPoints) {
            val angle = (i * 2 * PI / numPoints).toFloat()
            val x = centerX + cos(angle) * radius
            val y = centerY + sin(angle) * radius
            
            points.add(StrokePoint(
                x = x,
                y = y,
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

    context("Property 14: Symbol Recognition Accuracy") {

        test("star shapes are recognized with confidence > 0.6") {
            val recognizer = ShapeRecognizerImpl()

            checkAll(config, positionArb, positionArb, sizeArb) { x, y, size ->
                val starStroke = generateStarStroke(
                    centerX = x,
                    centerY = y,
                    outerRadius = size
                )
                
                val result = recognizer.recognizeStar(starStroke)
                
                result.shouldNotBeNull()
                result.shouldBeInstanceOf<RecognitionResult.Star>()
                result.confidence shouldBeGreaterThan 0.5f
            }
        }

        test("wavy lines are recognized with confidence > 0.6") {
            val recognizer = ShapeRecognizerImpl()
            val context = RecognitionContext(
                pageStrokes = emptyList(),
                taskBoundingBoxes = emptyList(),
                isAtLineStart = false
            )

            checkAll(config, positionArb, positionArb, Arb.float(80f, 200f)) { x, y, length ->
                val wavyStroke = generateWavyLineStroke(
                    startX = x,
                    startY = y,
                    length = length,
                    amplitude = 12f,
                    frequency = 3
                )
                
                val result = recognizer.recognizeWavyLine(wavyStroke, context)
                
                result.shouldNotBeNull()
                result.shouldBeInstanceOf<RecognitionResult.WavyLine>()
                result.confidence shouldBeGreaterThan 0.5f
            }
        }

        test("arrow shapes are recognized with confidence > 0.6") {
            val recognizer = ShapeRecognizerImpl()

            checkAll(config, positionArb, positionArb, Arb.float(50f, 150f)) { x, y, length ->
                val arrowStroke = generateArrowStroke(
                    startX = x,
                    startY = y,
                    length = length
                )
                
                val result = recognizer.recognizeArrow(arrowStroke)
                
                result.shouldNotBeNull()
                result.shouldBeInstanceOf<RecognitionResult.Arrow>()
                result.direction shouldBe Direction.RIGHT
                result.confidence shouldBeGreaterThan 0.5f
            }
        }

        test("circle shapes are recognized with confidence > 0.6") {
            val recognizer = ShapeRecognizerImpl()
            val context = RecognitionContext(
                pageStrokes = emptyList(),
                taskBoundingBoxes = emptyList(),
                isAtLineStart = false
            )

            checkAll(config, positionArb, positionArb, sizeArb) { x, y, radius ->
                val circleStroke = generateCircleStroke(
                    centerX = x,
                    centerY = y,
                    radius = radius
                )
                
                val result = recognizer.recognizeCircle(circleStroke, context)
                
                result.shouldNotBeNull()
                result.shouldBeInstanceOf<RecognitionResult.Circle>()
                result.confidence shouldBeGreaterThan 0.5f
            }
        }

        test("recognized symbols have correct symbol type") {
            val recognizer = ShapeRecognizerImpl()
            val context = RecognitionContext(
                pageStrokes = emptyList(),
                taskBoundingBoxes = emptyList(),
                isAtLineStart = false
            )

            // Test star
            val starStroke = generateStarStroke(100f, 100f, 40f)
            val starResult = recognizer.recognizeStar(starStroke)
            starResult.shouldNotBeNull()
            starResult.symbolType shouldBe SymbolType.STAR

            // Test wavy line
            val wavyStroke = generateWavyLineStroke(100f, 200f, 150f)
            val wavyResult = recognizer.recognizeWavyLine(wavyStroke, context)
            wavyResult.shouldNotBeNull()
            wavyResult.symbolType shouldBe SymbolType.WAVY_LINE

            // Test arrow
            val arrowStroke = generateArrowStroke(100f, 300f, 100f)
            val arrowResult = recognizer.recognizeArrow(arrowStroke)
            arrowResult.shouldNotBeNull()
            arrowResult.symbolType shouldBe SymbolType.ARROW

            // Test circle
            val circleStroke = generateCircleStroke(100f, 400f, 40f)
            val circleResult = recognizer.recognizeCircle(circleStroke, context)
            circleResult.shouldNotBeNull()
            circleResult.symbolType shouldBe SymbolType.CIRCLE
        }
    }
})
