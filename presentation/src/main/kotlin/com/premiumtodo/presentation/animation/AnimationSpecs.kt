package com.premiumtodo.presentation.animation

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.core.AnimationSpec
import androidx.compose.animation.core.FiniteAnimationSpec
import androidx.compose.ui.graphics.Color

/**
 * Centralized animation specifications for the Premium Todo App.
 * 
 * Provides consistent spring physics and timing configurations
 * across all UI animations.
 * 
 * Requirements: 6.4, 12.3
 * - Spring physics for natural deceleration during zoom
 * - Spring physics for toolbar drag and brush switching
 */
object AnimationSpecs {
    
    // ============================================
    // Spring Animation Configurations
    // ============================================
    
    /**
     * Default spring animation for general UI transitions.
     * Medium bounce with medium stiffness for balanced feel.
     */
    val springDefault: AnimationSpec<Float> = spring(
        dampingRatio = Spring.DampingRatioMediumBouncy,
        stiffness = Spring.StiffnessMedium
    )
    
    /**
     * Snappy spring animation for quick, responsive interactions.
     * No bounce with high stiffness for immediate response.
     */
    val springSnappy: AnimationSpec<Float> = spring(
        dampingRatio = Spring.DampingRatioNoBouncy,
        stiffness = Spring.StiffnessHigh
    )
    
    /**
     * Bouncy spring animation for playful, attention-grabbing effects.
     * Low damping with low stiffness for pronounced bounce.
     */
    val springBouncy: AnimationSpec<Float> = spring(
        dampingRatio = Spring.DampingRatioLowBouncy,
        stiffness = Spring.StiffnessLow
    )
    
    /**
     * Gentle spring animation for subtle, smooth transitions.
     * High damping with very low stiffness for slow, smooth motion.
     */
    val springGentle: AnimationSpec<Float> = spring(
        dampingRatio = Spring.DampingRatioHighBouncy,
        stiffness = Spring.StiffnessVeryLow
    )
    
    // ============================================
    // Viewport/Canvas Animations (Requirement 6.4)
    // ============================================
    
    /**
     * Spring animation for viewport zoom operations.
     * Provides natural deceleration when zooming.
     */
    val viewportZoomSpring: AnimationSpec<Float> = spring(
        dampingRatio = Spring.DampingRatioMediumBouncy,
        stiffness = Spring.StiffnessMedium,
        visibilityThreshold = 0.001f
    )
    
    /**
     * Spring animation for viewport pan operations.
     * Smooth deceleration for natural scrolling feel.
     */
    val viewportPanSpring: AnimationSpec<Float> = spring(
        dampingRatio = Spring.DampingRatioNoBouncy,
        stiffness = Spring.StiffnessLow,
        visibilityThreshold = 0.5f
    )
    
    /**
     * Spring animation for double-tap zoom to fit.
     * Bouncy effect for satisfying zoom-to-fit action.
     */
    val viewportDoubleTapSpring: AnimationSpec<Float> = spring(
        dampingRatio = Spring.DampingRatioLowBouncy,
        stiffness = Spring.StiffnessMediumLow
    )
    
    // ============================================
    // Toolbar Animations (Requirement 12.3)
    // ============================================
    
    /**
     * Spring animation for floating toolbar drag.
     * Follows finger with slight lag and bounces at edges.
     */
    val toolbarDragSpring: AnimationSpec<Float> = spring(
        dampingRatio = Spring.DampingRatioMediumBouncy,
        stiffness = Spring.StiffnessMedium
    )
    
    /**
     * Spring animation for toolbar snap to edges.
     * Bouncy snap for satisfying edge attachment.
     */
    val toolbarSnapSpring: AnimationSpec<Float> = spring(
        dampingRatio = Spring.DampingRatioMediumBouncy,
        stiffness = Spring.StiffnessMediumLow
    )
    
    /**
     * Spring animation for brush icon bounce on selection.
     * Quick bounce to draw attention to selection change.
     */
    val brushSelectionSpring: AnimationSpec<Float> = spring(
        dampingRatio = Spring.DampingRatioLowBouncy,
        stiffness = Spring.StiffnessHigh
    )
    
    /**
     * Spring animation for color selection scale.
     * Subtle bounce for color button feedback.
     */
    val colorSelectionSpring: AnimationSpec<Float> = spring(
        dampingRatio = Spring.DampingRatioMediumBouncy,
        stiffness = Spring.StiffnessMedium
    )
    
    // ============================================
    // Task Animations (Requirements 8.3, 8.4)
    // ============================================
    
    /**
     * Spring animation for task completion checkbox.
     * Satisfying bounce when checkbox is checked.
     */
    val checkboxSpring: AnimationSpec<Float> = spring(
        dampingRatio = Spring.DampingRatioLowBouncy,
        stiffness = Spring.StiffnessHigh
    )
    
    /**
     * Spring animation for task text fade and sink.
     * Gentle sink effect when task is completed.
     */
    val taskCompletionSpring: AnimationSpec<Float> = spring(
        dampingRatio = Spring.DampingRatioNoBouncy,
        stiffness = Spring.StiffnessLow
    )
    
    // ============================================
    // Undo/Redo Animations (Requirements 13.2, 13.3)
    // ============================================
    
    /**
     * Spring animation for stroke disappear on undo.
     * Quick fade with slight bounce for visual feedback.
     */
    val undoStrokeSpring: AnimationSpec<Float> = spring(
        dampingRatio = Spring.DampingRatioMediumBouncy,
        stiffness = Spring.StiffnessHigh
    )
    
    /**
     * Spring animation for stroke reappear on redo.
     * Bouncy entrance for stroke redraw effect.
     */
    val redoStrokeSpring: AnimationSpec<Float> = spring(
        dampingRatio = Spring.DampingRatioLowBouncy,
        stiffness = Spring.StiffnessMedium
    )
    
