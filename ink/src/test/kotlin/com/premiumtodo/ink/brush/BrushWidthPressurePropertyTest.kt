package com.premiumtodo.ink.brush

import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.floats.shouldBeGreaterThanOrEqual
import io.kotest.matchers.floats.shouldBeLessThanOrEqual
import io.kotest.matchers.shouldBe
import io.kotest.property.Arb
import io.kotest.property.arbitrary.float
import io.kotest.property.arbitrary.bind
import io.kotest.property.checkAll
import io.kotest.property.PropTestConfig

/**
 * Property 3: Brush Width Pressure Relationship
 * 
 * *For any* pressure value p in range [0.0, 1.0], the calculated brush width 
 * SHALL be monotonically non-decreasing with respect to pressure 
 * (higher pressure = wider or equal stroke).
 * 
 * **Validates: Requirements 2.1, 3.1**
 * 
 * Feature: premium-todo-app, Property 3: Brush Width Pressure Relationship
 */
class BrushWidthPressurePropertyTest : FunSpec({

    val config = PropTestConfig(iterations = 100)

    // Generators for valid input ranges
    val pressureArb = Arb.float(0f, 1f)
    val tiltArb = Arb.float(-1f, 1f)

    context("Property 3: Brush Width Pressure Relationship") {

        test("FountainPenBrush: higher pressure produces wider or equal stroke width") {
            val brush = FountainPenBrush.default()

            checkAll(config, pressureArb, pressureArb, tiltArb, tiltArb) { p1, p2, tiltX, tiltY ->
                val lowerPressure = minOf(p1, p2)
                val higherPressure = maxOf(p1, p2)

                val widthAtLowerPressure = brush.calculateWidth(lowerPressure, tiltX, tiltY)
                val widthAtHigherPressure = brush.calculateWidth(higherPressure, tiltX, tiltY)

                // Property: width should be monotonically non-decreasing with pressure
                widthAtHigherPressure shouldBeGreaterThanOrEqual widthAtLowerPressure
            }
        }

        test("FountainPenBrush: width stays within valid bounds") {
            val brush = FountainPenBrush.default()

            checkAll(config, pressureArb, tiltArb, tiltArb) { pressure, tiltX, tiltY ->
                val width = brush.calculateWidth(pressure, tiltX, tiltY)

                // Width should be at least minWidth
                width shouldBeGreaterThanOrEqual brush.minWidth

                // Width should not exceed maxWidth * 1.5 (accounting for tilt bonus)
                width shouldBeLessThanOrEqual brush.maxWidth * 1.5f
            }
        }

        test("FountainPenBrush fine: higher pressure produces wider or equal stroke width") {
            val brush = FountainPenBrush.fine()

            checkAll(config, pressureArb, pressureArb, tiltArb, tiltArb) { p1, p2, tiltX, tiltY ->
                val lowerPressure = minOf(p1, p2)
                val higherPressure = maxOf(p1, p2)

                val widthAtLowerPressure = brush.calculateWidth(lowerPressure, tiltX, tiltY)
                val widthAtHigherPressure = brush.calculateWidth(higherPressure, tiltX, tiltY)

                widthAtHigherPressure shouldBeGreaterThanOrEqual widthAtLowerPressure
            }
        }

        test("FountainPenBrush bold: higher pressure produces wider or equal stroke width") {
            val brush = FountainPenBrush.bold()

            checkAll(config, pressureArb, pressureArb, tiltArb, tiltArb) { p1, p2, tiltX, tiltY ->
                val lowerPressure = minOf(p1, p2)
                val higherPressure = maxOf(p1, p2)

                val widthAtLowerPressure = brush.calculateWidth(lowerPressure, tiltX, tiltY)
                val widthAtHigherPressure = brush.calculateWidth(higherPressure, tiltX, tiltY)

                widthAtHigherPressure shouldBeGreaterThanOrEqual widthAtLowerPressure
            }
        }

        test("FountainPenBrush: minimum pressure produces minimum width (at zero tilt)") {
            val brush = FountainPenBrush.default()

            val widthAtMinPressure = brush.calculateWidth(0f, 0f, 0f)

            widthAtMinPressure shouldBe brush.minWidth
        }

        test("FountainPenBrush: maximum pressure produces maximum width (at zero tilt)") {
            val brush = FountainPenBrush.default()

            val widthAtMaxPressure = brush.calculateWidth(1f, 0f, 0f)

            widthAtMaxPressure shouldBe brush.maxWidth
        }
    }
})
