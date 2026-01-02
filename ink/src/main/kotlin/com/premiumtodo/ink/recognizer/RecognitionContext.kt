package com.premiumtodo.ink.recognizer

import com.premiumtodo.domain.model.BoundingBox
import com.premiumtodo.domain.model.Stroke

/**
 * Context information for shape recognition.
 * Contains surrounding content that may affect recognition decisions.
 */
data class RecognitionContext(
    /** All strokes on the current page */
    val pageStrokes: List<Stroke>,
    
    /** Bounding boxes of existing tasks (for strikethrough detection) */
    val taskBoundingBoxes: List<TaskBoundingInfo>,
    
    /** Whether the stroke is at the start of a line */
    val isAtLineStart: Boolean
)

/**
 * Information about a task's bounding box for strikethrough detection.
 */
data class TaskBoundingInfo(
    val taskId: String,
    val strokeIds: List<String>,
    val boundingBox: BoundingBox
)