    // ============================================
    // List Animations (Requirement 14.6)
    // ============================================
    
    /**
     * Spring animation for staggered list item entrance.
     * Bouncy entrance for each list item.
     */
    val listItemSpring: AnimationSpec<Float> = spring(
        dampingRatio = Spring.DampingRatioMediumBouncy,
        stiffness = Spring.StiffnessLow,
        visibilityThreshold = 0.1f
    )
    
    // ============================================
    // Recognition Toggle Animations (Requirement 10.7)
    // ============================================
    
    /**
     * Spring animation for recognition toggle switch.
     * Bouncy toggle for satisfying on/off feedback.
     */
    val toggleSpring: AnimationSpec<Float> = spring(
        dampingRatio = Spring.DampingRatioLowBouncy,
        stiffness = Spring.StiffnessHigh
    )
    
    // ============================================
    // Tween Animation Durations
    // ============================================
    
    /**
     * Duration for ink drying animation (wet to dry transition).
     * Requirements: 2.5, 2.6
     */
    const val INK_DRY_DURATION_MS = 2000
    
    /**
     * Duration for task completion animation.
     * Requirements: 8.3, 8.4
     */
    const val TASK_COMPLETE_DURATION_MS = 400
    
    /**
     * Duration for stroke undo/redo animation.
     * Requirements: 13.2, 13.3
     */
    const val UNDO_REDO_DURATION_MS = 250
    
    /**
     * Duration for page turn animation.
     * Requirement: 15.3
     */
    const val PAGE_TURN_DURATION_MS = 350
    
    /**
     * Duration for toolbar show/hide animation.
     * Requirement: 12.5
     */
    const val TOOLBAR_VISIBILITY_DURATION_MS = 200
    
    // ============================================
    // Tween Animation Specs
    // ============================================
    
    /**
     * Tween animation for ink drying effect.
     */
    val inkDryTween: FiniteAnimationSpec<Float> = tween(
        durationMillis = INK_DRY_DURATION_MS
    )
    
    /**
     * Tween animation for task completion.
     */
    val taskCompleteTween: FiniteAnimationSpec<Float> = tween(
        durationMillis = TASK_COMPLETE_DURATION_MS
    )
    
    /**
     * Tween animation for undo/redo operations.
     */
    val undoRedoTween: FiniteAnimationSpec<Float> = tween(
        durationMillis = UNDO_REDO_DURATION_MS
    )
    
    /**
     * Tween animation for page transitions.
     */
    val pageTurnTween: FiniteAnimationSpec<Float> = tween(
        durationMillis = PAGE_TURN_DURATION_MS
    )
    
    // ============================================
    // Color Animation Specs
    // ============================================
    
    /**
     * Spring animation for color transitions.
     */
    val colorSpring: AnimationSpec<Color> = spring(
        dampingRatio = Spring.DampingRatioNoBouncy,
        stiffness = Spring.StiffnessMedium
    )
    
    /**
     * Tween animation for color fade effects.
     */
    val colorFadeTween: FiniteAnimationSpec<Color> = tween(
        durationMillis = TASK_COMPLETE_DURATION_MS
    )
    
    // ============================================
    // Orientation/Layout Transition Animations (Requirement 17.3)
    // ============================================
    
    /**
     * Duration for orientation change layout transitions.
     * Requirement: 17.3
     */
    const val ORIENTATION_TRANSITION_DURATION_MS = 350
    
    /**
     * Duration for sidebar expand/collapse animation.
     * Requirement: 17.1
     */
    const val SIDEBAR_TRANSITION_DURATION_MS = 300
    
    /**
     * Duration for split view resize animation.
     * Requirement: 17.2
     */
    const val SPLIT_VIEW_TRANSITION_DURATION_MS = 250
    
    /**
     * Spring animation for orientation change transitions.
     * Smooth, natural transition when device rotates.
     * Requirement: 17.3
     */
    val orientationTransitionSpring: AnimationSpec<Float> = spring(
        dampingRatio = Spring.DampingRatioMediumBouncy,
        stiffness = Spring.StiffnessMedium
    )
    
    /**
     * Spring animation for sidebar expand/collapse.
     * Bouncy animation for satisfying sidebar toggle.
     * Requirement: 17.1
     */
    val sidebarSpring: AnimationSpec<Float> = spring(
        dampingRatio = Spring.DampingRatioMediumBouncy,
        stiffness = Spring.StiffnessMedium
    )
    
    /**
     * Spring animation for split view pane resizing.
     * Smooth resize with slight bounce at end.
     * Requirement: 17.2
     */
    val splitViewSpring: AnimationSpec<Float> = spring(
        dampingRatio = Spring.DampingRatioMediumBouncy,
        stiffness = Spring.StiffnessMediumLow
    )
    
    /**
     * Spring animation for navigation rail/bottom bar transitions.
     * Quick, responsive animation for navigation changes.
     * Requirement: 17.1
     */
    val navigationTransitionSpring: AnimationSpec<Float> = spring(
        dampingRatio = Spring.DampingRatioNoBouncy,
        stiffness = Spring.StiffnessHigh
    )
    
    /**
     * Tween animation for orientation layout transitions.
     * Requirement: 17.3
     */
    val orientationTween: FiniteAnimationSpec<Float> = tween(
        durationMillis = ORIENTATION_TRANSITION_DURATION_MS
    )
    
    /**
     * Tween animation for sidebar transitions.
     * Requirement: 17.1
     */
    val sidebarTween: FiniteAnimationSpec<Float> = tween(
        durationMillis = SIDEBAR_TRANSITION_DURATION_MS
    )
}
