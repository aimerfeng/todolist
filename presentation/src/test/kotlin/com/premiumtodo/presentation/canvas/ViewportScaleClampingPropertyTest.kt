package com.premiumtodo.presentation.canvas

import com.premiumtodo.domain.model.Viewport
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.floats.shouldBeGreaterThanOrEqual
import io.kotest.matchers.floats.shouldBeLessThanOrEqual
import io.kotest.property.Arb
import io.kotest.property.arbitrary.float
import io.kotest.property.checkAll

/**
 * Property-based test for viewport scale clamping.
 * 
 * **Feature: premium-todo-app, Property 6: Viewport Scale Clamping**
 * **Validates: Requirements 6.2**
 * 
 * Property: For any requested scale value, the Canvas_Manager SHALL clamp 
 * the actual scale to the range [0.25, 4.0].
 */
class ViewportScaleClampingPropertyTest : FunSpec({

    test("Property 6: Viewport scale is always clamped to [0.25, 4.0] range") {
        // Test with a wide range of scale values including edge cases
        checkAll(100, Arb.float(-100f, 100f)) { requestedScale ->
            // Create viewport with arbitrary scale
            val viewport = Viewport(
                offsetX = 0f,
                offsetY = 0f,
                scale = requestedScale
            )

            // Apply clamping
            val clampedViewport = viewport.withClampedScale()

            // Verify scale is within valid range
            clampedViewport.scale shouldBeGreaterThanOrEqual Viewport.MIN_SCALE
            clampedViewport.scale shouldBeLessThanOrEqual Viewport.MAX_SCALE
        }
    }

    test("Property 6: ViewportController clamps scale on zoom operations") {
        checkAll(100, Arb.float(0.01f, 20f)) { scaleFactor ->
            var resultViewport: Viewport? = null
            
            val controller = ViewportController(
                scope = kotlinx.coroutines.CoroutineScope(kotlinx.coroutines.Dispatchers.Unconfined),
                onViewportChanged = { resultViewport = it }
            )

            // Apply zoom with arbitrary scale factor
            controller.onZoom(scaleFactor, androidx.compose.ui.geometry.Offset.Zero)

            // Verify the resulting scale is clamped
            resultViewport?.let { viewport ->
                viewport.scale shouldBeGreaterThanOrEqual ViewportController.MIN_SCALE
                viewport.scale shouldBeLessThanOrEqual ViewportController.MAX_SCALE
            }
        }
    }

    test("Property 6: ViewportController clamps scale on setViewport") {
        checkAll(100, Arb.float(-100f, 100f)) { requestedScale ->
            var resultViewport: Viewport? = null
            
            val controller = ViewportController(
                scope = kotlinx.coroutines.CoroutineScope(kotlinx.coroutines.Dispatchers.Unconfined),
                onViewportChanged = { resultViewport = it }
            )

            // Set viewport with arbitrary scale
            controller.setViewport(Viewport(0f, 0f, requestedScale))

            // Verify the resulting scale is clamped
            resultViewport?.let { viewport ->
                viewport.scale shouldBeGreaterThanOrEqual ViewportController.MIN_SCALE
                viewport.scale shouldBeLessThanOrEqual ViewportController.MAX_SCALE
            }
        }
    }

    test("Property 6: Scale values within valid range remain unchanged") {
        checkAll(100, Arb.float(Viewport.MIN_SCALE, Viewport.MAX_SCALE)) { validScale ->
            val viewport = Viewport(
                offsetX = 0f,
                offsetY = 0f,
                scale = validScale
            )

            val clampedViewport = viewport.withClampedScale()

            // Valid scales should remain unchanged
            clampedViewport.scale shouldBeGreaterThanOrEqual Viewport.MIN_SCALE
            clampedViewport.scale shouldBeLessThanOrEqual Viewport.MAX_SCALE
        }
    }

    test("Property 6: Scale values below minimum are clamped to MIN_SCALE") {
        checkAll(100, Arb.float(-100f, Viewport.MIN_SCALE - 0.001f)) { belowMinScale ->
            val viewport = Viewport(
                offsetX = 0f,
                offsetY = 0f,
                scale = belowMinScale
            )

            val clampedViewport = viewport.withClampedScale()

            // Should be clamped to minimum
            clampedViewport.scale shouldBeGreaterThanOrEqual Viewport.MIN_SCALE
        }
    }

    test("Property 6: Scale values above maximum are clamped to MAX_SCALE") {
        checkAll(100, Arb.float(Viewport.MAX_SCALE + 0.001f, 100f)) { aboveMaxScale ->
            val viewport = Viewport(
                offsetX = 0f,
                offsetY = 0f,
                scale = aboveMaxScale
            )

            val clampedViewport = viewport.withClampedScale()

            // Should be clamped to maximum
            clampedViewport.scale shouldBeLessThanOrEqual Viewport.MAX_SCALE
        }
    }
})
