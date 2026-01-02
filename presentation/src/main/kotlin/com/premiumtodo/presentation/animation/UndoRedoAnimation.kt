package com.premiumtodo.presentation.animation

import androidx.compose.animation.core.*
import androidx.compose.runtime.*
import androidx.compose.ui.graphics.Color
import com.premiumtodo.domain.model.Stroke
import kotlinx.coroutines.delay

/**
 * Undo/Redo animation utilities.
 * 
 * Implements animations for:
 * - Stroke disappear animation on undo (Requirements: 13.2)
 * - Stroke redraw animation on redo (Requirements: 13.3)
 */
object UndoRedoAnimation {
    
    /**
     * Duration of the undo animation in milliseconds.
     */
    const val UNDO_DURATION_MS = 250
    
    /**
     * Duration of the redo animation in milliseconds.
     */
    const val REDO_DURATION_MS = 300
    
    /**
     * Delay between stroke point animations for redraw effect.
     */
    const val REDRAW_POINT_DELAY_MS = 2L
}

/**
 * Animation type for stroke operations.
 */
enum class StrokeAnimationType {
    NONE,
    APPEARING,    // Stroke is appearing (redo)
    DISAPPEARING  // Stroke is disappearing (undo)
}

/**
 * State holder for a single stroke's animation.
 */
@Stable
class StrokeAnimationState(
    val strokeId: String,
    initialType: StrokeAnimationType = StrokeAnimationType.NONE
) {
    var animationType by mutableStateOf(initialType)
        private set
    
    var progress by mutableFloatStateOf(if (initialType == StrokeAnimationType.NONE) 1f else 0f)
        private set
    
    var isAnimating by mutableStateOf(initialType != StrokeAnimationType.NONE)
        private set
    
    fun startAppearing() {
        animationType = StrokeAnimationType.APPEARING
        progress = 0f
        isAnimating = true
    }
    
    fun startDisappearing() {
        animationType = StrokeAnimationType.DISAPPEARING
        progress = 1f
        isAnimating = true
    }
    
    fun updateProgress(newProgress: Float) {
        progress = newProgress
    }
    
    fun completeAnimation() {
        isAnimating = false
        animationType = StrokeAnimationType.NONE
        progress = if (animationType == StrokeAnimationType.APPEARING) 1f else 0f
    }
}

/**
 * Manager for undo/redo animations across multiple strokes.
 */
class UndoRedoAnimationManager {
    
    private val strokeAnimations = mutableStateMapOf<String, StrokeAnimationState>()
    
    /**
     * Get the animation state for a stroke.
     */
    fun getAnimationState(strokeId: String): StrokeAnimationState? {
        return strokeAnimations[strokeId]
    }
    
    /**
     * Start undo animation for a stroke (disappearing).
     */
    fun startUndoAnimation(strokeId: String): StrokeAnimationState {
        val state = StrokeAnimationState(strokeId, StrokeAnimationType.DISAPPEARING)
        state.updateProgress(1f)
        strokeAnimations[strokeId] = state
        return state
    }
    
    /**
     * Start redo animation for a stroke (appearing).
     */
    fun startRedoAnimation(strokeId: String): StrokeAnimationState {
        val state = StrokeAnimationState(strokeId, StrokeAnimationType.APPEARING)
        state.updateProgress(0f)
        strokeAnimations[strokeId] = state
        return state
    }
    
    /**
     * Complete and remove animation state for a stroke.
     */
    fun completeAnimation(strokeId: String) {
        strokeAnimations[strokeId]?.completeAnimation()
        strokeAnimations.remove(strokeId)
    }
    
    /**
     * Check if a stroke is currently animating.
     */
    fun isAnimating(strokeId: String): Boolean {
        return strokeAnimations[strokeId]?.isAnimating == true
    }
    
    /**
     * Get the current visibility/progress for a stroke.
     * Returns 1.0 for fully visible, 0.0 for invisible.
     */
    fun getStrokeVisibility(strokeId: String): Float {
        val state = strokeAnimations[strokeId] ?: return 1f
        return when (state.animationType) {
            StrokeAnimationType.APPEARING -> state.progress
            StrokeAnimationType.DISAPPEARING -> state.progress
            StrokeAnimationType.NONE -> 1f
        }
    }
    
    /**
     * Clear all animations.
     */
    fun clear() {
        strokeAnimations.clear()
    }
}

/**
 * Remember an undo/redo animation manager.
 */
@Composable
fun rememberUndoRedoAnimationManager(): UndoRedoAnimationManager {
    return remember { UndoRedoAnimationManager() }
}

/**
 * Composable that animates a stroke disappearing (undo).
 * 
 * @param strokeId The ID of the stroke being undone
 * @param onAnimationComplete Callback when animation completes
 * @return Current visibility (1.0 = visible, 0.0 = invisible)
 */
@Composable
fun animateStrokeUndo(
    strokeId: String,
    onAnimationComplete: () -> Unit = {}
): State<Float> {
    val visibility = remember(strokeId) { Animatable(1f) }
    
    LaunchedEffect(strokeId) {
        // Animate from visible (1) to invisible (0)
        visibility.animateTo(
            targetValue = 0f,
            animationSpec = tween(
                durationMillis = UndoRedoAnimation.UNDO_DURATION_MS,
                easing = FastOutSlowInEasing
            )
        )
        onAnimationComplete()
    }
    
    return visibility.asState()
}

