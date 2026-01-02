package com.premiumtodo.presentation.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.*
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import com.premiumtodo.ink.brush.BrushType
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

/**
 * Floating toolbar with frosted glass effect capsule design.
 * 
 * Features:
 * - Draggable to any screen position with spring physics
 * - Auto-hide during active writing
 * - Expandable to show color picker and brush settings
 * - Frosted glass (毛玻璃) visual effect
 * 
 * Requirements: 12.1, 12.2, 12.3, 12.4
 * 
 * @param selectedBrushType Currently selected brush type
 * @param selectedColor Currently selected color
 * @param isExpanded Whether the toolbar is expanded
 * @param isVisible Whether the toolbar is visible (auto-hide during writing)
 * @param onBrushSelected Callback when a brush is selected
 * @param onColorSelected Callback when a color is selected
 * @param onExpandToggle Callback when expand/collapse is toggled
 * @param onUndoClick Callback for undo action
 * @param onRedoClick Callback for redo action
 * @param canUndo Whether undo is available
 * @param canRedo Whether redo is available
 * @param modifier Modifier for the composable
 */
@Composable
fun FloatingToolbar(
    selectedBrushType: BrushType,
    selectedColor: Color,
    isExpanded: Boolean,
    isVisible: Boolean = true,
    onBrushSelected: (BrushType) -> Unit,
    onColorSelected: (Color) -> Unit,
    onExpandToggle: () -> Unit,
    onUndoClick: () -> Unit,
    onRedoClick: () -> Unit,
    canUndo: Boolean = false,
    canRedo: Boolean = false,
    modifier: Modifier = Modifier
) {
    val configuration = LocalConfiguration.current
    val density = LocalDensity.current
    val scope = rememberCoroutineScope()
    
    // Screen dimensions
    val screenWidthPx = with(density) { configuration.screenWidthDp.dp.toPx() }
    val screenHeightPx = with(density) { configuration.screenHeightDp.dp.toPx() }
    
    // Toolbar position with spring animation
    val offsetX = remember { Animatable(screenWidthPx / 2 - 100f) }
    val offsetY = remember { Animatable(screenHeightPx - 200f) }
    
    // Spring animation spec for natural movement
    val springSpec = spring<Float>(
        dampingRatio = Spring.DampingRatioMediumBouncy,
        stiffness = Spring.StiffnessMedium
    )
    
    AnimatedVisibility(
        visible = isVisible,
        enter = fadeIn() + scaleIn(),
        exit = fadeOut() + scaleOut(),
        modifier = modifier
    ) {
        Box(
            modifier = Modifier
                .offset { IntOffset(offsetX.value.roundToInt(), offsetY.value.roundToInt()) }
                .pointerInput(Unit) {
                    detectDragGestures(
                        onDragEnd = {
                            // Snap to edges with spring animation
                            scope.launch {
                                val targetX = if (offsetX.value < screenWidthPx / 2) {
                                    16f // Snap to left
                                } else {
                                    screenWidthPx - 200f // Snap to right
                                }
                                offsetX.animateTo(targetX, springSpec)
                            }
                        },
                        onDrag = { change, dragAmount ->
                            change.consume()
                            scope.launch {
                                // Clamp position within screen bounds
                                val newX = (offsetX.value + dragAmount.x)
                                    .coerceIn(0f, screenWidthPx - 200f)
                                val newY = (offsetY.value + dragAmount.y)
                                    .coerceIn(0f, screenHeightPx - 100f)
                                offsetX.snapTo(newX)
                                offsetY.snapTo(newY)
                            }
                        }
                    )
                }
        ) {
            if (isExpanded) {
                ExpandedToolbar(
                    selectedBrushType = selectedBrushType,
                    selectedColor = selectedColor,
                    onBrushSelected = onBrushSelected,
                    onColorSelected = onColorSelected,
                    onCollapse = onExpandToggle,
                    onUndoClick = onUndoClick,
                    onRedoClick = onRedoClick,
                    canUndo = canUndo,
                    canRedo = canRedo
                )
            } else {
                CollapsedToolbar(
                    selectedBrushType = selectedBrushType,
                    selectedColor = selectedColor,
                    onExpand = onExpandToggle
                )
            }
        }
    }
}

