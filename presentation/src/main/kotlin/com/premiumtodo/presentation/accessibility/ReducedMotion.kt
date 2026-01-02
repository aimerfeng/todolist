package com.premiumtodo.presentation.accessibility

import androidx.compose.animation.core.AnimationSpec
import androidx.compose.animation.core.FiniteAnimationSpec
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import com.premiumtodo.presentation.animation.AnimationSpecs

/**
 * Reduced motion support for accessibility.
 * 
 * When the system's "Remove animations" or "Reduce motion" setting is enabled,
 * this module provides simplified animations that respect user preferences.
 * 
 * Requirement: 19.4 - WHEN reduced motion is enabled, THE Animation_Engine SHALL use simplified transitions
 */

/**
 * Composition local to track reduced motion preference.
 */
val LocalReducedMotion = compositionLocalOf { false }

/**
 * Provider that detects system reduced motion setting and provides it to children.
 * 
 * Requirement: 19.4
 */
@Composable
fun ReducedMotionProvider(
    content: @Composable () -> Unit
) {
    val context = LocalContext.current
    val isReducedMotion = remember(context) {
        AccessibilityConfig.isReducedMotionEnabled(context)
    }
    
    CompositionLocalProvider(
        LocalReducedMotion provides isReducedMotion
    ) {
        content()
    }
}

/**
 * Accessibility-aware animation specifications.
 * 
 * Provides animation specs that automatically simplify when reduced motion is enabled.
 * 
 * Requirement: 19.4
 */
object AccessibleAnimationSpecs {
    
    // ============================================
    // Reduced Motion Durations
    // ============================================
    
    /**
     * Minimum duration for reduced motion animations.
     * Short enough to feel instant but long enough to be perceivable.
     */
    const val REDUCED_MOTION_DURATION_MS = 50
    
    /**
     * Duration for essential state changes in reduced motion mode.
     */
    const val REDUCED_MOTION_STATE_CHANGE_MS = 100
    
    // ============================================
    // Spring Animations (with reduced motion fallback)
    // ============================================
    
    /**
     * Get default spring animation, simplified if reduced motion is enabled.
     */
    @Composable
    fun springDefault(): AnimationSpec<Float> {
        val reducedMotion = LocalReducedMotion.current
        return if (reducedMotion) {
            snap()
        } else {
            AnimationSpecs.springDefault
        }
    }
    
    /**
     * Get snappy spring animation, simplified if reduced motion is enabled.
     */
    @Composable
    fun springSnappy(): AnimationSpec<Float> {
        val reducedMotion = LocalReducedMotion.current
        return if (reducedMotion) {
            snap()
        } else {
            AnimationSpecs.springSnappy
        }
    }
    
    /**
     * Get bouncy spring animation, simplified if reduced motion is enabled.
     */
    @Composable
    fun springBouncy(): AnimationSpec<Float> {
        val reducedMotion = LocalReducedMotion.current
        return if (reducedMotion) {
            snap()
        } else {
            AnimationSpecs.springBouncy
        }
    }
    
    /**
     * Get viewport zoom spring, simplified if reduced motion is enabled.
     */
    @Composable
    fun viewportZoomSpring(): AnimationSpec<Float> {
        val reducedMotion = LocalReducedMotion.current
        return if (reducedMotion) {
            tween(durationMillis = REDUCED_MOTION_STATE_CHANGE_MS)
        } else {
            AnimationSpecs.viewportZoomSpring
        }
    }
    
    /**
     * Get viewport pan spring, simplified if reduced motion is enabled.
     */
    @Composable
    fun viewportPanSpring(): AnimationSpec<Float> {
        val reducedMotion = LocalReducedMotion.current
        return if (reducedMotion) {
            snap()
        } else {
            AnimationSpecs.viewportPanSpring
        }
    }
    
    /**
     * Get toolbar drag spring, simplified if reduced motion is enabled.
     */
    @Composable
    fun toolbarDragSpring(): AnimationSpec<Float> {
        val reducedMotion = LocalReducedMotion.current
        return if (reducedMotion) {
            snap()
        } else {
            AnimationSpecs.toolbarDragSpring
        }
    }
    
    /**
     * Get brush selection spring, simplified if reduced motion is enabled.
     */
    @Composable
    fun brushSelectionSpring(): AnimationSpec<Float> {
        val reducedMotion = LocalReducedMotion.current
        return if (reducedMotion) {
            snap()
        } else {
            AnimationSpecs.brushSelectionSpring
        }
    }
    
    /**
     * Get checkbox spring, simplified if reduced motion is enabled.
     */
    @Composable
    fun checkboxSpring(): AnimationSpec<Float> {
        val reducedMotion = LocalReducedMotion.current
        return if (reducedMotion) {
            snap()
        } else {
            AnimationSpecs.checkboxSpring
        }
    }
    
    /**
     * Get task completion spring, simplified if reduced motion is enabled.
     */
    @Composable
    fun taskCompletionSpring(): AnimationSpec<Float> {
        val reducedMotion = LocalReducedMotion.current
        return if (reducedMotion) {
            tween(durationMillis = REDUCED_MOTION_STATE_CHANGE_MS)
        } else {
            AnimationSpecs.taskCompletionSpring
        }
    }
    
