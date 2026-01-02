package com.premiumtodo.data.local.serializer

import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe
import io.kotest.property.Arb
import io.kotest.property.arbitrary.bind
import io.kotest.property.arbitrary.float
import io.kotest.property.arbitrary.list
import io.kotest.property.arbitrary.long
import io.kotest.property.checkAll
import kotlin.math.abs

/**
 * Property-based tests for StrokePointSerializer.
 * 
 * Feature: premium-todo-app, Property 20: Stroke Data Round-Trip (Binary)
 * Validates: Requirements 16.2, 16.4
 * 
 * For any valid Stroke object with any number of points (1 to 1000),
 * serializing to binary format (ByteArray) and deserializing back SHALL
 * produce an equivalent Stroke object with all points preserved within
 * floating-point precision tolerance.
 */
class StrokePointSerializerPropertyTest : FunSpec({

    // Generator for a single StrokePoint
    val strokePointArb = Arb.bind(
        Arb.float(0f, 10000f),      // x - canvas coordinates
        Arb.float(0f, 20000f),      // y - canvas coordinates
        Arb.float(0f, 1f),          // pressure - normalized 0-1
        Arb.float(-1f, 1f),         // tiltX - normalized -1 to 1
        Arb.float(-1f, 1f),         // tiltY - normalized -1 to 1
        Arb.long(0L, 1_000_000_000L) // timestamp - milliseconds
    ) { x, y, pressure, tiltX, tiltY, timestamp ->
        StrokePoint(x, y, pressure, tiltX, tiltY, timestamp)
    }

    // Generator for a list of stroke points (1 to 1000 points)
    val strokePointsArb = Arb.list(strokePointArb, 1..1000)

    /**
     * Property 20: Stroke Data Round-Trip (Binary)
     * 
     * For any valid list of stroke points, serializing and deserializing
     * should produce equivalent points within floating-point tolerance.
     */
    test("Property 20: serialize then deserialize produces equivalent points") {
        checkAll(100, strokePointsArb) { originalPoints ->
            // Serialize
            val bytes = StrokePointSerializer.serialize(originalPoints)
            
            // Deserialize
            val deserializedPoints = StrokePointSerializer.deserialize(bytes)
            
            // Verify count matches
            deserializedPoints.size shouldBe originalPoints.size
            
            // Verify each point matches within floating-point tolerance
            originalPoints.zip(deserializedPoints).forEach { (original, deserialized) ->
                // x, y, pressure, tiltX, tiltY should be exactly equal (same float)
                deserialized.x shouldBe original.x
                deserialized.y shouldBe original.y
                deserialized.pressure shouldBe original.pressure
                deserialized.tiltX shouldBe original.tiltX
                deserialized.tiltY shouldBe original.tiltY
                
                // timestamp loses precision when converted to float and back
                // but should be within acceptable tolerance for millisecond precision
                val timestampDiff = abs(deserialized.timestamp - original.timestamp)
                // Allow up to 1 second difference due to float precision loss for large timestamps
                assert(timestampDiff <= 1000) {
                    "Timestamp difference too large: $timestampDiff (original: ${original.timestamp}, deserialized: ${deserialized.timestamp})"
                }
            }
        }
    }

    test("empty list serializes to empty byte array") {
        val bytes = StrokePointSerializer.serialize(emptyList())
        bytes.size shouldBe 0
        
        val deserialized = StrokePointSerializer.deserialize(bytes)
        deserialized shouldBe emptyList()
    }

    test("single point round-trip") {
        val point = StrokePoint(100f, 200f, 0.5f, 0.1f, -0.2f, 12345L)
        val bytes = StrokePointSerializer.serialize(listOf(point))
        val deserialized = StrokePointSerializer.deserialize(bytes)
        
        deserialized.size shouldBe 1
        deserialized[0].x shouldBe point.x
        deserialized[0].y shouldBe point.y
        deserialized[0].pressure shouldBe point.pressure
        deserialized[0].tiltX shouldBe point.tiltX
        deserialized[0].tiltY shouldBe point.tiltY
    }
})
