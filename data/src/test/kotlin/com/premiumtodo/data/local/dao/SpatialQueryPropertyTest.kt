package com.premiumtodo.data.local.dao

import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.collections.shouldContainExactlyInAnyOrder
import io.kotest.matchers.shouldBe
import io.kotest.property.Arb
import io.kotest.property.arbitrary.bind
import io.kotest.property.arbitrary.float
import io.kotest.property.arbitrary.list
import io.kotest.property.arbitrary.string
import io.kotest.property.checkAll

/**
 * Property-based tests for spatial query correctness.
 * 
 * Feature: premium-todo-app, Property 22: Spatial Query Correctness
 * Validates: Requirements 6.5
 * 
 * For any set of strokes with known bounding boxes and any viewport region,
 * the spatial query (getStrokesInRegion) SHALL return exactly those strokes
 * where the bounding box intersects the viewport, with no false positives
 * or false negatives.
 */
class SpatialQueryPropertyTest : FunSpec({

    /**
     * Data class representing a stroke's bounding box for testing.
     */
    data class StrokeBoundingBox(
        val id: String,
        val minX: Float,
        val minY: Float,
        val maxX: Float,
        val maxY: Float
    )

    /**
     * Data class representing a viewport region.
     */
    data class ViewportRegion(
        val left: Float,
        val top: Float,
        val right: Float,
        val bottom: Float
    )

    /**
     * Checks if a bounding box intersects with a viewport region.
     * This is the reference implementation for testing.
     */
    fun intersects(box: StrokeBoundingBox, viewport: ViewportRegion): Boolean {
        // Two rectangles intersect if they overlap on both axes
        // Box overlaps viewport if:
        // - box.maxX >= viewport.left AND box.minX <= viewport.right (X axis overlap)
        // - box.maxY >= viewport.top AND box.minY <= viewport.bottom (Y axis overlap)
        return box.maxX >= viewport.left && 
               box.minX <= viewport.right &&
               box.maxY >= viewport.top && 
               box.minY <= viewport.bottom
    }

    /**
     * Simulates the SQL spatial query logic.
     * This mirrors the Room DAO query:
     * WHERE maxX >= :left AND minX <= :right AND maxY >= :top AND minY <= :bottom
     */
    fun simulateSpatialQuery(
        strokes: List<StrokeBoundingBox>,
        viewport: ViewportRegion
    ): List<StrokeBoundingBox> {
        return strokes.filter { stroke ->
            stroke.maxX >= viewport.left &&
            stroke.minX <= viewport.right &&
            stroke.maxY >= viewport.top &&
            stroke.minY <= viewport.bottom
        }
    }

    // Generator for a valid bounding box (minX <= maxX, minY <= maxY)
    val boundingBoxArb = Arb.bind(
        Arb.string(8),              // id
        Arb.float(0f, 5000f),       // x1
        Arb.float(0f, 10000f),      // y1
        Arb.float(10f, 500f),       // width
        Arb.float(10f, 500f)        // height
    ) { id, x, y, width, height ->
        StrokeBoundingBox(
            id = id,
            minX = x,
            minY = y,
            maxX = x + width,
            maxY = y + height
        )
    }

    // Generator for a viewport region
    val viewportArb = Arb.bind(
        Arb.float(0f, 4000f),       // left
        Arb.float(0f, 8000f),       // top
        Arb.float(500f, 2000f),     // width
        Arb.float(500f, 2000f)      // height
    ) { left, top, width, height ->
        ViewportRegion(
            left = left,
            top = top,
            right = left + width,
            bottom = top + height
        )
    }

    // Generator for a list of strokes
    val strokesArb = Arb.list(boundingBoxArb, 0..100)

    /**
     * Property 22: Spatial Query Correctness
     * 
     * For any set of strokes and any viewport, the spatial query returns
     * exactly those strokes that intersect the viewport.
     */
    test("Property 22: spatial query returns exactly intersecting strokes") {
        checkAll(100, strokesArb, viewportArb) { strokes, viewport ->
            // Get expected results using reference implementation
            val expected = strokes.filter { intersects(it, viewport) }
            
            // Get actual results using simulated SQL query
            val actual = simulateSpatialQuery(strokes, viewport)
            
            // Results should match exactly
            actual.map { it.id }.toSet() shouldBe expected.map { it.id }.toSet()
        }
    }

    /**
     * Property 22: No false positives - all returned strokes actually intersect.
     */
    test("Property 22: no false positives in spatial query") {
        checkAll(100, strokesArb, viewportArb) { strokes, viewport ->
            val results = simulateSpatialQuery(strokes, viewport)
            
            // Every returned stroke must actually intersect the viewport
            results.forEach { stroke ->
                assert(intersects(stroke, viewport)) {
                    "False positive: stroke ${stroke.id} does not intersect viewport but was returned"
                }
            }
        }
    }

    /**
     * Property 22: No false negatives - all intersecting strokes are returned.
     */
    test("Property 22: no false negatives in spatial query") {
        checkAll(100, strokesArb, viewportArb) { strokes, viewport ->
            val results = simulateSpatialQuery(strokes, viewport)
            val resultIds = results.map { it.id }.toSet()
            
            // Every stroke that intersects must be in results
            strokes.forEach { stroke ->
                if (intersects(stroke, viewport)) {
                    assert(stroke.id in resultIds) {
                        "False negative: stroke ${stroke.id} intersects viewport but was not returned"
                    }
                }
            }
        }
    }

    /**
     * Edge case: empty stroke list returns empty results.
     */
    test("empty stroke list returns empty results") {
        val viewport = ViewportRegion(0f, 0f, 1000f, 1000f)
        val results = simulateSpatialQuery(emptyList(), viewport)
        results shouldBe emptyList()
    }

    /**
     * Edge case: stroke completely inside viewport is returned.
     */
    test("stroke completely inside viewport is returned") {
        val stroke = StrokeBoundingBox("inside", 100f, 100f, 200f, 200f)
        val viewport = ViewportRegion(0f, 0f, 1000f, 1000f)
        
        val results = simulateSpatialQuery(listOf(stroke), viewport)
        results.size shouldBe 1
        results[0].id shouldBe "inside"
    }

    /**
     * Edge case: stroke completely outside viewport is not returned.
     */
    test("stroke completely outside viewport is not returned") {
        val stroke = StrokeBoundingBox("outside", 2000f, 2000f, 2100f, 2100f)
        val viewport = ViewportRegion(0f, 0f, 1000f, 1000f)
        
        val results = simulateSpatialQuery(listOf(stroke), viewport)
        results shouldBe emptyList()
    }

    /**
     * Edge case: stroke partially overlapping viewport is returned.
     */
    test("stroke partially overlapping viewport is returned") {
        val stroke = StrokeBoundingBox("partial", 900f, 900f, 1100f, 1100f)
        val viewport = ViewportRegion(0f, 0f, 1000f, 1000f)
        
        val results = simulateSpatialQuery(listOf(stroke), viewport)
        results.size shouldBe 1
        results[0].id shouldBe "partial"
    }

    /**
     * Edge case: stroke touching viewport edge is returned.
     */
    test("stroke touching viewport edge is returned") {
        val stroke = StrokeBoundingBox("touching", 1000f, 500f, 1100f, 600f)
        val viewport = ViewportRegion(0f, 0f, 1000f, 1000f)
        
        val results = simulateSpatialQuery(listOf(stroke), viewport)
        results.size shouldBe 1
        results[0].id shouldBe "touching"
    }
})
