package com.premiumtodo.ink.recognizer

import com.premiumtodo.domain.model.BoundingBox
import com.premiumtodo.domain.model.PointF

/**
 * Sealed class representing the result of shape recognition.
 * Each subclass represents a different recognized symbol type.
 */
sealed class RecognitionResult {
    /** Confidence score of the recognition (0.0 to 1.0) */
    abstract val confidence: Float
    
    /** The type of symbol recognized */
    abstract val symbolType: SymbolType
    
    /**
     * Checkbox recognition result.
     * @property bounds The bounding box of the recognized checkbox
     * @property confidence Recognition confidence (0.0 to 1.0)
     */
    data class Checkbox(
        val bounds: BoundingBox,
        override val confidence: Float
    ) : RecognitionResult() {
        override val symbolType: SymbolType = SymbolType.CHECKBOX
    }
    
    /**
     * Strikethrough recognition result.
     * @property targetStrokeIds IDs of strokes that the strikethrough passes through
     * @property targetTaskId ID of the task being struck through (if applicable)
     * @property confidence Recognition confidence (0.0 to 1.0)
     */
    data class Strikethrough(
        val targetStrokeIds: List<String>,
        val targetTaskId: String?,
        override val confidence: Float
    ) : RecognitionResult() {
        override val symbolType: SymbolType = SymbolType.STRIKETHROUGH
    }
    
    /**
     * Star symbol recognition result.
     * @property position Center position of the star
     * @property confidence Recognition confidence (0.0 to 1.0)
     */
    data class Star(
        val position: PointF,
        override val confidence: Float
    ) : RecognitionResult() {
        override val symbolType: SymbolType = SymbolType.STAR
    }
    
    /**
     * Wavy line recognition result.
     * @property targetTaskId ID of the task under the wavy line
     * @property confidence Recognition confidence (0.0 to 1.0)
     */
    data class WavyLine(
        val targetTaskId: String?,
        override val confidence: Float
    ) : RecognitionResult() {
        override val symbolType: SymbolType = SymbolType.WAVY_LINE
    }
    
    /**
     * Arrow recognition result.
     * @property direction Direction the arrow is pointing
     * @property position Position of the arrow
     * @property confidence Recognition confidence (0.0 to 1.0)
     */
    data class Arrow(
        val direction: Direction,
        val position: PointF,
        override val confidence: Float
    ) : RecognitionResult() {
        override val symbolType: SymbolType = SymbolType.ARROW
    }
    
    /**
     * Circle recognition result.
     * @property enclosedText Text enclosed by the circle (if any)
     * @property bounds Bounding box of the circle
     * @property confidence Recognition confidence (0.0 to 1.0)
     */
    data class Circle(
        val enclosedText: String,
        val bounds: BoundingBox,
        override val confidence: Float
    ) : RecognitionResult() {
        override val symbolType: SymbolType = SymbolType.CIRCLE
    }
}

/**
 * Direction enum for arrow recognition.
 */
enum class Direction {
    LEFT,
    RIGHT,
    UP,
    DOWN
}
