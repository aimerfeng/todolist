package com.premiumtodo.presentation.canvas

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.VectorConverter
import androidx.compose.animation.core.spring
import androidx.compose.ui.geometry.Offset
import com.premiumtodo.domain.model.Viewport
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch

/**
 * Controller for viewport transformations with spring physics.
 * Handles pinch-to-zoom (25%-400%) and pan operations with natural deceleration.
 * 
 * Requirements: 6.2, 6.4
 */
class ViewportController(
    private val scope: CoroutineScope,
    private val onViewportChanged: (Viewport) -> Unit
) {
    companion object {
        const val MIN_SCALE = 0.25f
        const val MAX_SCALE = 4.0f
        
        // Spring physics configuration for natural deceleration
        private val SPRING_SPEC = spring<Float>(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMedium
        )
        
        private val OFFSET_SPRING_SPEC = spring<Offset>(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMedium
        )
    }

    // Current viewport state
    private var currentViewport = Viewport.DEFAULT

    // Animatable values for smooth transitions
    private val animatableScale = Animatable(1f)
    private val animatableOffset = Animatable(Offset.Zero, Offset.VectorConverter)

    /**
     * Get the current viewport state.
     */
    fun getCurrentViewport(): Viewport = currentViewport

    /**
     * Handle pinch-to-zoom gesture.
     * @param scaleFactor The scale factor from the gesture (relative)
     * @param focusPoint The focal point of the zoom gesture
     */
    fun onZoom(scaleFactor: Float, focusPoint: Offset) {
        val newScale = (currentViewport.scale * scaleFactor).coerceIn(MIN_SCALE, MAX_SCALE)
        
        // Adjust offset to keep focus point stationary
        val scaleChange = newScale / currentViewport.scale
        val newOffsetX = focusPoint.x - (focusPoint.x - currentViewport.offsetX) * scaleChange
        val newOffsetY = focusPoint.y - (focusPoint.y - currentViewport.offsetY) * scaleChange

        currentViewport = Viewport(
            offsetX = newOffsetX,
            offsetY = newOffsetY,
            scale = newScale
        )
        onViewportChanged(currentViewport)
    }

    /**
     * Handle pan gesture.
     * @param delta The pan delta in screen coordinates
     */
    fun onPan(delta: Offset) {
        // Convert screen delta to canvas delta based on current scale
        val canvasDeltaX = delta.x / currentViewport.scale
        val canvasDeltaY = delta.y / currentViewport.scale

        currentViewport = currentViewport.copy(
            offsetX = currentViewport.offsetX - canvasDeltaX,
            offsetY = currentViewport.offsetY - canvasDeltaY
        )
        onViewportChanged(currentViewport)
    }

    /**
     * Handle fling gesture with spring physics deceleration.
     * @param velocity The fling velocity in screen coordinates
     */
    fun onFling(velocity: Offset) {
        scope.launch {
            val targetOffset = Offset(
                x = currentViewport.offsetX - velocity.x / currentViewport.scale * 0.3f,
                y = currentViewport.offsetY - velocity.y / currentViewport.scale * 0.3f
            )

            animatableOffset.snapTo(Offset(currentViewport.offsetX, currentViewport.offsetY))
            animatableOffset.animateTo(
                targetValue = targetOffset,
                animationSpec = OFFSET_SPRING_SPEC
            ) {
                currentViewport = currentViewport.copy(
                    offsetX = value.x,
                    offsetY = value.y
                )
                onViewportChanged(currentViewport)
            }
        }
    }

    /**
     * Animate scale to a target value with spring physics.
     * @param targetScale The target scale value (will be clamped)
     * @param focusPoint The focal point for the zoom
     */
    fun animateScaleTo(targetScale: Float, focusPoint: Offset) {
        val clampedTarget = targetScale.coerceIn(MIN_SCALE, MAX_SCALE)
        
        scope.launch {
            val startScale = currentViewport.scale
            val startOffsetX = currentViewport.offsetX
            val startOffsetY = currentViewport.offsetY

            animatableScale.snapTo(startScale)
            animatableScale.animateTo(
                targetValue = clampedTarget,
                animationSpec = SPRING_SPEC
            ) {
                val scaleChange = value / startScale
                val newOffsetX = focusPoint.x - (focusPoint.x - startOffsetX) * scaleChange
                val newOffsetY = focusPoint.y - (focusPoint.y - startOffsetY) * scaleChange

                currentViewport = Viewport(
                    offsetX = newOffsetX,
                    offsetY = newOffsetY,
                    scale = value
                )
                onViewportChanged(currentViewport)
            }
        }
    }

    /**
     * Double-tap to zoom to fit content width with spring animation.
     * @param contentWidth The width of the content to fit
     * @param screenWidth The width of the screen
     * @param tapPoint The point where the double-tap occurred
     */
    fun doubleTapToFit(contentWidth: Float, screenWidth: Float, tapPoint: Offset) {
        val targetScale = if (currentViewport.scale < 1f) {
            1f // Zoom to 100%
        } else if (currentViewport.scale < 2f) {
            2f // Zoom to 200%
        } else {
            1f // Reset to 100%
        }
        animateScaleTo(targetScale, tapPoint)
    }

    /**
     * Set viewport directly without animation.
     * @param viewport The new viewport state
     */
    fun setViewport(viewport: Viewport) {
        currentViewport = viewport.withClampedScale()
        onViewportChanged(currentViewport)
    }

    /**
     * Reset viewport to default state with animation.
     */
    fun resetViewport() {
        scope.launch {
            animatableScale.snapTo(currentViewport.scale)
            animatableOffset.snapTo(Offset(currentViewport.offsetX, currentViewport.offsetY))

            // Animate both scale and offset simultaneously
            launch {
                animatableScale.animateTo(1f, SPRING_SPEC) {
                    currentViewport = currentViewport.copy(scale = value)
                    onViewportChanged(currentViewport)
                }
            }
            launch {
                animatableOffset.animateTo(Offset.Zero, OFFSET_SPRING_SPEC) {
                    currentViewport = currentViewport.copy(
                        offsetX = value.x,
                        offsetY = value.y
                    )
                    onViewportChanged(currentViewport)
                }
            }
        }
    }
}
