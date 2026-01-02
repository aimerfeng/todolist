package com.premiumtodo.ink.recognizer

import com.premiumtodo.domain.model.Stroke

/**
 * Interface for shape recognition.
 * Analyzes strokes and identifies symbols that can trigger actions.
 * 
 * Requirements: 10.1, 10.2, 10.6
 */
interface ShapeRecognizer {
    /**
     * Analyzes a stroke and attempts to recognize a symbol.
     * 
     * @param stroke The stroke to analyze
     * @param context Context information including surrounding content
     * @return Recognition result if a symbol is recognized with sufficient confidence, null otherwise
     */
    fun recognize(stroke: Stroke, context: RecognitionContext): RecognitionResult?
    
    /**
     * Gets the current recognition settings.
     */
    fun getSettings(): RecognitionSettings
    
    /**
     * Updates the recognition settings.
     */
    fun updateSettings(settings: RecognitionSettings)
    
    /**
     * Gets the set of currently enabled symbol types.
     */
    fun getEnabledSymbols(): Set<SymbolType>
    
    /**
     * Sets whether a specific symbol type is enabled.
     */
    fun setSymbolEnabled(type: SymbolType, enabled: Boolean)
    
    /**
     * Sets the recognition sensitivity.
     * @param sensitivity Value from 0.0 (strict) to 1.0 (loose)
     */
    fun setSensitivity(sensitivity: Float)
    
    /**
     * Enables or disables all recognition via master toggle.
     */
    fun setMasterEnabled(enabled: Boolean)
}
