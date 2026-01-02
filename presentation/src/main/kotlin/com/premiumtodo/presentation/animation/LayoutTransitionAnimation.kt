package com.premiumtodo.presentation.animation

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize

/**
 * Layout transition animations for tablet optimization.
 * 
 * Provides smooth animated transitions when:
 * - Device orientation changes (portrait ↔ landscape)
 * - Layout mode changes (compact ↔ medium ↔ expanded)
 * - Split view panes resize
 * - Sidebar expands/collapses
 * 
 * Requirements: 17.3
 */
object LayoutTransitionAnimation {
    
    /**
     * Enter transition for content appearing during orientation change.
     * Uses fade + scale for smooth appearance.
     */
    fun orientationEnterTransition(): EnterTransition {
        return fadeIn(
            animationSpec = tween(
                durationMillis = AnimationSpecs.ORIENTATION_TRANSITION_DURATION_MS,
                easing = FastOutSlowInEasing
            )
        ) + scaleIn(
            initialScale = 0.92f,
            animationSpec = spring(
                dampingRatio = Spring.DampingRatioMediumBouncy,
                stiffness = Spring.StiffnessMedium
            )
        )
    }
    
    /**
     * Exit transition for content disappearing during orientation change.
     * Uses fade + scale for smooth disappearance.
     */
    fun orientationExitTransition(): ExitTransition {
        return fadeOut(
            animationSpec = tween(
                durationMillis = AnimationSpecs.ORIENTATION_TRANSITION_DURATION_MS / 2,
                easing = FastOutLinearInEasing
            )
        ) + scaleOut(
            targetScale = 1.08f,
            animationSpec = tween(
                durationMillis = AnimationSpecs.ORIENTATION_TRANSITION_DURATION_MS / 2
            )
        )
    }
    
    /**
     * Enter transition for sidebar appearing.
     * Slides in from left with fade.
     */
    fun sidebarEnterTransition(): EnterTransition {
        return slideInHorizontally(
            initialOffsetX = { fullWidth -> -fullWidth },
            animationSpec = spring(
                dampingRatio = Spring.DampingRatioMediumBouncy,
                stiffness = Spring.StiffnessMedium
            )
        ) + fadeIn(
            animationSpec = tween(AnimationSpecs.SIDEBAR_TRANSITION_DURATION_MS)
        )
    }
    
    /**
     * Exit transition for sidebar disappearing.
     * Slides out to left with fade.
     */
    fun sidebarExitTransition(): ExitTransition {
        return slideOutHorizontally(
            targetOffsetX = { fullWidth -> -fullWidth },
            animationSpec = spring(
                dampingRatio = Spring.DampingRatioNoBouncy,
                stiffness = Spring.StiffnessMedium
            )
        ) + fadeOut(
            animationSpec = tween(AnimationSpecs.SIDEBAR_TRANSITION_DURATION_MS / 2)
        )
    }
    
    /**
     * Enter transition for split view secondary pane.
     * Expands horizontally with fade.
     */
    fun splitPaneEnterTransition(): EnterTransition {
        return expandHorizontally(
            animationSpec = spring(
                dampingRatio = Spring.DampingRatioMediumBouncy,
                stiffness = Spring.StiffnessMediumLow
            ),
            expandFrom = Alignment.Start
        ) + fadeIn(
            animationSpec = tween(AnimationSpecs.SPLIT_VIEW_TRANSITION_DURATION_MS)
        )
    }
    
    /**
     * Exit transition for split view secondary pane.
     * Shrinks horizontally with fade.
     */
    fun splitPaneExitTransition(): ExitTransition {
        return shrinkHorizontally(
            animationSpec = spring(
                dampingRatio = Spring.DampingRatioNoBouncy,
                stiffness = Spring.StiffnessMediumLow
            ),
            shrinkTowards = Alignment.Start
        ) + fadeOut(
            animationSpec = tween(AnimationSpecs.SPLIT_VIEW_TRANSITION_DURATION_MS / 2)
        )
    }
    
    /**
     * Enter transition for navigation rail (tablet medium layout).
     * Slides in from left.
     */
    fun navigationRailEnterTransition(): EnterTransition {
        return slideInHorizontally(
            initialOffsetX = { fullWidth -> -fullWidth },
            animationSpec = spring(
                dampingRatio = Spring.DampingRatioNoBouncy,
                stiffness = Spring.StiffnessHigh
            )
        ) + fadeIn(
            animationSpec = tween(200)
        )
    }
    
