package com.premiumtodo.presentation.animation

import androidx.compose.animation.core.*
import androidx.compose.runtime.*
import androidx.compose.ui.graphics.Color
import kotlinx.coroutines.delay

/**
 * Ink drying animation state and utilities.
 * 
 * Implements the wet ink to dry ink transition effect.
 * 
 * Requirements: 2.5, 2.6
 * - Fresh strokes show wet ink highlight effect
 * - After 2 seconds, transition to dry ink with subtle color deepening
 */
object InkDryingAnimation {
    
    /**
     * Duration of the drying animation in milliseconds.
     */
    const val DRYING_DURATION_MS = 2000L
    
    /**
     * Wet ink highlight intensity (0.0 = no highlight, 1.0 = full highlight).
     */
    const val WET_INK_HIGHLIGHT_INTENSITY = 0.3f
    
    /**
     * Dry ink color deepening factor.
     */
    const val DRY_INK_DEEPENING_FACTOR = 0.1f
}

/**
 * State holder for ink drying animation.
 * 
 * @param strokeId The ID of the stroke being animated
 * @param startTime The time when the stroke was created
 */
class InkDryingState(
    val strokeId: String,
    val startTime: Long = System.currentTimeMillis()
) {
    /**
     * Calculate the current dryness level (0.0 = wet, 1.0 = dry).
     */
    fun getDryness(): Float {
        val elapsed = System.currentTimeMillis() - startTime
        return (elapsed.toFloat() / InkDryingAnimation.DRYING_DURATION_MS).coerceIn(0f, 1f)
    }
    
    /**
     * Check if the ink is fully dry.
     */
    fun isDry(): Boolean = getDryness() >= 1f
}

/**
 * Composable that provides animated ink drying state.
 * 
 * @param strokeId The ID of the stroke
 * @param onDryingComplete Callback when drying animation completes
 * @return Current dryness value (0.0 = wet, 1.0 = dry)
 */
@Composable
fun rememberInkDryingAnimation(
    strokeId: String,
    onDryingComplete: () -> Unit = {}
): State<Float> {
    val dryness = remember(strokeId) { Animatable(0f) }
    
    LaunchedEffect(strokeId) {
        // Animate from wet (0) to dry (1) over the drying duration
        dryness.animateTo(
            targetValue = 1f,
            animationSpec = tween(
                durationMillis = InkDryingAnimation.DRYING_DURATION_MS.toInt(),
                easing = EaseOutQuad
            )
        )
        onDryingComplete()
    }
    
    return dryness.asState()
}

/**
 * Calculate the wet ink highlight color based on dryness.
 * 
 * @param baseColor The base ink color
 * @param dryness Current dryness level (0.0 = wet, 1.0 = dry)
 * @return The color with wet ink highlight applied
 */
fun calculateWetInkColor(baseColor: Color, dryness: Float): Color {
    // Wet ink has a slight highlight/sheen effect
    val highlightIntensity = (1f - dryness) * InkDryingAnimation.WET_INK_HIGHLIGHT_INTENSITY
    
    return Color(
        red = (baseColor.red + highlightIntensity).coerceIn(0f, 1f),
        green = (baseColor.green + highlightIntensity).coerceIn(0f, 1f),
        blue = (baseColor.blue + highlightIntensity).coerceIn(0f, 1f),
        alpha = baseColor.alpha
    )
}

/**
 * Calculate the dry ink color with subtle deepening.
 * 
 * @param baseColor The base ink color
 * @param dryness Current dryness level (0.0 = wet, 1.0 = dry)
 * @return The color with dry ink deepening applied
 */
fun calculateDryInkColor(baseColor: Color, dryness: Float): Color {
    // Dry ink has a slightly deeper/darker appearance
    val deepeningFactor = dryness * InkDryingAnimation.DRY_INK_DEEPENING_FACTOR
    
    return Color(
        red = (baseColor.red - deepeningFactor).coerceIn(0f, 1f),
        green = (baseColor.green - deepeningFactor).coerceIn(0f, 1f),
        blue = (baseColor.blue - deepeningFactor).coerceIn(0f, 1f),
        alpha = baseColor.alpha
    )
}

