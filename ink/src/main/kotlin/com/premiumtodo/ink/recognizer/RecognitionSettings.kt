package com.premiumtodo.ink.recognizer

/**
 * Settings for shape recognition behavior.
 */
data class RecognitionSettings(
    /** Master toggle to enable/disable all recognition */
    val masterEnabled: Boolean = true,
    
    /** Individual toggles for each symbol type */
    val enabledSymbols: Map<SymbolType, Boolean> = SymbolType.values().associateWith { true },
    
    /** Recognition sensitivity (0.0 = strict, 1.0 = loose) */
    val sensitivity: Float = 0.5f
) {
    init {
        require(sensitivity in 0f..1f) { "Sensitivity must be between 0.0 and 1.0" }
    }
    
    /**
     * Checks if a specific symbol type is enabled.
     * Returns false if master toggle is disabled.
     */
    fun isSymbolEnabled(type: SymbolType): Boolean {
        return masterEnabled && (enabledSymbols[type] ?: false)
    }
    
    /**
     * Gets the confidence threshold based on sensitivity.
     * Higher sensitivity = lower threshold (more lenient).
     */
    fun getConfidenceThreshold(): Float {
        // Sensitivity 0.0 → threshold 0.8 (strict)
        // Sensitivity 0.5 → threshold 0.5 (default)
        // Sensitivity 1.0 → threshold 0.2 (loose)
        return 0.8f - (sensitivity * 0.6f)
    }
    
    companion object {
        /** Default settings with all recognition enabled */
        val DEFAULT = RecognitionSettings()
        
        /** Settings with all recognition disabled */
        val DISABLED = RecognitionSettings(masterEnabled = false)
    }
}
