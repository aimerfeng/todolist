package com.premiumtodo.presentation.canvas

import com.premiumtodo.domain.canvas.CanvasManager
import com.premiumtodo.domain.canvas.CanvasOperation
import com.premiumtodo.domain.model.BoundingBox
import com.premiumtodo.domain.model.CanvasState
import com.premiumtodo.domain.model.Stroke
import com.premiumtodo.domain.model.Viewport
import com.premiumtodo.domain.repository.StrokeRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Implementation of CanvasManager that manages canvas state, strokes, and undo/redo operations.
 * 
 * Requirements: 6.1, 6.2, 13.1, 13.4, 13.5
 */
@Singleton
class CanvasManagerImpl @Inject constructor(
    private val strokeRepository: StrokeRepository
) : CanvasManager {

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main)

    private val _canvasState = MutableStateFlow(CanvasState.EMPTY)
    override val canvasState: StateFlow<CanvasState> = _canvasState.asStateFlow()

    private var _currentPageId: String? = null
    override val currentPageId: String?
        get() = _currentPageId

    // Undo/Redo manager for history operations
    private val undoRedoManager = UndoRedoManager()

    // In-memory stroke cache for current page
    private val strokeCache = mutableMapOf<String, Stroke>()

    override suspend fun loadPage(pageId: String) {
        _currentPageId = pageId
        clearHistory()
        strokeCache.clear()

        // Load strokes from repository
        strokeRepository.getStrokesByPage(pageId).collect { strokes ->
            strokeCache.clear()
            strokes.forEach { stroke ->
                strokeCache[stroke.id] = stroke
            }
            updateCanvasState()
        }
    }

    override suspend fun addStroke(stroke: Stroke) {
        val pageId = _currentPageId ?: return

        // Add to cache
        strokeCache[stroke.id] = stroke

        // Persist to repository
        strokeRepository.insertStroke(stroke)

        // Record operation for undo using UndoRedoManager
        undoRedoManager.recordAddStroke(stroke)

        updateCanvasState()
    }

    override suspend fun removeStroke(strokeId: String) {
        val stroke = strokeCache[strokeId] ?: return

        // Remove from cache
        strokeCache.remove(strokeId)

        // Remove from repository
        strokeRepository.deleteStroke(strokeId)

        // Record operation for undo using UndoRedoManager
        undoRedoManager.recordRemoveStroke(stroke)

        updateCanvasState()
    }

    override fun setViewport(viewport: Viewport) {
        // Clamp scale to valid range [0.25, 4.0]
        val clampedViewport = viewport.withClampedScale()
        _canvasState.update { it.copy(viewport = clampedViewport) }
    }

    override suspend fun getStrokesInRegion(region: BoundingBox): List<Stroke> {
        val pageId = _currentPageId ?: return emptyList()
        return strokeRepository.getStrokesInRegion(pageId, region)
    }

    override suspend fun undo(): Boolean {
        val operation = undoRedoManager.undo() ?: return false
        
        // Apply inverse operation
        when (operation) {
            is CanvasOperation.AddStroke -> {
                strokeCache.remove(operation.stroke.id)
                strokeRepository.deleteStroke(operation.stroke.id)
            }
            is CanvasOperation.RemoveStroke -> {
                strokeCache[operation.stroke.id] = operation.stroke
                strokeRepository.insertStroke(operation.stroke)
            }
        }

        updateCanvasState()
        return true
    }

    override suspend fun redo(): Boolean {
        val operation = undoRedoManager.redo() ?: return false
        
        // Re-apply original operation
        when (operation) {
            is CanvasOperation.AddStroke -> {
                strokeCache[operation.stroke.id] = operation.stroke
                strokeRepository.insertStroke(operation.stroke)
            }
            is CanvasOperation.RemoveStroke -> {
                strokeCache.remove(operation.stroke.id)
                strokeRepository.deleteStroke(operation.stroke.id)
            }
        }

        updateCanvasState()
        return true
    }

    override fun clearHistory() {
        undoRedoManager.clear()
        updateCanvasState()
    }

    override fun getUndoCount(): Int = undoRedoManager.getUndoCount()

    override fun getRedoCount(): Int = undoRedoManager.getRedoCount()

    private fun updateCanvasState() {
        _canvasState.update { currentState ->
            currentState.copy(
                strokes = strokeCache.values.toList(),
                canUndo = undoRedoManager.canUndo(),
                canRedo = undoRedoManager.canRedo()
            )
        }
    }
}
