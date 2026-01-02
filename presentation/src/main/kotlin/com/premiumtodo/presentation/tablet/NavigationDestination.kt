package com.premiumtodo.presentation.tablet

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.ui.graphics.vector.ImageVector

/**
 * Navigation destinations for the app.
 * 
 * Used by both bottom navigation (phone) and sidebar navigation (tablet).
 * 
 * Requirements: 17.1
 */
enum class NavigationDestination(
    val route: String,
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val contentDescription: String
) {
    NOTEBOOKS(
        route = "notebooks",
        label = "Notebooks",
        selectedIcon = Icons.Filled.MenuBook,
        unselectedIcon = Icons.Outlined.MenuBook,
        contentDescription = "View notebooks"
    ),
    CANVAS(
        route = "canvas",
        label = "Canvas",
        selectedIcon = Icons.Filled.Draw,
        unselectedIcon = Icons.Outlined.Draw,
        contentDescription = "Open canvas"
    ),
    TASKS(
        route = "tasks",
        label = "Tasks",
        selectedIcon = Icons.Filled.CheckCircle,
        unselectedIcon = Icons.Outlined.CheckCircle,
        contentDescription = "View tasks"
    ),
    SETTINGS(
        route = "settings",
        label = "Settings",
        selectedIcon = Icons.Filled.Settings,
        unselectedIcon = Icons.Outlined.Settings,
        contentDescription = "Open settings"
    );
    
    companion object {
        /**
         * Get destination from route string.
         */
        fun fromRoute(route: String?): NavigationDestination? {
            return values().find { it.route == route }
        }
        
        /**
         * Main navigation items (shown in navigation rail/bottom bar).
         */
        val mainDestinations = listOf(NOTEBOOKS, CANVAS, TASKS, SETTINGS)
    }
}
