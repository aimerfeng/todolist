package com.premiumtodo.presentation.tablet

import android.app.Activity
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/**
 * Window size class for adaptive layouts.
 * 
 * Based on Material Design 3 window size classes:
 * - Compact: < 600dp (phones in portrait)
 * - Medium: 600dp - 840dp (tablets in portrait, foldables)
 * - Expanded: > 840dp (tablets in landscape, desktops)
 * 
 * Requirements: 17.1, 17.2, 17.3
 */
enum class WindowWidthSizeClass {
    COMPACT,
    MEDIUM,
    EXPANDED
}

enum class WindowHeightSizeClass {
    COMPACT,
    MEDIUM,
    EXPANDED
}

/**
 * Combined window size class for both dimensions.
 */
data class WindowSizeClass(
    val widthSizeClass: WindowWidthSizeClass,
    val heightSizeClass: WindowHeightSizeClass
) {
    /**
     * Returns true if the device should use tablet layout.
     * Tablet layout is used for Medium and Expanded width classes.
     */
    val isTablet: Boolean
        get() = widthSizeClass != WindowWidthSizeClass.COMPACT
    
    /**
     * Returns true if the device should use expanded layout with sidebar.
     * Expanded layout shows sidebar navigation.
     */
    val isExpanded: Boolean
        get() = widthSizeClass == WindowWidthSizeClass.EXPANDED
    
    /**
     * Returns true if split view should be used.
     * Split view shows task list and canvas side by side.
     */
    val shouldUseSplitView: Boolean
        get() = widthSizeClass == WindowWidthSizeClass.EXPANDED
}

/**
 * Calculate window size class from screen width.
 */
fun calculateWindowWidthSizeClass(widthDp: Dp): WindowWidthSizeClass {
    return when {
        widthDp < 600.dp -> WindowWidthSizeClass.COMPACT
        widthDp < 840.dp -> WindowWidthSizeClass.MEDIUM
        else -> WindowWidthSizeClass.EXPANDED
    }
}

/**
 * Calculate window size class from screen height.
 */
fun calculateWindowHeightSizeClass(heightDp: Dp): WindowHeightSizeClass {
    return when {
        heightDp < 480.dp -> WindowHeightSizeClass.COMPACT
        heightDp < 900.dp -> WindowHeightSizeClass.MEDIUM
        else -> WindowHeightSizeClass.EXPANDED
    }
}

/**
 * Composable to calculate and remember window size class.
 */
@Composable
fun rememberWindowSizeClass(): WindowSizeClass {
    val configuration = LocalConfiguration.current
    
    return remember(configuration.screenWidthDp, configuration.screenHeightDp) {
        WindowSizeClass(
            widthSizeClass = calculateWindowWidthSizeClass(configuration.screenWidthDp.dp),
            heightSizeClass = calculateWindowHeightSizeClass(configuration.screenHeightDp.dp)
        )
    }
}