    /**
     * Get undo stroke spring, simplified if reduced motion is enabled.
     */
    @Composable
    fun undoStrokeSpring(): AnimationSpec<Float> {
        val reducedMotion = LocalReducedMotion.current
        return if (reducedMotion) {
            snap()
        } else {
            AnimationSpecs.undoStrokeSpring
        }
    }
    
    /**
     * Get redo stroke spring, simplified if reduced motion is enabled.
     */
    @Composable
    fun redoStrokeSpring(): AnimationSpec<Float> {
        val reducedMotion = LocalReducedMotion.current
        return if (reducedMotion) {
            snap()
        } else {
            AnimationSpecs.redoStrokeSpring
        }
    }
    
    /**
     * Get list item spring, simplified if reduced motion is enabled.
     */
    @Composable
    fun listItemSpring(): AnimationSpec<Float> {
        val reducedMotion = LocalReducedMotion.current
        return if (reducedMotion) {
            snap()
        } else {
            AnimationSpecs.listItemSpring
        }
    }
    
    /**
     * Get toggle spring, simplified if reduced motion is enabled.
     */
    @Composable
    fun toggleSpring(): AnimationSpec<Float> {
        val reducedMotion = LocalReducedMotion.current
        return if (reducedMotion) {
            snap()
        } else {
            AnimationSpecs.toggleSpring
        }
    }
    
    /**
     * Get orientation transition spring, simplified if reduced motion is enabled.
     */
    @Composable
    fun orientationTransitionSpring(): AnimationSpec<Float> {
        val reducedMotion = LocalReducedMotion.current
        return if (reducedMotion) {
            tween(durationMillis = REDUCED_MOTION_STATE_CHANGE_MS)
        } else {
            AnimationSpecs.orientationTransitionSpring
        }
    }
    
    /**
     * Get sidebar spring, simplified if reduced motion is enabled.
     */
    @Composable
    fun sidebarSpring(): AnimationSpec<Float> {
        val reducedMotion = LocalReducedMotion.current
        return if (reducedMotion) {
            tween(durationMillis = REDUCED_MOTION_STATE_CHANGE_MS)
        } else {
            AnimationSpecs.sidebarSpring
        }
    }
    
    // ============================================
    // Tween Animations (with reduced motion fallback)
    // ============================================
    
    /**
     * Get ink dry tween, simplified if reduced motion is enabled.
     */
    @Composable
    fun inkDryTween(): FiniteAnimationSpec<Float> {
        val reducedMotion = LocalReducedMotion.current
        return if (reducedMotion) {
            tween(durationMillis = REDUCED_MOTION_STATE_CHANGE_MS)
        } else {
            AnimationSpecs.inkDryTween
        }
    }
    
    /**
     * Get task complete tween, simplified if reduced motion is enabled.
     */
    @Composable
    fun taskCompleteTween(): FiniteAnimationSpec<Float> {
        val reducedMotion = LocalReducedMotion.current
        return if (reducedMotion) {
            tween(durationMillis = REDUCED_MOTION_STATE_CHANGE_MS)
        } else {
            AnimationSpecs.taskCompleteTween
        }
    }
    
    /**
     * Get undo/redo tween, simplified if reduced motion is enabled.
     */
    @Composable
    fun undoRedoTween(): FiniteAnimationSpec<Float> {
        val reducedMotion = LocalReducedMotion.current
        return if (reducedMotion) {
            snap()
        } else {
            AnimationSpecs.undoRedoTween
        }
    }
    
    /**
     * Get page turn tween, simplified if reduced motion is enabled.
     */
    @Composable
    fun pageTurnTween(): FiniteAnimationSpec<Float> {
        val reducedMotion = LocalReducedMotion.current
        return if (reducedMotion) {
            tween(durationMillis = REDUCED_MOTION_STATE_CHANGE_MS)
        } else {
            AnimationSpecs.pageTurnTween
        }
    }
    
    // ============================================
    // Color Animations (with reduced motion fallback)
    // ============================================
    
    /**
     * Get color spring, simplified if reduced motion is enabled.
     */
    @Composable
    fun colorSpring(): AnimationSpec<Color> {
        val reducedMotion = LocalReducedMotion.current
        return if (reducedMotion) {
            snap()
        } else {
            AnimationSpecs.colorSpring
        }
    }
    
    /**
     * Get color fade tween, simplified if reduced motion is enabled.
     */
    @Composable
    fun colorFadeTween(): FiniteAnimationSpec<Color> {
        val reducedMotion = LocalReducedMotion.current
        return if (reducedMotion) {
            snap()
        } else {
            AnimationSpecs.colorFadeTween
        }
    }
    
    // ============================================
    // Duration Helpers
    // ============================================
    
    /**
     * Get appropriate duration based on reduced motion setting.
     */
    @Composable
    fun getDuration(normalDuration: Int): Int {
        val reducedMotion = LocalReducedMotion.current
        return if (reducedMotion) {
            REDUCED_MOTION_DURATION_MS
        } else {
            normalDuration
        }
    }
    
    /**
     * Get appropriate state change duration based on reduced motion setting.
     */
    @Composable
    fun getStateChangeDuration(normalDuration: Int): Int {
        val reducedMotion = LocalReducedMotion.current
        return if (reducedMotion) {
            REDUCED_MOTION_STATE_CHANGE_MS
        } else {
            normalDuration
        }
    }
}

/**
 * Helper function to check if reduced motion is currently enabled.
 */
@Composable
fun isReducedMotionEnabled(): Boolean {
    return LocalReducedMotion.current
}
