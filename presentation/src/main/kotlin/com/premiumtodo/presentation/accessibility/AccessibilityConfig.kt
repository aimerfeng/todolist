package com.premiumtodo.presentation.accessibility

import android.content.Context
import android.provider.Settings
import androidx.compose.runtime.Composable
import androidx.compose.runtime.State
import androidx.compose.runtime.produceState
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Density
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/**
 * Accessibility configuration for the Premium Todo App.
 * 
 * Provides utilities for:
 * - Dynamic text sizing (Requirement 19.1)
 * - Reduced motion detection (Requirement 19.4)
 * - Screen reader support (Requirement 19.3)
 * 
 * Requirements: 19.1, 19.3, 19.4
 */
object AccessibilityConfig {
    
    /**
     * Minimum font scale factor supported.
     */
    const val MIN_FONT_SCALE = 0.85f
    
    /**
     * Maximum font scale factor supported.
     */
    const val MAX_FONT_SCALE = 2.0f
    
    /**
     * Default font scale factor.
     */
    const val DEFAULT_FONT_SCALE = 1.0f
    
    /**
     * Check if reduced motion is enabled in system settings.
     * 
     * @param context Android context
     * @return true if reduced motion is enabled
     * 
     * Requirement: 19.4
     */
    fun isReducedMotionEnabled(context: Context): Boolean {
        return try {
            val animationScale = Settings.Global.getFloat(
                context.contentResolver,
                Settings.Global.ANIMATOR_DURATION_SCALE,
                1.0f
            )
            animationScale == 0f
        } catch (e: Exception) {
            false
        }
    }
    
    /**
     * Check if a screen reader (TalkBack) is enabled.
     * 
     * @param context Android context
     * @return true if screen reader is active
     * 
     * Requirement: 19.3
     */
    fun isScreenReaderEnabled(context: Context): Boolean {
        val accessibilityManager = context.getSystemService(Context.ACCESSIBILITY_SERVICE) 
            as? android.view.accessibility.AccessibilityManager
        return accessibilityManager?.isEnabled == true && 
               accessibilityManager.isTouchExplorationEnabled
    }
    
    /**
     * Get the system font scale factor.
     * 
     * @param context Android context
     * @return Font scale factor (1.0 = normal)
     * 
     * Requirement: 19.1
     */
    fun getSystemFontScale(context: Context): Float {
        return context.resources.configuration.fontScale.coerceIn(MIN_FONT_SCALE, MAX_FONT_SCALE)
    }
    
    /**
     * Create a Density object that respects system font scaling.
     * 
     * @param context Android context
     * @return Density with proper font scaling
     * 
     * Requirement: 19.1
     */
    fun createScaledDensity(context: Context): Density {
        val fontScale = getSystemFontScale(context)
        val density = context.resources.displayMetrics.density
        return Density(
            density = density,
            fontScale = fontScale
        )
    }
}
