package com.premiumtodo.data.local.serializer

import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.ints.shouldBeLessThanOrEqual
import io.kotest.matchers.shouldBe
import io.kotest.property.Arb
import io.kotest.property.arbitrary.bind
import io.kotest.property.arbitrary.float
import io.kotest.property.arbitrary.int
import io.kotest.property.arbitrary.list
import io.kotest.property.arbitrary.long
import io.kotest.property.checkAll
import org.json.JSONArray
import org.json.JSONObject

/**
 * Property-based tests for StrokePointSerializer size efficiency.
 * 
 * Feature: premium-todo-app, Property 23: Binary Serialization Size Efficiency
 * Validates: Requirements 16.2
 * 
 * For any stroke with N points, the binary serialized size SHALL be less than
 * or equal to N * 24 bytes (6 floats per point), which is at least 5x smaller
 * than equivalent JSON representation.
 */
class StrokePointSerializerSizePropertyTest : FunSpec({

    // Generator for a single StrokePoint
    val strokePointArb = Arb.bind(
        Arb.float(0f, 10000f),      // x
        Arb.float(0f, 20000f),      // y
        Arb.float(0f, 1f),          // pressure
        Arb.float(-1f, 1f),         // tiltX
        Arb.float(-1f, 1f),         // tiltY
        Arb.long(0L, 1_000_000_000L) // timestamp
    ) { x, y, pressure, tiltX, tiltY, timestamp ->
        StrokePoint(x, y, pressure, tiltX, tiltY, timestamp)
    }

    // Generator for a list of stroke points (1 to 500 points)
    val strokePointsArb = Arb.list(strokePointArb, 1..500)

    /**
     * Helper function to serialize points to JSON for comparison.
     */
    fun serializeToJson(points: List<StrokePoint>): String {
        val jsonArray = JSONArray()
        points.forEach { point ->
            val jsonObject = JSONObject()
            jsonObject.put("x", point.x)
            jsonObject.put("y", point.y)
            jsonObject.put("pressure", point.pressure)
            jsonObject.put("tiltX", point.tiltX)
            jsonObject.put("tiltY", point.tiltY)
            jsonObject.put("timestamp", point.timestamp)
            jsonArray.put(jsonObject)
        }
        return jsonArray.toString()
    }

    /**
     * Property 23: Binary Serialization Size Efficiency
     * 
     * For any stroke with N points, the binary serialized size SHALL be
     * exactly N * 24 bytes (6 floats per point).
     */
    test("Property 23: binary size equals N * 24 bytes") {
        checkAll(100, strokePointsArb) { points ->
            val bytes = StrokePointSerializer.serialize(points)
            val expectedSize = points.size * StrokePointSerializer.BYTES_PER_POINT
            
            bytes.size shouldBe expectedSize
        }
    }

    /**
     * Property 23: Binary serialization is at least 5x smaller than JSON.
     */
    test("Property 23: binary size is at least 5x smaller than JSON") {
        checkAll(100, strokePointsArb) { points ->
            val binaryBytes = StrokePointSerializer.serialize(points)
            val jsonString = serializeToJson(points)
            val jsonBytes = jsonString.toByteArray(Charsets.UTF_8)
            
            // Binary should be at least 5x smaller than JSON
            val ratio = jsonBytes.size.toDouble() / binaryBytes.size.toDouble()
            assert(ratio >= 5.0) {
                "Binary size (${ binaryBytes.size}) should be at least 5x smaller than JSON (${jsonBytes.size}). Ratio: $ratio"
            }
        }
    }

    /**
     * Verify calculated size matches actual serialized size.
     */
    test("calculateSerializedSize returns correct size") {
        checkAll(100, Arb.int(0..1000)) { pointCount ->
            val expectedSize = pointCount * StrokePointSerializer.BYTES_PER_POINT
            StrokePointSerializer.calculateSerializedSize(pointCount) shouldBe expectedSize
        }
    }

    /**
     * Verify size efficiency for typical use case (500 points).
     */
    test("500 points produces 12KB binary (vs ~60KB JSON)") {
        val points = (1..500).map { i ->
            StrokePoint(
                x = i * 2f,
                y = i * 3f,
                pressure = 0.5f,
                tiltX = 0.1f,
                tiltY = -0.1f,
                timestamp = System.currentTimeMillis()
            )
        }
        
        val binaryBytes = StrokePointSerializer.serialize(points)
        val jsonString = serializeToJson(points)
        
        // Binary should be exactly 12KB (500 * 24 bytes)
        binaryBytes.size shouldBe 12000
        
        // JSON should be significantly larger
        assert(jsonString.length > binaryBytes.size * 5) {
            "JSON (${jsonString.length} chars) should be at least 5x larger than binary (${binaryBytes.size} bytes)"
        }
    }
})