/**
 * Calculate the complete ink color transition from wet to dry.
 * 
 * @param baseColor The base ink color
 * @param dryness Current dryness level (0.0 = wet, 1.0 = dry)
 * @return The interpolated color between wet and dry states
 */
fun calculateInkColor(baseColor: Color, dryness: Float): Color {
    val wetColor = calculateWetInkColor(baseColor, 0f)
    val dryColor = calculateDryInkColor(baseColor, 1f)
    
    // Interpolate between wet and dry colors
    return Color(
        red = lerp(wetColor.red, dryColor.red, dryness),
        green = lerp(wetColor.green, dryColor.green, dryness),
        blue = lerp(wetColor.blue, dryColor.blue, dryness),
        alpha = baseColor.alpha
    )
}

/**
 * Calculate the wet ink opacity/alpha for highlight effect.
 * 
 * @param dryness Current dryness level (0.0 = wet, 1.0 = dry)
 * @return The highlight opacity (higher when wet)
 */
fun calculateWetInkHighlightOpacity(dryness: Float): Float {
    // Highlight is most visible when wet, fades as it dries
    return (1f - dryness) * 0.4f
}

/**
 * Calculate the stroke width variation for wet ink spreading effect.
 * 
 * @param baseWidth The base stroke width
 * @param dryness Current dryness level (0.0 = wet, 1.0 = dry)
 * @return The adjusted stroke width (slightly wider when wet)
 */
fun calculateWetInkWidth(baseWidth: Float, dryness: Float): Float {
    // Wet ink spreads slightly, then contracts as it dries
    val spreadFactor = 1f + (1f - dryness) * 0.05f
    return baseWidth * spreadFactor
}

/**
 * Easing function for natural drying transition.
 * Uses ease-out quad for gradual slowdown.
 */
private val EaseOutQuad: Easing = Easing { fraction ->
    1f - (1f - fraction) * (1f - fraction)
}

/**
 * Linear interpolation helper.
 */
private fun lerp(start: Float, end: Float, fraction: Float): Float {
    return start + (end - start) * fraction
}

/**
 * Composable that manages multiple stroke drying animations.
 * 
 * @param strokeIds List of stroke IDs to animate
 * @param onStrokeDried Callback when a stroke finishes drying
 */
@Composable
fun InkDryingAnimationManager(
    strokeIds: List<String>,
    onStrokeDried: (String) -> Unit = {}
) {
    // Track drying states for each stroke
    val dryingStates = remember { mutableStateMapOf<String, InkDryingState>() }
    
    // Add new strokes to drying animation
    LaunchedEffect(strokeIds) {
        strokeIds.forEach { strokeId ->
            if (!dryingStates.containsKey(strokeId)) {
                dryingStates[strokeId] = InkDryingState(strokeId)
            }
        }
    }
    
    // Animate each drying stroke
    dryingStates.forEach { (strokeId, state) ->
        val dryness by rememberInkDryingAnimation(
            strokeId = strokeId,
            onDryingComplete = {
                dryingStates.remove(strokeId)
                onStrokeDried(strokeId)
            }
        )
    }
}

/**
 * Data class representing the visual state of ink at a given dryness level.
 */
data class InkVisualState(
    val color: Color,
    val highlightOpacity: Float,
    val strokeWidthMultiplier: Float,
    val isDry: Boolean
)

/**
 * Calculate the complete visual state for ink at a given dryness level.
 * 
 * @param baseColor The base ink color
 * @param dryness Current dryness level (0.0 = wet, 1.0 = dry)
 * @return The complete visual state for rendering
 */
fun calculateInkVisualState(baseColor: Color, dryness: Float): InkVisualState {
    return InkVisualState(
        color = calculateInkColor(baseColor, dryness),
        highlightOpacity = calculateWetInkHighlightOpacity(dryness),
        strokeWidthMultiplier = 1f + (1f - dryness) * 0.05f,
        isDry = dryness >= 1f
    )
}
