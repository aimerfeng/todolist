package com.premiumtodo.presentation.tablet

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/**
 * Split view layout for tablet showing two panes side by side.
 * 
 * Features:
 * - Resizable split with drag handle
 * - Animated transitions when showing/hiding panes
 * - Configurable split ratio
 * - Spring physics for smooth resizing
 * 
 * Requirements: 17.2
 * 
 * @param leftPane Content for the left pane (e.g., task list)
 * @param rightPane Content for the right pane (e.g., canvas)
 * @param splitRatio Initial split ratio (0.0 to 1.0, where 0.3 means 30% left, 70% right)
 * @param onSplitRatioChange Callback when split ratio changes
 * @param minLeftWidth Minimum width for left pane
 * @param minRightWidth Minimum width for right pane
 * @param showLeftPane Whether to show the left pane
 * @param modifier Modifier for the composable
 */
@Composable
fun SplitView(
    leftPane: @Composable () -> Unit,
    rightPane: @Composable () -> Unit,
    splitRatio: Float = 0.35f,
    onSplitRatioChange: (Float) -> Unit = {},
    minLeftWidth: Dp = 280.dp,
    minRightWidth: Dp = 400.dp,
    showLeftPane: Boolean = true,
    modifier: Modifier = Modifier
) {
    val density = LocalDensity.current
    
    // Animate split ratio changes
    val animatedSplitRatio by animateFloatAsState(
        targetValue = if (showLeftPane) splitRatio else 0f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMedium
        ),
        label = "split_ratio"
    )
    
    BoxWithConstraints(modifier = modifier.fillMaxSize()) {
        val totalWidth = maxWidth
        val minLeftWidthPx = with(density) { minLeftWidth.toPx() }
        val minRightWidthPx = with(density) { minRightWidth.toPx() }
        val totalWidthPx = with(density) { totalWidth.toPx() }
        
        // Calculate pane widths
        val leftPaneWidth = totalWidth * animatedSplitRatio
        val rightPaneWidth = totalWidth * (1f - animatedSplitRatio)
        
        Row(modifier = Modifier.fillMaxSize()) {
            // Left pane
            AnimatedVisibility(
                visible = showLeftPane && animatedSplitRatio > 0.01f,
                enter = expandHorizontally(
                    animationSpec = spring(
                        dampingRatio = Spring.DampingRatioMediumBouncy,
                        stiffness = Spring.StiffnessMedium
                    )
                ),
                exit = shrinkHorizontally(
                    animationSpec = spring(
                        dampingRatio = Spring.DampingRatioNoBouncy,
                        stiffness = Spring.StiffnessMedium
                    )
                )
            ) {
                Box(
                    modifier = Modifier
                        .width(leftPaneWidth)
                        .fillMaxHeight()
                ) {
                    leftPane()
                }
            }
            
            // Divider with drag handle
            if (showLeftPane && animatedSplitRatio > 0.01f) {
                SplitDivider(
                    onDrag = { dragAmount ->
                        val newRatio = (splitRatio + dragAmount / totalWidthPx)
                            .coerceIn(
                                minLeftWidthPx / totalWidthPx,
                                1f - minRightWidthPx / totalWidthPx
                            )
                        onSplitRatioChange(newRatio)
                    }
                )
            }
            
            // Right pane
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
            ) {
                rightPane()
            }
        }
    }
}

/**
 * Draggable divider between split panes.
 */
@Composable
private fun SplitDivider(
    onDrag: (Float) -> Unit
) {
    var isDragging by remember { mutableStateOf(false) }
    
    val dividerColor by animateColorAsState(
        targetValue = if (isDragging) {
            MaterialTheme.colorScheme.primary
        } else {
            MaterialTheme.colorScheme.outlineVariant
        },
        label = "divider_color"
    )
    
    val dividerWidth by animateDpAsState(
        targetValue = if (isDragging) 4.dp else 1.dp,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessHigh
        ),
        label = "divider_width"
    )
    
    Box(
        modifier = Modifier
            .width(12.dp)
            .fillMaxHeight()
            .pointerInput(Unit) {
                detectDragGestures(
                    onDragStart = { isDragging = true },
                    onDragEnd = { isDragging = false },
                    onDragCancel = { isDragging = false },
                    onDrag = { change, dragAmount ->
                        change.consume()
                        onDrag(dragAmount.x)
                    }
                )
            },
        contentAlignment = Alignment.Center
    ) {
        // Visual divider line
        Box(
            modifier = Modifier
                .width(dividerWidth)
                .fillMaxHeight()
                .background(dividerColor)
        )
        
        // Drag handle indicator
        if (isDragging) {
            Box(
                modifier = Modifier
                    .width(4.dp)
                    .height(48.dp)
                    .background(
                        color = MaterialTheme.colorScheme.primary,
                        shape = androidx.compose.foundation.shape.RoundedCornerShape(2.dp)
                    )
            )
        }
    }
}

/**
 * Simplified split view without resizing capability.
 * 
 * @param leftPane Content for the left pane
 * @param rightPane Content for the right pane
 * @param leftPaneWidth Fixed width for left pane
 * @param showLeftPane Whether to show the left pane
 * @param modifier Modifier for the composable
 */
@Composable
fun FixedSplitView(
    leftPane: @Composable () -> Unit,
    rightPane: @Composable () -> Unit,
    leftPaneWidth: Dp = 320.dp,
    showLeftPane: Boolean = true,
    modifier: Modifier = Modifier
) {
    // Animate left pane visibility
    val animatedWidth by animateDpAsState(
        targetValue = if (showLeftPane) leftPaneWidth else 0.dp,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMedium
        ),
        label = "left_pane_width"
    )
    
    Row(modifier = modifier.fillMaxSize()) {
        // Left pane
        AnimatedVisibility(
            visible = showLeftPane,
            enter = expandHorizontally(
                animationSpec = spring(
                    dampingRatio = Spring.DampingRatioMediumBouncy,
                    stiffness = Spring.StiffnessMedium
                )
            ) + fadeIn(),
            exit = shrinkHorizontally(
                animationSpec = spring(
                    dampingRatio = Spring.DampingRatioNoBouncy,
                    stiffness = Spring.StiffnessMedium
                )
            ) + fadeOut()
        ) {
            Surface(
                modifier = Modifier
                    .width(leftPaneWidth)
                    .fillMaxHeight(),
                tonalElevation = 1.dp
            ) {
                leftPane()
            }
        }
        
        // Divider
        if (showLeftPane) {
            VerticalDivider(
                modifier = Modifier.fillMaxHeight(),
                color = MaterialTheme.colorScheme.outlineVariant
            )
        }
        
        // Right pane
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxHeight()
        ) {
            rightPane()
        }
    }
}
