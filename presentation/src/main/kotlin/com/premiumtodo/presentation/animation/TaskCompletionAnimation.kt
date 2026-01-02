package com.premiumtodo.presentation.animation

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import kotlin.math.roundToInt

/**
 * Task completion animation utilities.
 * 
 * Implements animations for:
 * - Text fading to gray with sink effect (Requirements: 8.3)
 * - Checkbox check animation (Requirements: 8.4)
 */
object TaskCompletionAnimation {
    
    /**
     * Duration of the task completion animation in milliseconds.
     */
    const val COMPLETION_DURATION_MS = 400
    
    /**
     * Vertical offset for the sink effect in dp.
     */
    const val SINK_OFFSET_DP = 4f
    
    /**
     * Target alpha for completed task text.
     */
    const val COMPLETED_TEXT_ALPHA = 0.5f
    
    /**
     * Color for completed task text.
     */
    val COMPLETED_TEXT_COLOR = Color.Gray
}

/**
 * State holder for task completion animation.
 */
@Stable
class TaskCompletionAnimationState(
    initialCompleted: Boolean = false
) {
    var isCompleted by mutableStateOf(initialCompleted)
        private set
    
    var isAnimating by mutableStateOf(false)
        private set
    
    fun complete() {
        if (!isCompleted) {
            isAnimating = true
            isCompleted = true
        }
    }
    
    fun uncomplete() {
        if (isCompleted) {
            isAnimating = true
            isCompleted = false
        }
    }
    
    fun onAnimationComplete() {
        isAnimating = false
    }
}

/**
 * Remember a task completion animation state.
 */
@Composable
fun rememberTaskCompletionState(
    initialCompleted: Boolean = false
): TaskCompletionAnimationState {
    return remember { TaskCompletionAnimationState(initialCompleted) }
}

/**
 * Animated checkbox composable with check mark animation.
 * 
 * @param isChecked Whether the checkbox is checked
 * @param onCheckedChange Callback when checkbox state changes
 * @param size Size of the checkbox
 * @param checkedColor Color when checked
 * @param uncheckedColor Color when unchecked
 * @param checkmarkColor Color of the checkmark
 * @param modifier Modifier for the composable
 */
@Composable
fun AnimatedCheckbox(
    isChecked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    size: Dp = 24.dp,
    checkedColor: Color = Color(0xFF4CAF50),
    uncheckedColor: Color = Color.Gray,
    checkmarkColor: Color = Color.White,
    modifier: Modifier = Modifier
) {
    // Animate the check progress
    val checkProgress by animateFloatAsState(
        targetValue = if (isChecked) 1f else 0f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioLowBouncy,
            stiffness = Spring.StiffnessHigh
        ),
        label = "check_progress"
    )
    
    // Animate the scale for bounce effect
    val scale by animateFloatAsState(
        targetValue = if (isChecked) 1f else 1f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioLowBouncy,
            stiffness = Spring.StiffnessHigh
        ),
        label = "checkbox_scale"
    )
    
    // Animate the background color
    val backgroundColor by animateColorAsState(
        targetValue = if (isChecked) checkedColor else Color.Transparent,
        animationSpec = tween(
            durationMillis = TaskCompletionAnimation.COMPLETION_DURATION_MS / 2
        ),
        label = "checkbox_bg_color"
    )
    
    // Animate the border color
    val borderColor by animateColorAsState(
        targetValue = if (isChecked) checkedColor else uncheckedColor,
        animationSpec = tween(
            durationMillis = TaskCompletionAnimation.COMPLETION_DURATION_MS / 2
        ),
        label = "checkbox_border_color"
    )
    
    Canvas(
        modifier = modifier
            .size(size)
            .scale(scale)
    ) {
        val strokeWidth = 2.dp.toPx()
        val cornerRadius = 4.dp.toPx()
        
        // Draw background
        drawRoundRect(
            color = backgroundColor,
            cornerRadius = CornerRadius(cornerRadius, cornerRadius),
            size = Size(this.size.width, this.size.height)
        )
        
        // Draw border
        drawRoundRect(
            color = borderColor,
            cornerRadius = CornerRadius(cornerRadius, cornerRadius),
            size = Size(this.size.width, this.size.height),
            style = Stroke(width = strokeWidth)
        )
        
        // Draw checkmark with animation
        if (checkProgress > 0f) {
            val checkPath = Path().apply {
                // Checkmark path: starts from left-middle, goes to bottom-center, then to top-right
                val padding = this@Canvas.size.width * 0.2f
                val startX = padding
                val startY = this@Canvas.size.height * 0.5f
                val midX = this@Canvas.size.width * 0.4f
                val midY = this@Canvas.size.height - padding
                val endX = this@Canvas.size.width - padding
                val endY = padding
                
                moveTo(startX, startY)
                
                // First segment (to bottom)
                val firstSegmentProgress = (checkProgress * 2f).coerceAtMost(1f)
                val firstEndX = startX + (midX - startX) * firstSegmentProgress
                val firstEndY = startY + (midY - startY) * firstSegmentProgress
                lineTo(firstEndX, firstEndY)
                
                // Second segment (to top-right)
                if (checkProgress > 0.5f) {
                    val secondSegmentProgress = (checkProgress - 0.5f) * 2f
                    val secondEndX = midX + (endX - midX) * secondSegmentProgress
                    val secondEndY = midY + (endY - midY) * secondSegmentProgress
                    lineTo(secondEndX, secondEndY)
                }
            }
            
            drawPath(
                path = checkPath,
                color = checkmarkColor,
                style = Stroke(
                    width = strokeWidth * 1.5f,
                    cap = StrokeCap.Round
                )
            )
        }
    }
}