    /**
     * Exit transition for navigation rail.
     * Slides out to left.
     */
    fun navigationRailExitTransition(): ExitTransition {
        return slideOutHorizontally(
            targetOffsetX = { fullWidth -> -fullWidth },
            animationSpec = spring(
                dampingRatio = Spring.DampingRatioNoBouncy,
                stiffness = Spring.StiffnessHigh
            )
        ) + fadeOut(
            animationSpec = tween(100)
        )
    }
    
    /**
     * Enter transition for bottom navigation bar (phone layout).
     * Slides in from bottom.
     */
    fun bottomBarEnterTransition(): EnterTransition {
        return slideInVertically(
            initialOffsetY = { fullHeight -> fullHeight },
            animationSpec = spring(
                dampingRatio = Spring.DampingRatioNoBouncy,
                stiffness = Spring.StiffnessHigh
            )
        ) + fadeIn(
            animationSpec = tween(200)
        )
    }
    
    /**
     * Exit transition for bottom navigation bar.
     * Slides out to bottom.
     */
    fun bottomBarExitTransition(): ExitTransition {
        return slideOutVertically(
            targetOffsetY = { fullHeight -> fullHeight },
            animationSpec = spring(
                dampingRatio = Spring.DampingRatioNoBouncy,
                stiffness = Spring.StiffnessHigh
            )
        ) + fadeOut(
            animationSpec = tween(100)
        )
    }
    
    /**
     * Content transition spec for screen changes within adaptive layout.
     * Provides smooth crossfade between different screens.
     */
    fun <S> contentTransitionSpec(): AnimatedContentTransitionScope<S>.() -> ContentTransform {
        return {
            fadeIn(
                animationSpec = tween(300, easing = LinearOutSlowInEasing)
            ) togetherWith fadeOut(
                animationSpec = tween(150, easing = FastOutLinearInEasing)
            )
        }
    }
    
    /**
     * Size transform for animated content that changes size.
     * Uses spring physics for natural size changes.
     */
    fun sizeTransform(): SizeTransform {
        return SizeTransform { initialSize, targetSize ->
            spring(
                dampingRatio = Spring.DampingRatioMediumBouncy,
                stiffness = Spring.StiffnessMedium
            )
        }
    }
}

/**
 * Animated visibility wrapper with layout transition animations.
 * 
 * @param visible Whether the content should be visible
 * @param transitionType Type of transition to use
 * @param modifier Modifier for the composable
 * @param content Content to animate
 */
@Composable
fun AnimatedLayoutVisibility(
    visible: Boolean,
    transitionType: LayoutTransitionType,
    modifier: Modifier = Modifier,
    content: @Composable AnimatedVisibilityScope.() -> Unit
) {
    val (enterTransition, exitTransition) = when (transitionType) {
        LayoutTransitionType.SIDEBAR -> {
            LayoutTransitionAnimation.sidebarEnterTransition() to 
            LayoutTransitionAnimation.sidebarExitTransition()
        }
        LayoutTransitionType.SPLIT_PANE -> {
            LayoutTransitionAnimation.splitPaneEnterTransition() to 
            LayoutTransitionAnimation.splitPaneExitTransition()
        }
        LayoutTransitionType.NAVIGATION_RAIL -> {
            LayoutTransitionAnimation.navigationRailEnterTransition() to 
            LayoutTransitionAnimation.navigationRailExitTransition()
        }
        LayoutTransitionType.BOTTOM_BAR -> {
            LayoutTransitionAnimation.bottomBarEnterTransition() to 
            LayoutTransitionAnimation.bottomBarExitTransition()
        }
        LayoutTransitionType.ORIENTATION -> {
            LayoutTransitionAnimation.orientationEnterTransition() to 
            LayoutTransitionAnimation.orientationExitTransition()
        }
    }
    
    AnimatedVisibility(
        visible = visible,
        enter = enterTransition,
        exit = exitTransition,
        modifier = modifier,
        content = content
    )
}

/**
 * Types of layout transitions available.
 */
enum class LayoutTransitionType {
    SIDEBAR,
    SPLIT_PANE,
    NAVIGATION_RAIL,
    BOTTOM_BAR,
    ORIENTATION
}
