package com.premiumtodo.presentation.accessibility

import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext

/**
 * Unified accessibility state for the application.
 * 
 * Combines all accessibility settings into a single state object
 * for easy access throughout the app.
 * 
 * Requirements: 19.1, 19.3, 19.4
 */
data class AccessibilityState(
    /**
     * Current font scale factor from system settings.
     * Requirement: 19.1
     */
    val fontScale: Float,
    
    /**
     * Whether a screen reader (TalkBack) is active.
     * Requirement: 19.3
     */
    val isScreenReaderEnabled: Boolean,
    
    /**
     * Whether reduced motion is enabled in system settings.
     * Requirement: 19.4
     */
    val isReducedMotionEnabled: Boolean
) {
    companion object {
        /**
         * Default accessibility state with standard settings.
         */
        val Default = AccessibilityState(
            fontScale = 1.0f,
            isScreenReaderEnabled = false,
            isReducedMotionEnabled = false
        )
    }
}

/**
 * Composition local for accessibility state.
 */
val LocalAccessibilityState = compositionLocalOf { AccessibilityState.Default }

/**
 * Unified accessibility provider that sets up all accessibility features.
 * 
 * This provider should wrap the root of your app to ensure all
 * accessibility features are available throughout the UI.
 * 
 * Usage:
 * ```
 * AccessibilityProvider {
 *     // Your app content
 *     MainScreen()
 * }
 * ```
 * 
 * Requirements: 19.1, 19.3, 19.4
 */
@Composable
fun AccessibilityProvider(
    content: @Composable () -> Unit
) {
    val context = LocalContext.current
    
    val accessibilityState = remember(context) {
        AccessibilityState(
            fontScale = AccessibilityConfig.getSystemFontScale(context),
            isScreenReaderEnabled = AccessibilityConfig.isScreenReaderEnabled(context),
            isReducedMotionEnabled = AccessibilityConfig.isReducedMotionEnabled(context)
        )
    }
    
    CompositionLocalProvider(
        LocalAccessibilityState provides accessibilityState,
        LocalReducedMotion provides accessibilityState.isReducedMotionEnabled
    ) {
        ScaledTextProvider {
            content()
        }
    }
}

/**
 * Composable helper to access current accessibility state.
 */
@Composable
fun rememberAccessibilityState(): AccessibilityState {
    return LocalAccessibilityState.current
}

/**
 * Check if screen reader is currently active.
 * 
 * Requirement: 19.3
 */
@Composable
fun isScreenReaderActive(): Boolean {
    return LocalAccessibilityState.current.isScreenReaderEnabled
}

/**
 * Get current font scale.
 * 
 * Requirement: 19.1
 */
@Composable
fun currentFontScale(): Float {
    return LocalAccessibilityState.current.fontScale
}
