package com.premiumtodo.presentation.canvas

import android.view.MotionEvent
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.*
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.pointerInteropFilter
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import com.premiumtodo.domain.model.Stroke
import com.premiumtodo.domain.model.Viewport
import com.premiumtodo.ink.brush.Brush
import com.premiumtodo.ink.predictor.PredictedPoint
import com.premiumtodo.ink.renderer.InkCanvasView

/**
 * Composable wrapper for the InkCanvasView using AndroidView.
 * 
 * Uses TextureView internally to avoid Z-ordering issues with Compose UI elements.
 * Compose UI elements (floating toolbar, dialogs) will automatically float above the canvas.
 * 
 * Requirements: 1.2, 6.1
 * 
 * @param strokes List of strokes to render on the canvas
 * @param viewport Current viewport state (zoom and pan)
 * @param currentBrush The currently selected brush for drawing
 * @param onStrokeStart Callback when a new stroke begins
 * @param onStrokePoint Callback for each point during stroke drawing
 * @param onStrokeEnd Callback when a stroke ends with all predicted points
 * @param modifier Modifier for the composable
 */
@OptIn(ExperimentalComposeUiApi::class)
@Composable
fun InkCanvas(
    strokes: List<Stroke>,
    viewport: Viewport,
    currentBrush: Brush?,
    onStrokeStart: () -> Unit = {},
    onStrokePoint: (PredictedPoint) -> Unit = {},
    onStrokeEnd: (List<PredictedPoint>) -> Unit = {},
    modifier: Modifier = Modifier
) {
    // Track the InkCanvasView instance
    var canvasView by remember { mutableStateOf<InkCanvasView?>(null) }
    
    // Track current stroke points
    val currentStrokePoints = remember { mutableStateListOf<PredictedPoint>() }
    
    // Lifecycle observer to release resources
    val lifecycleOwner = LocalLifecycleOwner.current
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_DESTROY) {
                canvasView?.release()
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
        }
    }
    
    // Update brush when it changes
    LaunchedEffect(currentBrush) {
        currentBrush?.let { brush ->
            canvasView?.setBrush(brush)
        }
    }
    
    // Render canvas when strokes or viewport change
    LaunchedEffect(strokes, viewport) {
        canvasView?.renderCanvas(strokes, viewport)
    }
    
    Box(modifier = modifier.fillMaxSize()) {
        AndroidView(
            factory = { context ->
                InkCanvasView(context).also { view ->
                    canvasView = view
                    currentBrush?.let { view.setBrush(it) }
                    view.renderCanvas(strokes, viewport)
                }
            },
            update = { view ->
                // Update brush if changed
                currentBrush?.let { view.setBrush(it) }
                // Re-render canvas with current state
                view.renderCanvas(strokes, viewport)
            },
            modifier = Modifier
                .fillMaxSize()
                .pointerInteropFilter { event ->
                    handleTouchEvent(
                        event = event,
                        canvasView = canvasView,
                        currentStrokePoints = currentStrokePoints,
                        onStrokeStart = onStrokeStart,
                        onStrokePoint = onStrokePoint,
                        onStrokeEnd = onStrokeEnd
                    )
                }
        )
    }
}

/**
 * Handles touch events for stroke drawing.
 */
private fun handleTouchEvent(
    event: MotionEvent,
    canvasView: InkCanvasView?,
    currentStrokePoints: MutableList<PredictedPoint>,
    onStrokeStart: () -> Unit,
    onStrokePoint: (PredictedPoint) -> Unit,
    onStrokeEnd: (List<PredictedPoint>) -> Unit
): Boolean {
    when (event.actionMasked) {
        MotionEvent.ACTION_DOWN -> {
            currentStrokePoints.clear()
            onStrokeStart()
            
            val point = createPredictedPoint(event)
            currentStrokePoints.add(point)
            onStrokePoint(point)
            canvasView?.renderStroke(currentStrokePoints.toList())
            return true
        }
        
        MotionEvent.ACTION_MOVE -> {
            // Handle historical points for smoother strokes
            for (i in 0 until event.historySize) {
                val historicalPoint = createHistoricalPredictedPoint(event, i)
                currentStrokePoints.add(historicalPoint)
                onStrokePoint(historicalPoint)
            }
            
            val point = createPredictedPoint(event)
            currentStrokePoints.add(point)
            onStrokePoint(point)
            canvasView?.renderStroke(currentStrokePoints.toList())
            return true
        }
        
        MotionEvent.ACTION_UP, MotionEvent.ACTION_CANCEL -> {
            val point = createPredictedPoint(event)
            currentStrokePoints.add(point)
            onStrokePoint(point)
            
            onStrokeEnd(currentStrokePoints.toList())
            currentStrokePoints.clear()
            return true
        }
    }
    return false
}

/**
 * Creates a PredictedPoint from a MotionEvent.
 */
private fun createPredictedPoint(event: MotionEvent): PredictedPoint {
    return PredictedPoint(
        x = event.x,
        y = event.y,
        pressure = event.pressure.coerceIn(0f, 1f),
        tiltX = event.getAxisValue(MotionEvent.AXIS_TILT) * 
                kotlin.math.cos(event.orientation).coerceIn(-1f, 1f),
        tiltY = event.getAxisValue(MotionEvent.AXIS_TILT) * 
                kotlin.math.sin(event.orientation).coerceIn(-1f, 1f),
        timestamp = event.eventTime,
        isPredicted = false
    )
}

/**
 * Creates a PredictedPoint from historical data in a MotionEvent.
 */
private fun createHistoricalPredictedPoint(event: MotionEvent, historyIndex: Int): PredictedPoint {
    return PredictedPoint(
        x = event.getHistoricalX(historyIndex),
        y = event.getHistoricalY(historyIndex),
        pressure = event.getHistoricalPressure(historyIndex).coerceIn(0f, 1f),
        tiltX = event.getHistoricalAxisValue(MotionEvent.AXIS_TILT, historyIndex) *
                kotlin.math.cos(event.getHistoricalOrientation(historyIndex)).coerceIn(-1f, 1f),
        tiltY = event.getHistoricalAxisValue(MotionEvent.AXIS_TILT, historyIndex) *
                kotlin.math.sin(event.getHistoricalOrientation(historyIndex)).coerceIn(-1f, 1f),
        timestamp = event.getHistoricalEventTime(historyIndex),
        isPredicted = false
    )
}

/**
 * Start drying animation for a stroke.
 * Call this after a stroke is completed and added to the canvas.
 */
@Composable
fun rememberInkCanvasState(): InkCanvasState {
    return remember { InkCanvasState() }
}

/**
 * State holder for InkCanvas interactions.
 */
class InkCanvasState {
    private var canvasView: InkCanvasView? = null
    
    internal fun setCanvasView(view: InkCanvasView) {
        canvasView = view
    }
    
    /**
     * Start the drying animation for a stroke.
     */
    fun startStrokeDrying(strokeId: String) {
        canvasView?.startStrokeDrying(strokeId)
    }
    
    /**
     * Check if a stroke is fully dry.
     */
    fun isStrokeDry(strokeId: String): Boolean {
        return canvasView?.isStrokeDry(strokeId) ?: true
    }
    
    /**
     * Get the dryness level of a stroke.
     */
    fun getStrokeDryness(strokeId: String): Float {
        return canvasView?.getStrokeDryness(strokeId) ?: 1f
    }
}
