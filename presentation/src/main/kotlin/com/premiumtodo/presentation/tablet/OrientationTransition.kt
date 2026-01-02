package com.premiumtodo.presentation.tablet

import android.content.res.Configuration
import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.layout.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp

/**
 * Orientation state for tracking device orientation.
 */
enum class DeviceOrientation {
    PORTRAIT,
    LANDSCAPE
}

/**
 * Get current device orientation from configuration.
 */
@Composable
fun rememberDeviceOrientation(): DeviceOrientation {
    val configuration = LocalConfiguration.current
    return remember(configuration.orientation) {
        when (configuration.orientation) {
            Configuration.ORIENTATION_LANDSCAPE -> DeviceOrientation.LANDSCAPE
            else -> DeviceOrientation.PORTRAIT
        }
    }
}

/**
 * Animated container that smoothly transitions content during orientation changes.
 * 
 * Features:
 * - Smooth fade and scale transitions
 * - Spring physics for natural motion
 * - Preserves content state during transition
 * 
 * Requirements: 17.3
 * 
 * @param orientation Current device orientation
 * @param modifier Modifier for the composable
 * @param content Content to display with orientation-aware transitions
 */
@Composable
fun OrientationTransitionContainer(
    orientation: DeviceOrientation,
    modifier: Modifier = Modifier,
    content: @Composable (DeviceOrientation) -> Unit
) {
    AnimatedContent(
        targetState = orientation,
        transitionSpec = {
            // Smooth crossfade with scale for orientation changes
            (fadeIn(
                animationSpec = tween(
                    durationMillis = ORIENTATION_TRANSITION_DURATION_MS,
                    easing = FastOutSlowInEasing
                )
            ) + scaleIn(
                initialScale = 0.95f,
                animationSpec = spring(
                    dampingRatio = Spring.DampingRatioMediumBouncy,
                    stiffness = Spring.StiffnessMedium
                )
            )) togetherWith (fadeOut(
                animationSpec = tween(
                    durationMillis = ORIENTATION_TRANSITION_DURATION_MS / 2,
                    easing = FastOutLinearInEasing
                )
            ) + scaleOut(
                targetScale = 1.05f,
                animationSpec = tween(
                    durationMillis = ORIENTATION_TRANSITION_DURATION_MS / 2
                )
            ))
        },
        modifier = modifier,
        label = "orientation_transition"
    ) { targetOrientation ->
        content(targetOrientation)
    }
}

/**
 * Animated layout that adjusts based on orientation with smooth transitions.
 * 
 * Requirements: 17.3
 * 
 * @param isLandscape Whether the device is in landscape orientation
 * @param portraitContent Content to show in portrait mode
 * @param landscapeContent Content to show in landscape mode
 * @param modifier Modifier for the composable
 */
@Composable
fun OrientationAwareLayout(
    isLandscape: Boolean,
    portraitContent: @Composable () -> Unit,
    landscapeContent: @Composable () -> Unit,
    modifier: Modifier = Modifier
) {
    // Track previous orientation for transition direction
    var previousIsLandscape by remember { mutableStateOf(isLandscape) }
    val transitionDirection = remember(isLandscape) {
        val direction = if (isLandscape && !previousIsLandscape) {
            TransitionDirection.TO_LANDSCAPE
        } else if (!isLandscape && previousIsLandscape) {
            TransitionDirection.TO_PORTRAIT
        } else {
            TransitionDirection.NONE
        }
        previousIsLandscape = isLandscape
        direction
    }
    
    AnimatedContent(
        targetState = isLandscape,
        transitionSpec = {
            when (transitionDirection) {
                TransitionDirection.TO_LANDSCAPE -> {
                    // Slide from right + fade for landscape transition
                    (slideInHorizontally(
                        initialOffsetX = { fullWidth -> fullWidth / 4 },
                        animationSpec = orientationSpring()
                    ) + fadeIn(
                        animationSpec = tween(ORIENTATION_TRANSITION_DURATION_MS)
                    )) togetherWith (slideOutHorizontally(
                        targetOffsetX = { fullWidth -> -fullWidth / 4 },
                        animationSpec = orientationSpring()
                    ) + fadeOut(
                        animationSpec = tween(ORIENTATION_TRANSITION_DURATION_MS / 2)
                    ))
                }
                TransitionDirection.TO_PORTRAIT -> {
                    // Slide from bottom + fade for portrait transition
                    (slideInVertically(
                        initialOffsetY = { fullHeight -> fullHeight / 4 },
                        animationSpec = orientationSpring()
                    ) + fadeIn(
                        animationSpec = tween(ORIENTATION_TRANSITION_DURATION_MS)
                    )) togetherWith (slideOutVertically(
                        targetOffsetY = { fullHeight -> -fullHeight / 4 },
                        animationSpec = orientationSpring()
                    ) + fadeOut(
                        animationSpec = tween(ORIENTATION_TRANSITION_DURATION_MS / 2)
                    ))
                }
                TransitionDirection.NONE -> {
                    fadeIn() togetherWith fadeOut()
                }
            }
        },
        modifier = modifier,
        label = "orientation_aware_layout"
    ) { targetIsLandscape ->
        if (targetIsLandscape) {
            landscapeContent()
        } else {
            portraitContent()
        }
    }
}

