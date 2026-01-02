package com.premiumtodo.presentation.canvas

import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import com.premiumtodo.domain.canvas.CanvasManager
import com.premiumtodo.domain.model.BoundingBox
import com.premiumtodo.domain.model.Stroke
import com.premiumtodo.domain.model.StrokePoint
import com.premiumtodo.domain.model.Viewport
import com.premiumtodo.ink.brush.Brush
import com.premiumtodo.ink.predictor.PredictedPoint
import kotlinx.coroutines.launch
import java.util.UUID

/**
 * Main canvas screen composable that integrates InkCanvas with CanvasManager.
 * 
 * Provides:
 * - Infinite canvas with pan and zoom (Requirements: 6.1, 6.2)
 * - Stroke rendering via OpenGL (Requirements: 1.2, 1.3)
 * - Touch input handling for drawing
 * - Gesture handling for navigation
 * 
 * @param canvasManager The canvas manager for state management
 * @param currentBrush The currently selected brush
 * @param isDrawingMode Whether the user is in drawing mode (vs navigation mode)
 * @param onStrokeCompleted Callback when a stroke is completed
 * @param modifier Modifier for the composable
 * @param content Additional content to overlay on the canvas (e.g., floating toolbar)
 */
@Composable
fun CanvasScreen(
    canvasManager: CanvasManager,
    currentBrush: Brush?,
    isDrawingMode: Boolean = true,
    onStrokeCompleted: (Stroke) -> Unit = {},
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit = {}
) {
    val canvasState by canvasManager.canvasState.collectAsState()
    val scope = rememberCoroutineScope()
    
    // Viewport controller for pan/zoom with spring physics
    val viewportController = remember {
        ViewportController(scope) { viewport ->
            canvasManager.setViewport(viewport)
        }
    }
    
    // Current stroke being drawn
    var currentStrokePoints by remember { mutableStateOf<List<PredictedPoint>>(emptyList()) }
    
    Box(modifier = modifier.fillMaxSize()) {
        // Main canvas layer
        if (isDrawingMode) {
            // Drawing mode - handle touch for strokes
            InkCanvas(
                strokes = canvasState.strokes,
                viewport = canvasState.viewport,
                currentBrush = currentBrush,
                onStrokeStart = {
                    currentStrokePoints = emptyList()
                },
                onStrokePoint = { point ->
                    currentStrokePoints = currentStrokePoints + point
                },
                onStrokeEnd = { points ->
                    if (points.isNotEmpty() && currentBrush != null) {
                        val stroke = createStrokeFromPoints(
                            points = points,
                            brushId = currentBrush.id,
                            color = 0xFF000000.toInt() // Default black, should come from brush
                        )
                        scope.launch {
                            canvasManager.addStroke(stroke)
                            onStrokeCompleted(stroke)
                        }
                    }
                    currentStrokePoints = emptyList()
                },
                modifier = Modifier.fillMaxSize()
            )
        } else {
            // Navigation mode - handle gestures for pan/zoom
            InkCanvas(
                strokes = canvasState.strokes,
                viewport = canvasState.viewport,
                currentBrush = null,
                modifier = Modifier
                    .fillMaxSize()
                    .pointerInput(Unit) {
                        detectTransformGestures { centroid, pan, zoom, _ ->
                            if (zoom != 1f) {
                                viewportController.onZoom(zoom, centroid)
                            }
                            if (pan != Offset.Zero) {
                                viewportController.onPan(pan)
                            }
                        }
                    }
                    .pointerInput(Unit) {
                        detectTapGestures(
                            onDoubleTap = { offset ->
                                viewportController.doubleTapToFit(
                                    contentWidth = 1000f, // Should be calculated from content
                                    screenWidth = size.width.toFloat(),
                                    tapPoint = offset
                                )
                            }
                        )
                    }
            )
        }
        
        // Overlay content (floating toolbar, etc.)
        // Compose UI elements automatically float above TextureView
        content()
    }
}

/**
 * Creates a Stroke domain model from predicted points.
 */
private fun createStrokeFromPoints(
    points: List<PredictedPoint>,
    brushId: String,
    color: Int
): Stroke {
    val strokePoints = points.map { point ->
        StrokePoint(
            x = point.x,
            y = point.y,
            pressure = point.pressure,
            tiltX = point.tiltX,
            tiltY = point.tiltY,
            timestamp = point.timestamp
        )
    }
    
    // Calculate bounding box
    val minX = strokePoints.minOfOrNull { it.x } ?: 0f
    val maxX = strokePoints.maxOfOrNull { it.x } ?: 0f
    val minY = strokePoints.minOfOrNull { it.y } ?: 0f
    val maxY = strokePoints.maxOfOrNull { it.y } ?: 0f
    
    return Stroke(
        id = UUID.randomUUID().toString(),
        points = strokePoints,
        brushId = brushId,
        color = color,
        createdAt = System.currentTimeMillis(),
        boundingBox = BoundingBox(minX, minY, maxX, maxY)
    )
}

/**
 * Preview-friendly version of CanvasScreen for Compose previews.
 */
@Composable
fun CanvasScreenPreview(
    strokes: List<Stroke> = emptyList(),
    viewport: Viewport = Viewport.DEFAULT,
    modifier: Modifier = Modifier
) {
    Box(modifier = modifier.fillMaxSize()) {
        // In preview, we just show a placeholder
        // Real rendering requires OpenGL context
    }
}
