package com.premiumtodo.ink.brush

import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.floats.shouldBeGreaterThan
import io.kotest.matchers.floats.shouldBeGreaterThanOrEqual
import io.kotest.matchers.shouldBe
import io.kotest.property.Arb
import io.kotest.property.arbitrary.float
import io.kotest.property.arbitrary.filter
import io.kotest.property.checkAll
import io.kotest.property.PropTestConfig
import kotlin.math.abs
import kotlin.math.sqrt

/**
 * Property 4: Brush Width Tilt Relationship
 * 
 * *For any* tilt angle, when the stylus is tilted (side-stroke), the calculated 
 * brush width SHALL be greater than when the stylus is upright, for the same 
 * pressure value.
 * 
 * **Validates: Requirements 2.2, 4.3, 4.4**
 * 
 * Feature: premium-todo-app, Property 4: Brush Width Tilt Relationship
 */
class BrushWidthTiltPropertyTest : FunSpec({

    val config = PropTestConfig(iterations = 100)

    // Generators
    val pressureArb = Arb.float(0f, 1f)
    val tiltArb = Arb.float(-1f, 1f)
    
    // Generator for non-zero tilt (at least some tilt)
    val nonZeroTiltArb = Arb.float(-1f, 1f).filter { abs(it) > 0.1f }

    /**
     * Helper function to calculate tilt magnitude
     */
    fun tiltMagnitude(tiltX: Float, tiltY: Float): Float {
        val magnitude = sqrt(tiltX * tiltX + tiltY * tiltY)
        return (magnitude / 1.414f).coerceIn(0f, 1f)
    }

    context("Property 4: Brush Width Tilt Relationship") {

        context("FountainPenBrush") {

            test("tilted stylus produces wider stroke than upright stylus") {
                val brush = FountainPenBrush.default()

                checkAll(config, pressureArb, nonZeroTiltArb, nonZeroTiltArb) { pressure, tiltX, tiltY ->
                    val widthUpright = brush.calculateWidth(pressure, 0f, 0f)
                    val widthTilted = brush.calculateWidth(pressure, tiltX, tiltY)

                    // Property: tilted width should be greater than upright width
                    widthTilted shouldBeGreaterThan widthUpright
                }
            }

            test("greater tilt produces wider or equal stroke") {
                val brush = FountainPenBrush.default()

                checkAll(config, pressureArb, tiltArb, tiltArb, tiltArb, tiltArb) { pressure, t1x, t1y, t2x, t2y ->
                    val tilt1 = tiltMagnitude(t1x, t1y)
                    val tilt2 = tiltMagnitude(t2x, t2y)

                    val width1 = brush.calculateWidth(pressure, t1x, t1y)
                    val width2 = brush.calculateWidth(pressure, t2x, t2y)

                    // Property: greater tilt should produce wider or equal stroke
                    if (tilt2 > tilt1) {
                        width2 shouldBeGreaterThanOrEqual width1
                    } else if (tilt1 > tilt2) {
                        width1 shouldBeGreaterThanOrEqual width2
                    }
                }
            }

            test("zero tilt produces base width") {
                val brush = FountainPenBrush.default()

                checkAll(config, pressureArb) { pressure ->
                    val widthAtZeroTilt = brush.calculateWidth(pressure, 0f, 0f)
                    val expectedBaseWidth = brush.minWidth + (brush.maxWidth - brush.minWidth) * pressure

                    // At zero tilt, width should equal base width
                    widthAtZeroTilt shouldBe expectedBaseWidth
                }
            }
        }

        context("PencilBrush") {

            test("tilted stylus produces wider stroke than upright stylus (shading effect)") {
                val brush = PencilBrush.default()

                checkAll(config, pressureArb, nonZeroTiltArb, nonZeroTiltArb) { pressure, tiltX, tiltY ->
                    val widthUpright = brush.calculateWidth(pressure, 0f, 0f)
                    val widthTilted = brush.calculateWidth(pressure, tiltX, tiltY)

                    // Property: tilted width should be greater than upright width
                    // Pencil has more pronounced tilt effect for shading
                    widthTilted shouldBeGreaterThan widthUpright
                }
            }

            test("greater tilt produces wider or equal stroke") {
                val brush = PencilBrush.default()

                checkAll(config, pressureArb, tiltArb, tiltArb, tiltArb, tiltArb) { pressure, t1x, t1y, t2x, t2y ->
                    val tilt1 = tiltMagnitude(t1x, t1y)
                    val tilt2 = tiltMagnitude(t2x, t2y)

                    val width1 = brush.calculateWidth(pressure, t1x, t1y)
                    val width2 = brush.calculateWidth(pressure, t2x, t2y)

                    if (tilt2 > tilt1) {
                        width2 shouldBeGreaterThanOrEqual width1
                    } else if (tilt1 > tilt2) {
                        width1 shouldBeGreaterThanOrEqual width2
                    }
                }
            }

            test("pencil tilt effect is more pronounced than fountain pen") {
                val pencil = PencilBrush.default()
                val fountainPen = FountainPenBrush.default()

                checkAll(config, pressureArb, nonZeroTiltArb, nonZeroTiltArb) { pressure, tiltX, tiltY ->
                    // Calculate tilt bonus ratio for each brush
                    val pencilUpright = pencil.calculateWidth(pressure, 0f, 0f)
                    val pencilTilted = pencil.calculateWidth(pressure, tiltX, tiltY)
                    val pencilTiltRatio = pencilTilted / pencilUpright

                    val penUpright = fountainPen.calculateWidth(pressure, 0f, 0f)
                    val penTilted = fountainPen.calculateWidth(pressure, tiltX, tiltY)
                    val penTiltRatio = penTilted / penUpright

                    // Pencil should have more pronounced tilt effect (for shading)
                    pencilTiltRatio shouldBeGreaterThanOrEqual penTiltRatio
                }
            }

            test("soft pencil (6B) produces wider strokes than hard pencil (2H) at same tilt") {
                val softPencil = PencilBrush.soft6B()
                val hardPencil = PencilBrush.hard2H()

                checkAll(config, pressureArb, tiltArb, tiltArb) { pressure, tiltX, tiltY ->
                    val softWidth = softPencil.calculateWidth(pressure, tiltX, tiltY)
                    val hardWidth = hardPencil.calculateWidth(pressure, tiltX, tiltY)

                    // Soft pencil should produce wider strokes
                    softWidth shouldBeGreaterThanOrEqual hardWidth
                }
            }
        }

        context("All brush types") {

            test("tilt effect is symmetric for X and Y axes") {
                val brushes = listOf(
                    FountainPenBrush.default(),
                    PencilBrush.default()
                )

                brushes.forEach { brush ->
                    checkAll(config, pressureArb, tiltArb) { pressure, tilt ->
                        val widthTiltX = brush.calculateWidth(pressure, tilt, 0f)
                        val widthTiltY = brush.calculateWidth(pressure, 0f, tilt)

                        // Tilt effect should be symmetric
                        widthTiltX shouldBe widthTiltY
                    }
                }
            }
        }
    }
})