/**
 * Composable that animates a stroke appearing (redo).
 * Simulates the stroke being redrawn point by point.
 * 
 * @param strokeId The ID of the stroke being redone
 * @param pointCount Number of points in the stroke (for redraw simulation)
 * @param onAnimationComplete Callback when animation completes
 * @return Current draw progress (0.0 = not drawn, 1.0 = fully drawn)
 */
@Composable
fun animateStrokeRedo(
    strokeId: String,
    pointCount: Int = 100,
    onAnimationComplete: () -> Unit = {}
): State<Float> {
    val drawProgress = remember(strokeId) { Animatable(0f) }
    
    LaunchedEffect(strokeId) {
        // Animate from not drawn (0) to fully drawn (1)
        // Use a slightly bouncy spring for a natural redraw feel
        drawProgress.animateTo(
            targetValue = 1f,
            animationSpec = spring(
                dampingRatio = Spring.DampingRatioLowBouncy,
                stiffness = Spring.StiffnessMedium
            )
        )
        onAnimationComplete()
    }
    
    return drawProgress.asState()
}

/**
 * Calculate the number of visible points for a stroke during redo animation.
 * 
 * @param totalPoints Total number of points in the stroke
 * @param progress Animation progress (0.0 to 1.0)
 * @return Number of points that should be visible
 */
fun calculateVisiblePointCount(totalPoints: Int, progress: Float): Int {
    return (totalPoints * progress).toInt().coerceIn(0, totalPoints)
}

/**
 * Calculate the opacity for a stroke during undo animation.
 * 
 * @param progress Animation progress (1.0 = visible, 0.0 = invisible)
 * @return Opacity value for rendering
 */
fun calculateUndoOpacity(progress: Float): Float {
    // Use ease-out for natural fade
    return progress * progress
}

/**
 * Calculate the scale for a stroke during undo animation.
 * Provides a subtle shrink effect as the stroke disappears.
 * 
 * @param progress Animation progress (1.0 = visible, 0.0 = invisible)
 * @return Scale value for rendering
 */
fun calculateUndoScale(progress: Float): Float {
    // Slight shrink as it disappears
    return 0.9f + (progress * 0.1f)
}

/**
 * Data class representing the visual state of a stroke during animation.
 */
data class StrokeAnimationVisualState(
    val opacity: Float,
    val scale: Float,
    val visiblePointRatio: Float,
    val isVisible: Boolean
)

/**
 * Calculate the complete visual state for a stroke during undo animation.
 * 
 * @param progress Animation progress (1.0 = visible, 0.0 = invisible)
 * @return Visual state for rendering
 */
fun calculateUndoVisualState(progress: Float): StrokeAnimationVisualState {
    return StrokeAnimationVisualState(
        opacity = calculateUndoOpacity(progress),
        scale = calculateUndoScale(progress),
        visiblePointRatio = 1f, // All points visible during undo
        isVisible = progress > 0.01f
    )
}

/**
 * Calculate the complete visual state for a stroke during redo animation.
 * 
 * @param progress Animation progress (0.0 = not drawn, 1.0 = fully drawn)
 * @return Visual state for rendering
 */
fun calculateRedoVisualState(progress: Float): StrokeAnimationVisualState {
    return StrokeAnimationVisualState(
        opacity = 1f, // Full opacity during redo
        scale = 1f,   // Full scale during redo
        visiblePointRatio = progress, // Progressive reveal
        isVisible = progress > 0.01f
    )
}

/**
 * Composable that manages undo/redo animations for a list of strokes.
 * 
 * @param undoingStrokeIds List of stroke IDs currently being undone
 * @param redoingStrokeIds List of stroke IDs currently being redone
 * @param onUndoComplete Callback when an undo animation completes
 * @param onRedoComplete Callback when a redo animation completes
 */
@Composable
fun UndoRedoAnimationController(
    undoingStrokeIds: List<String>,
    redoingStrokeIds: List<String>,
    onUndoComplete: (String) -> Unit = {},
    onRedoComplete: (String) -> Unit = {}
) {
    // Animate undo operations
    undoingStrokeIds.forEach { strokeId ->
        val visibility by animateStrokeUndo(
            strokeId = strokeId,
            onAnimationComplete = { onUndoComplete(strokeId) }
        )
    }
    
    // Animate redo operations
    redoingStrokeIds.forEach { strokeId ->
        val progress by animateStrokeRedo(
            strokeId = strokeId,
            onAnimationComplete = { onRedoComplete(strokeId) }
        )
    }
}

/**
 * Extension function to get animated stroke data for rendering.
 * 
 * @param animationManager The animation manager
 * @return Pair of (visible points ratio, opacity)
 */
fun Stroke.getAnimationState(animationManager: UndoRedoAnimationManager): Pair<Float, Float> {
    val state = animationManager.getAnimationState(this.id)
    
    return when (state?.animationType) {
        StrokeAnimationType.APPEARING -> {
            Pair(state.progress, 1f)
        }
        StrokeAnimationType.DISAPPEARING -> {
            Pair(1f, state.progress)
        }
        else -> Pair(1f, 1f)
    }
}
