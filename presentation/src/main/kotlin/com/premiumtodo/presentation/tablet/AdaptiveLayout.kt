package com.premiumtodo.presentation.tablet

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

/**
 * Adaptive layout that switches between phone and tablet layouts.
 * 
 * Features:
 * - Automatic layout switching based on window size
 * - Sidebar navigation for tablets (Requirements: 17.1)
 * - Split view for expanded tablets (Requirements: 17.2)
 * - Smooth animated transitions (Requirements: 17.3)
 * 
 * @param windowSizeClass Current window size class
 * @param selectedDestination Currently selected navigation destination
 * @param onDestinationSelected Callback when navigation destination changes
 * @param notebooksContent Content for notebooks screen
 * @param canvasContent Content for canvas screen
 * @param tasksContent Content for tasks screen
 * @param settingsContent Content for settings screen
 * @param modifier Modifier for the composable
 */
@Composable
fun AdaptiveLayout(
    windowSizeClass: WindowSizeClass,
    selectedDestination: NavigationDestination,
    onDestinationSelected: (NavigationDestination) -> Unit,
    notebooksContent: @Composable () -> Unit,
    canvasContent: @Composable () -> Unit,
    tasksContent: @Composable () -> Unit,
    settingsContent: @Composable () -> Unit,
    modifier: Modifier = Modifier
) {
    when {
        windowSizeClass.isExpanded -> {
            // Expanded layout: Sidebar + Split view
            ExpandedLayout(
                selectedDestination = selectedDestination,
                onDestinationSelected = onDestinationSelected,
                notebooksContent = notebooksContent,
                canvasContent = canvasContent,
                tasksContent = tasksContent,
                settingsContent = settingsContent,
                modifier = modifier
            )
        }
        windowSizeClass.isTablet -> {
            // Medium layout: Navigation rail + content
            MediumLayout(
                selectedDestination = selectedDestination,
                onDestinationSelected = onDestinationSelected,
                notebooksContent = notebooksContent,
                canvasContent = canvasContent,
                tasksContent = tasksContent,
                settingsContent = settingsContent,
                modifier = modifier
            )
        }
        else -> {
            // Compact layout: Bottom navigation + content
            CompactLayout(
                selectedDestination = selectedDestination,
                onDestinationSelected = onDestinationSelected,
                notebooksContent = notebooksContent,
                canvasContent = canvasContent,
                tasksContent = tasksContent,
                settingsContent = settingsContent,
                modifier = modifier
            )
        }
    }
}

/**
 * Expanded layout for large tablets with sidebar and split view.
 * 
 * Requirements: 17.1, 17.2
 */
@Composable
private fun ExpandedLayout(
    selectedDestination: NavigationDestination,
    onDestinationSelected: (NavigationDestination) -> Unit,
    notebooksContent: @Composable () -> Unit,
    canvasContent: @Composable () -> Unit,
    tasksContent: @Composable () -> Unit,
    settingsContent: @Composable () -> Unit,
    modifier: Modifier = Modifier
) {
    var isSidebarExpanded by remember { mutableStateOf(true) }
    var splitRatio by remember { mutableStateOf(0.35f) }
    
    Row(modifier = modifier.fillMaxSize()) {
        // Sidebar navigation
        SidebarNavigation(
            selectedDestination = selectedDestination,
            onDestinationSelected = onDestinationSelected,
            isExpanded = isSidebarExpanded,
            onExpandedChange = { isSidebarExpanded = it }
        )
        
        // Main content area
        Box(modifier = Modifier.weight(1f)) {
            when (selectedDestination) {
                NavigationDestination.NOTEBOOKS -> {
                    notebooksContent()
                }
                NavigationDestination.CANVAS -> {
                    // Canvas with optional task list split view
                    SplitView(
                        leftPane = { tasksContent() },
                        rightPane = { canvasContent() },
                        splitRatio = splitRatio,
                        onSplitRatioChange = { splitRatio = it },
                        showLeftPane = true
                    )
                }
                NavigationDestination.TASKS -> {
                    // Tasks with canvas preview split view
                    SplitView(
                        leftPane = { tasksContent() },
                        rightPane = { canvasContent() },
                        splitRatio = splitRatio,
                        onSplitRatioChange = { splitRatio = it },
                        showLeftPane = true
                    )
                }
                NavigationDestination.SETTINGS -> {
                    settingsContent()
                }
            }
        }
    }
}

/**
 * Medium layout for tablets with navigation rail.
 * 
 * Requirements: 17.1
 */
@Composable
private fun MediumLayout(
    selectedDestination: NavigationDestination,
    onDestinationSelected: (NavigationDestination) -> Unit,
    notebooksContent: @Composable () -> Unit,
    canvasContent: @Composable () -> Unit,
    tasksContent: @Composable () -> Unit,
    settingsContent: @Composable () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(modifier = modifier.fillMaxSize()) {
        // Navigation rail
        TabletNavigationRail(
            selectedDestination = selectedDestination,
            onDestinationSelected = onDestinationSelected
        )
        
        // Main content with animated transitions
        Box(modifier = Modifier.weight(1f)) {
            AnimatedContent(
                targetState = selectedDestination,
                transitionSpec = {
                    fadeIn(animationSpec = tween(300)) togetherWith
                    fadeOut(animationSpec = tween(300))
                },
                label = "medium_content_transition"
            ) { destination ->
                when (destination) {
                    NavigationDestination.NOTEBOOKS -> notebooksContent()
                    NavigationDestination.CANVAS -> canvasContent()
                    NavigationDestination.TASKS -> tasksContent()
                    NavigationDestination.SETTINGS -> settingsContent()
                }
            }
        }
    }
}

/**
 * Compact layout for phones with bottom navigation.
 */
@Composable
private fun CompactLayout(
    selectedDestination: NavigationDestination,
    onDestinationSelected: (NavigationDestination) -> Unit,
    notebooksContent: @Composable () -> Unit,
    canvasContent: @Composable () -> Unit,
    tasksContent: @Composable () -> Unit,
    settingsContent: @Composable () -> Unit,
    modifier: Modifier = Modifier
) {
    Scaffold(
        bottomBar = {
            NavigationBar {
                NavigationDestination.mainDestinations.forEach { destination ->
                    val isSelected = destination == selectedDestination
                    
                    NavigationBarItem(
                        selected = isSelected,
                        onClick = { onDestinationSelected(destination) },
                        icon = {
                            Icon(
                                imageVector = if (isSelected) {
                                    destination.selectedIcon
                                } else {
                                    destination.unselectedIcon
                                },
                                contentDescription = destination.contentDescription
                            )
                        },
                        label = { Text(destination.label) }
                    )
                }
            }
        },
        modifier = modifier
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            AnimatedContent(
                targetState = selectedDestination,
                transitionSpec = {
                    fadeIn(animationSpec = tween(300)) togetherWith
                    fadeOut(animationSpec = tween(300))
                },
                label = "compact_content_transition"
            ) { destination ->
                when (destination) {
                    NavigationDestination.NOTEBOOKS -> notebooksContent()
                    NavigationDestination.CANVAS -> canvasContent()
                    NavigationDestination.TASKS -> tasksContent()
                    NavigationDestination.SETTINGS -> settingsContent()
                }
            }
        }
    }
}
