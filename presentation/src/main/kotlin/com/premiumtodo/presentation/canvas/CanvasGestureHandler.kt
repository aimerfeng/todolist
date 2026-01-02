package com.premiumtodo.presentation.canvas

import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.calculateCentroid
import androidx.compose.foundation.gestures.calculateCentroidSize
import androidx.compose.foundation.gestures.calculatePan
import androidx.compose.foundation.gestures.calculateZoom
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.input.pointer.PointerInputScope
import androidx.compose.ui.input.pointer.positionChanged
import kotlin.math.abs

/**
 * Gesture handler for canvas interactions including pinch-to-zoom and pan.
 * 
 * Requirements: 6.2, 6.4
 */
object CanvasGestureHandler {

    /**
     * Detects transform gestures (zoom and pan) on the canvas.
     * 
     * @param onZoom Called when a zoom gesture is detected with scale factor and focus point
     * @param onPan Called when a pan gesture is detected with delta offset
     * @param onFling Called when a fling gesture ends with velocity
     * @param onDoubleTap Called when a double-tap is detected with tap position
     */
    suspend fun PointerInputScope.detectCanvasGestures(
        onZoom: (scaleFactor: Float, focusPoint: Offset) -> Unit,
        onPan: (delta: Offset) -> Unit,
        onFling: (velocity: Offset) -> Unit,
        onDoubleTap: (position: Offset) -> Unit
    ) {
        var lastTapTime = 0L
        var lastTapPosition = Offset.Zero
        val doubleTapTimeout = 300L
        val doubleTapSlop = 100f

        awaitEachGesture {
            val firstDown = awaitFirstDown(requireUnconsumed = false)
            val firstDownTime = System.currentTimeMillis()
            val firstDownPosition = firstDown.position

            // Check for double-tap
            if (firstDownTime - lastTapTime < doubleTapTimeout &&
                (firstDownPosition - lastTapPosition).getDistance() < doubleTapSlop
            ) {
                onDoubleTap(firstDownPosition)
                lastTapTime = 0L
                return@awaitEachGesture
            }

            var zoom = 1f
            var pan = Offset.Zero
            var pastTouchSlop = false
            val touchSlop = viewConfiguration.touchSlop
            var lockedToPanZoom = false

            var lastCentroid = firstDownPosition
            var lastTime = firstDownTime
            var velocity = Offset.Zero

            do {
                val event = awaitPointerEvent()
                val canceled = event.changes.any { it.isConsumed }
                if (!canceled) {
                    val zoomChange = event.calculateZoom()
                    val panChange = event.calculatePan()
                    val centroid = event.calculateCentroid()
                    val centroidSize = event.calculateCentroidSize()

                    if (!pastTouchSlop) {
                        zoom *= zoomChange
                        pan += panChange

                        val centroidSizeChange = abs(centroidSize - viewConfiguration.touchSlop)
                        val panMotion = pan.getDistance()

                        if (centroidSizeChange > touchSlop || panMotion > touchSlop) {
                            pastTouchSlop = true
                            lockedToPanZoom = centroidSizeChange > panMotion
                        }
                    }

                    if (pastTouchSlop) {
                        if (zoomChange != 1f) {
                            onZoom(zoomChange, centroid)
                        }
                        if (panChange != Offset.Zero) {
                            onPan(panChange)
                        }

                        // Calculate velocity for fling
                        val currentTime = System.currentTimeMillis()
                        val dt = (currentTime - lastTime).coerceAtLeast(1L)
                        velocity = Offset(
                            x = (centroid.x - lastCentroid.x) / dt * 1000f,
                            y = (centroid.y - lastCentroid.y) / dt * 1000f
                        )
                        lastCentroid = centroid
                        lastTime = currentTime

                        event.changes.forEach {
                            if (it.positionChanged()) {
                                it.consume()
                            }
                        }
                    }
                }
            } while (event.changes.any { it.pressed })

            // Handle fling on gesture end
            if (pastTouchSlop && velocity.getDistance() > 100f) {
                onFling(velocity)
            }

            // Record tap for double-tap detection
            if (!pastTouchSlop) {
                lastTapTime = firstDownTime
                lastTapPosition = firstDownPosition
            }
        }
    }
}