/**
 * Collapsed toolbar showing only the current brush icon.
 */
@Composable
private fun CollapsedToolbar(
    selectedBrushType: BrushType,
    selectedColor: Color,
    onExpand: () -> Unit
) {
    FrostedGlassCapsule(
        modifier = Modifier.clickable(onClick = onExpand)
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            // Current brush icon with bounce animation on change
            val brushIcon = getBrushIcon(selectedBrushType)
            val scale = remember { Animatable(1f) }
            
            LaunchedEffect(selectedBrushType) {
                scale.animateTo(
                    targetValue = 1.2f,
                    animationSpec = spring(
                        dampingRatio = Spring.DampingRatioLowBouncy,
                        stiffness = Spring.StiffnessHigh
                    )
                )
                scale.animateTo(
                    targetValue = 1f,
                    animationSpec = spring(
                        dampingRatio = Spring.DampingRatioMediumBouncy,
                        stiffness = Spring.StiffnessMedium
                    )
                )
            }
            
            Icon(
                imageVector = brushIcon,
                contentDescription = "Current brush",
                tint = selectedColor,
                modifier = Modifier.size(24.dp)
            )
            
            // Color indicator
            Box(
                modifier = Modifier
                    .size(16.dp)
                    .clip(CircleShape)
                    .background(selectedColor)
                    .border(1.dp, Color.White.copy(alpha = 0.5f), CircleShape)
            )
        }
    }
}

/**
 * Expanded toolbar with brush selection, color picker, and undo/redo.
 */
@Composable
private fun ExpandedToolbar(
    selectedBrushType: BrushType,
    selectedColor: Color,
    onBrushSelected: (BrushType) -> Unit,
    onColorSelected: (Color) -> Unit,
    onCollapse: () -> Unit,
    onUndoClick: () -> Unit,
    onRedoClick: () -> Unit,
    canUndo: Boolean,
    canRedo: Boolean
) {
    FrostedGlassCapsule {
        Column(
            modifier = Modifier.padding(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Brush selection row
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                BrushType.values().forEach { brushType ->
                    BrushButton(
                        brushType = brushType,
                        isSelected = brushType == selectedBrushType,
                        color = selectedColor,
                        onClick = { onBrushSelected(brushType) }
                    )
                }
            }
            
            // Color palette
            ColorPalette(
                selectedColor = selectedColor,
                onColorSelected = onColorSelected
            )
            
            // Undo/Redo and collapse row
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = onUndoClick,
                    enabled = canUndo
                ) {
                    Icon(
                        imageVector = Icons.Default.Undo,
                        contentDescription = "Undo",
                        tint = if (canUndo) MaterialTheme.colorScheme.onSurface 
                               else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.3f)
                    )
                }
                
                IconButton(
                    onClick = onRedoClick,
                    enabled = canRedo
                ) {
                    Icon(
                        imageVector = Icons.Default.Redo,
                        contentDescription = "Redo",
                        tint = if (canRedo) MaterialTheme.colorScheme.onSurface 
                               else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.3f)
                    )
                }
                
                Spacer(modifier = Modifier.weight(1f))
                
                IconButton(onClick = onCollapse) {
                    Icon(
                        imageVector = Icons.Default.KeyboardArrowDown,
                        contentDescription = "Collapse toolbar"
                    )
                }
            }
        }
    }
}

/**
 * Brush selection button with bounce animation.
 */
@Composable
private fun BrushButton(
    brushType: BrushType,
    isSelected: Boolean,
    color: Color,
    onClick: () -> Unit
) {
    val scale by animateFloatAsState(
        targetValue = if (isSelected) 1.1f else 1f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioLowBouncy,
            stiffness = Spring.StiffnessHigh
        ),
        label = "brush_scale"
    )
    
    val backgroundColor = if (isSelected) {
        MaterialTheme.colorScheme.primaryContainer
    } else {
        Color.Transparent
    }
    
    Box(
        modifier = Modifier
            .size((40 * scale).dp)
            .clip(CircleShape)
            .background(backgroundColor)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = getBrushIcon(brushType),
            contentDescription = brushType.name,
            tint = if (isSelected) color else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f),
            modifier = Modifier.size(24.dp)
        )
    }
}

