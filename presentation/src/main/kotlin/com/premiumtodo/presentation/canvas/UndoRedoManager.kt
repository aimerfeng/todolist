package com.premiumtodo.presentation.canvas

import com.premiumtodo.domain.canvas.CanvasOperation
import com.premiumtodo.domain.model.Stroke
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * Manages undo/redo history for canvas operations.
 * Maintains unlimited undo history as per Requirements 13.1.
 * 
 * Requirements: 13.1, 13.4, 13.5
 */
class UndoRedoManager {

    /**
     * State representing the current undo/redo availability.
     */
    data class UndoRedoState(
        val canUndo: Boolean,
        val canRedo: Boolean,
        val undoCount: Int,
        val redoCount: Int
    ) {
        companion object {
            val EMPTY = UndoRedoState(
                canUndo = false,
                canRedo = false,
                undoCount = 0,
                redoCount = 0
            )
        }
    }

    private val undoStack = mutableListOf<CanvasOperation>()
    private val redoStack = mutableListOf<CanvasOperation>()

    private val _state = MutableStateFlow(UndoRedoState.EMPTY)
    val state: StateFlow<UndoRedoState> = _state.asStateFlow()

    /**
     * Record an operation for potential undo.
     * Clears the redo stack as per standard undo/redo behavior.
     * 
     * @param operation The operation to record
     */
    fun recordOperation(operation: CanvasOperation) {
        undoStack.add(operation)
        redoStack.clear()
        updateState()
    }

    /**
     * Record adding a stroke.
     * 
     * @param stroke The stroke that was added
     */
    fun recordAddStroke(stroke: Stroke) {
        recordOperation(CanvasOperation.AddStroke(stroke))
    }

    /**
     * Record removing a stroke.
     * 
     * @param stroke The stroke that was removed
     */
    fun recordRemoveStroke(stroke: Stroke) {
        recordOperation(CanvasOperation.RemoveStroke(stroke))
    }

    /**
     * Get the operation to undo without removing it from the stack.
     * 
     * @return The operation to undo, or null if nothing to undo
     */
    fun peekUndo(): CanvasOperation? = undoStack.lastOrNull()

    /**
     * Get the operation to redo without removing it from the stack.
     * 
     * @return The operation to redo, or null if nothing to redo
     */
    fun peekRedo(): CanvasOperation? = redoStack.lastOrNull()

    /**
     * Pop an operation from the undo stack and push to redo stack.
     * 
     * @return The operation that was undone, or null if nothing to undo
     */
    fun undo(): CanvasOperation? {
        if (undoStack.isEmpty()) return null
        
        val operation = undoStack.removeLast()
        redoStack.add(operation)
        updateState()
        return operation
    }

    /**
     * Pop an operation from the redo stack and push to undo stack.
     * 
     * @return The operation that was redone, or null if nothing to redo
     */
    fun redo(): CanvasOperation? {
        if (redoStack.isEmpty()) return null
        
        val operation = redoStack.removeLast()
        undoStack.add(operation)
        updateState()
        return operation
    }

    /**
     * Check if undo is available.
     */
    fun canUndo(): Boolean = undoStack.isNotEmpty()

    /**
     * Check if redo is available.
     */
    fun canRedo(): Boolean = redoStack.isNotEmpty()

    /**
     * Get the number of operations that can be undone.
     */
    fun getUndoCount(): Int = undoStack.size

    /**
     * Get the number of operations that can be redone.
     */
    fun getRedoCount(): Int = redoStack.size

    /**
     * Clear all history.
     */
    fun clear() {
        undoStack.clear()
        redoStack.clear()
        updateState()
    }

    /**
     * Get all operations in the undo stack (for persistence).
     */
    fun getUndoHistory(): List<CanvasOperation> = undoStack.toList()

    /**
     * Get all operations in the redo stack (for persistence).
     */
    fun getRedoHistory(): List<CanvasOperation> = redoStack.toList()

    /**
     * Restore history from persisted state.
     * 
     * @param undoHistory The undo operations to restore
     * @param redoHistory The redo operations to restore
     */
    fun restoreHistory(undoHistory: List<CanvasOperation>, redoHistory: List<CanvasOperation>) {
        undoStack.clear()
        undoStack.addAll(undoHistory)
        redoStack.clear()
        redoStack.addAll(redoHistory)
        updateState()
    }

    private fun updateState() {
        _state.value = UndoRedoState(
            canUndo = undoStack.isNotEmpty(),
            canRedo = redoStack.isNotEmpty(),
            undoCount = undoStack.size,
            redoCount = redoStack.size
        )
    }
}