/**
 * Animated sidebar that smoothly shows/hides during orientation changes.
 * 
 * Requirements: 17.3
 * 
 * @param isVisible Whether the sidebar should be visible
 * @param modifier Modifier for the composable
 * @param content Sidebar content
 */
@Composable
fun AnimatedSidebar(
    isVisible: Boolean,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    AnimatedVisibility(
        visible = isVisible,
        enter = slideInHorizontally(
            initialOffsetX = { fullWidth -> -fullWidth },
            animationSpec = orientationSpring()
        ) + fadeIn(
            animationSpec = tween(ORIENTATION_TRANSITION_DURATION_MS)
        ),
        exit = slideOutHorizontally(
            targetOffsetX = { fullWidth -> -fullWidth },
            animationSpec = orientationSpring()
        ) + fadeOut(
            animationSpec = tween(ORIENTATION_TRANSITION_DURATION_MS / 2)
        ),
        modifier = modifier
    ) {
        content()
    }
}

/**
 * Animated split pane that adjusts during orientation changes.
 * 
 * Requirements: 17.3
 * 
 * @param showSplitView Whether to show split view (typically in landscape)
 * @param primaryContent Primary content (always visible)
 * @param secondaryContent Secondary content (visible in split view)
 * @param modifier Modifier for the composable
 */
@Composable
fun AnimatedSplitPane(
    showSplitView: Boolean,
    primaryContent: @Composable () -> Unit,
    secondaryContent: @Composable () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(modifier = modifier.fillMaxSize()) {
        // Primary content - always visible, animates width
        val primaryWeight by animateFloatAsState(
            targetValue = if (showSplitView) 0.4f else 1f,
            animationSpec = orientationSpring(),
            label = "primary_weight"
        )
        
        Box(
            modifier = Modifier
                .weight(primaryWeight)
                .fillMaxHeight()
        ) {
            primaryContent()
        }
        
        // Secondary content - animated visibility
        AnimatedVisibility(
            visible = showSplitView,
            enter = expandHorizontally(
                animationSpec = orientationSpring(),
                expandFrom = androidx.compose.ui.Alignment.Start
            ) + fadeIn(
                animationSpec = tween(ORIENTATION_TRANSITION_DURATION_MS)
            ),
            exit = shrinkHorizontally(
                animationSpec = orientationSpring(),
                shrinkTowards = androidx.compose.ui.Alignment.Start
            ) + fadeOut(
                animationSpec = tween(ORIENTATION_TRANSITION_DURATION_MS / 2)
            )
        ) {
            Box(
                modifier = Modifier
                    .weight(0.6f)
                    .fillMaxHeight()
            ) {
                secondaryContent()
            }
        }
    }
}

/**
 * Transition direction for orientation changes.
 */
private enum class TransitionDirection {
    TO_LANDSCAPE,
    TO_PORTRAIT,
    NONE
}

/**
 * Spring animation spec for orientation transitions.
 */
private fun <T> orientationSpring(): SpringSpec<T> = spring(
    dampingRatio = Spring.DampingRatioMediumBouncy,
    stiffness = Spring.StiffnessMedium
)

/**
 * Duration for orientation transition animations.
 */
private const val ORIENTATION_TRANSITION_DURATION_MS = 350