/**
 * Color palette for selecting ink color.
 */
@Composable
private fun ColorPalette(
    selectedColor: Color,
    onColorSelected: (Color) -> Unit
) {
    val colors = listOf(
        Color.Black,
        Color(0xFF1976D2), // Blue
        Color(0xFF388E3C), // Green
        Color(0xFFD32F2F), // Red
        Color(0xFF7B1FA2), // Purple
        Color(0xFFFF8F00), // Orange
        Color(0xFF455A64), // Blue Grey
        Color(0xFF5D4037)  // Brown
    )
    
    Row(
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        colors.forEach { color ->
            ColorButton(
                color = color,
                isSelected = color == selectedColor,
                onClick = { onColorSelected(color) }
            )
        }
    }
}

/**
 * Individual color selection button.
 */
@Composable
private fun ColorButton(
    color: Color,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    val scale by animateFloatAsState(
        targetValue = if (isSelected) 1.2f else 1f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMedium
        ),
        label = "color_scale"
    )
    
    Box(
        modifier = Modifier
            .size((24 * scale).dp)
            .clip(CircleShape)
            .background(color)
            .then(
                if (isSelected) {
                    Modifier.border(2.dp, Color.White, CircleShape)
                } else {
                    Modifier.border(1.dp, Color.White.copy(alpha = 0.3f), CircleShape)
                }
            )
            .clickable(onClick = onClick)
    )
}

/**
 * Frosted glass effect capsule container.
 * Creates a semi-transparent blurred background effect.
 */
@Composable
private fun FrostedGlassCapsule(
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    Box(
        modifier = modifier
            .shadow(
                elevation = 8.dp,
                shape = RoundedCornerShape(24.dp),
                ambientColor = Color.Black.copy(alpha = 0.1f),
                spotColor = Color.Black.copy(alpha = 0.1f)
            )
            .clip(RoundedCornerShape(24.dp))
            .background(
                brush = Brush.verticalGradient(
                    colors = listOf(
                        Color.White.copy(alpha = 0.9f),
                        Color.White.copy(alpha = 0.7f)
                    )
                )
            )
            .border(
                width = 1.dp,
                brush = Brush.verticalGradient(
                    colors = listOf(
                        Color.White.copy(alpha = 0.8f),
                        Color.White.copy(alpha = 0.2f)
                    )
                ),
                shape = RoundedCornerShape(24.dp)
            )
    ) {
        content()
    }
}

/**
 * Get the icon for a brush type.
 */
private fun getBrushIcon(brushType: BrushType): ImageVector {
    return when (brushType) {
        BrushType.FOUNTAIN_PEN -> Icons.Default.Edit
        BrushType.PENCIL -> Icons.Default.Create
        BrushType.MARKER -> Icons.Default.Brush
        BrushType.HIGHLIGHTER -> Icons.Default.Highlight
    }
}

/**
 * State holder for FloatingToolbar.
 */
@Composable
fun rememberFloatingToolbarState(
    initialBrushType: BrushType = BrushType.FOUNTAIN_PEN,
    initialColor: Color = Color.Black,
    initialExpanded: Boolean = false
): FloatingToolbarState {
    return remember {
        FloatingToolbarState(
            initialBrushType = initialBrushType,
            initialColor = initialColor,
            initialExpanded = initialExpanded
        )
    }
}

/**
 * State class for FloatingToolbar.
 */
class FloatingToolbarState(
    initialBrushType: BrushType,
    initialColor: Color,
    initialExpanded: Boolean
) {
    var selectedBrushType by mutableStateOf(initialBrushType)
        private set
    
    var selectedColor by mutableStateOf(initialColor)
        private set
    
    var isExpanded by mutableStateOf(initialExpanded)
        private set
    
    var isVisible by mutableStateOf(true)
        private set
    
    fun selectBrush(brushType: BrushType) {
        selectedBrushType = brushType
    }
    
    fun selectColor(color: Color) {
        selectedColor = color
    }
    
    fun toggleExpanded() {
        isExpanded = !isExpanded
    }
    
    fun setExpanded(expanded: Boolean) {
        isExpanded = expanded
    }
    
    fun show() {
        isVisible = true
    }
    
    fun hide() {
        isVisible = false
    }
}