/**
 * Modifier that applies task completion animation effects.
 * 
 * Applies:
 * - Alpha fade to gray
 * - Vertical sink offset
 * 
 * @param isCompleted Whether the task is completed
 * @param onAnimationComplete Callback when animation completes
 */
@Composable
fun Modifier.taskCompletionEffect(
    isCompleted: Boolean,
    onAnimationComplete: () -> Unit = {}
): Modifier {
    // Animate alpha
    val alpha by animateFloatAsState(
        targetValue = if (isCompleted) TaskCompletionAnimation.COMPLETED_TEXT_ALPHA else 1f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioNoBouncy,
            stiffness = Spring.StiffnessLow
        ),
        finishedListener = { onAnimationComplete() },
        label = "task_alpha"
    )
    
    // Animate vertical offset (sink effect)
    val offsetY by animateFloatAsState(
        targetValue = if (isCompleted) TaskCompletionAnimation.SINK_OFFSET_DP else 0f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioNoBouncy,
            stiffness = Spring.StiffnessLow
        ),
        label = "task_offset"
    )
    
    return this
        .alpha(alpha)
        .offset { IntOffset(0, offsetY.dp.roundToPx()) }
}

/**
 * Composable wrapper that applies task completion animation to its content.
 * 
 * @param isCompleted Whether the task is completed
 * @param onAnimationComplete Callback when animation completes
 * @param modifier Modifier for the wrapper
 * @param content The content to animate
 */
@Composable
fun TaskCompletionAnimatedContent(
    isCompleted: Boolean,
    onAnimationComplete: () -> Unit = {},
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    // Animate alpha
    val alpha by animateFloatAsState(
        targetValue = if (isCompleted) TaskCompletionAnimation.COMPLETED_TEXT_ALPHA else 1f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioNoBouncy,
            stiffness = Spring.StiffnessLow
        ),
        finishedListener = { onAnimationComplete() },
        label = "task_content_alpha"
    )
    
    // Animate vertical offset (sink effect)
    val offsetY by animateFloatAsState(
        targetValue = if (isCompleted) TaskCompletionAnimation.SINK_OFFSET_DP else 0f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioNoBouncy,
            stiffness = Spring.StiffnessLow
        ),
        label = "task_content_offset"
    )
    
    Box(
        modifier = modifier
            .alpha(alpha)
            .offset { IntOffset(0, offsetY.dp.roundToPx()) }
    ) {
        content()
    }
}

/**
 * Animated strikethrough line that draws across completed task text.
 * 
 * @param isVisible Whether the strikethrough should be visible
 * @param color Color of the strikethrough line
 * @param strokeWidth Width of the strikethrough line
 * @param modifier Modifier for the composable
 */
@Composable
fun AnimatedStrikethrough(
    isVisible: Boolean,
    color: Color = Color.Gray,
    strokeWidth: Dp = 2.dp,
    modifier: Modifier = Modifier
) {
    val progress by animateFloatAsState(
        targetValue = if (isVisible) 1f else 0f,
        animationSpec = tween(
            durationMillis = TaskCompletionAnimation.COMPLETION_DURATION_MS,
            easing = FastOutSlowInEasing
        ),
        label = "strikethrough_progress"
    )
    
    Canvas(modifier = modifier) {
        if (progress > 0f) {
            val y = size.height / 2
            val endX = size.width * progress
            
            drawLine(
                color = color,
                start = Offset(0f, y),
                end = Offset(endX, y),
                strokeWidth = strokeWidth.toPx(),
                cap = StrokeCap.Round
            )
        }
    }
}

/**
 * Complete task item animation composable combining checkbox and text effects.
 * 
 * @param isCompleted Whether the task is completed
 * @param checkboxSize Size of the checkbox
 * @param onCompletionToggle Callback when completion is toggled
 * @param modifier Modifier for the composable
 * @param content The task content to display
 */
@Composable
fun AnimatedTaskItem(
    isCompleted: Boolean,
    checkboxSize: Dp = 24.dp,
    onCompletionToggle: () -> Unit,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    Box(modifier = modifier) {
        // Checkbox with animation
        AnimatedCheckbox(
            isChecked = isCompleted,
            onCheckedChange = { onCompletionToggle() },
            size = checkboxSize,
            modifier = Modifier.align(Alignment.CenterStart)
        )
        
        // Task content with completion effect
        TaskCompletionAnimatedContent(
            isCompleted = isCompleted,
            modifier = Modifier.align(Alignment.CenterStart)
        ) {
            content()
        }
    }
}
