package com.premiumtodo.presentation.tablet

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import com.premiumtodo.domain.canvas.CanvasManager
import com.premiumtodo.domain.model.Notebook
import com.premiumtodo.domain.model.Task
import com.premiumtodo.ink.brush.Brush
import com.premiumtodo.ink.recognizer.RecognitionSettings
import com.premiumtodo.presentation.canvas.CanvasScreen
import com.premiumtodo.presentation.notebook.NotebookListScreen
import com.premiumtodo.presentation.settings.SettingsScreen
import com.premiumtodo.presentation.tasklist.TaskFilter
import com.premiumtodo.presentation.tasklist.TaskListScreen

/**
 * Main app screen that provides adaptive layout for phone and tablet.
 * 
 * This is the root composable that:
 * - Detects window size class
 * - Provides appropriate navigation (bottom bar, rail, or sidebar)
 * - Manages split view on tablets
 * - Handles orientation changes with smooth animations
 * 
 * Requirements: 17.1, 17.2, 17.3
 * 
 * @param canvasManager Canvas manager for drawing
 * @param currentBrush Currently selected brush
 * @param notebooks List of notebooks
 * @param tasks List of tasks
 * @param recognitionSettings Current recognition settings
 * @param onNotebookClick Callback when notebook is clicked
 * @param onCreateNotebook Callback to create notebook
 * @param onRenameNotebook Callback to rename notebook
 * @param onDeleteNotebook Callback to delete notebook
 * @param onChangeNotebookColor Callback to change notebook color
 * @param onTaskClick Callback when task is clicked
 * @param onTaskComplete Callback to complete task
 * @param onTaskDelete Callback to delete task
 * @param onTaskToggleImportant Callback to toggle task importance
 * @param onSettingsChanged Callback when settings change
 * @param modifier Modifier for the composable
 */
@Composable
fun MainAppScreen(
    canvasManager: CanvasManager,
    currentBrush: Brush?,
    notebooks: List<Notebook>,
    tasks: List<Task>,
    recognitionSettings: RecognitionSettings,
    onNotebookClick: (Notebook) -> Unit,
    onCreateNotebook: (name: String, color: Int) -> Unit,
    onRenameNotebook: (notebookId: String, newName: String) -> Unit,
    onDeleteNotebook: (notebookId: String) -> Unit,
    onChangeNotebookColor: (notebookId: String, newColor: Int) -> Unit,
    onTaskClick: (Task) -> Unit,
    onTaskComplete: (Task) -> Unit,
    onTaskDelete: (Task) -> Unit,
    onTaskToggleImportant: (Task) -> Unit,
    onSettingsChanged: (RecognitionSettings) -> Unit,
    modifier: Modifier = Modifier
) {
    // Detect window size class
    val windowSizeClass = rememberWindowSizeClass()
    
    // Navigation state
    var selectedDestination by remember { mutableStateOf(NavigationDestination.CANVAS) }
    
    // Task filter state
    var taskFilter by remember { mutableStateOf(TaskFilter.ALL) }
    
    AdaptiveLayout(
        windowSizeClass = windowSizeClass,
        selectedDestination = selectedDestination,
        onDestinationSelected = { selectedDestination = it },
        notebooksContent = {
            NotebookListScreen(
                notebooks = notebooks,
                onNotebookClick = onNotebookClick,
                onCreateNotebook = onCreateNotebook,
                onRenameNotebook = onRenameNotebook,
                onDeleteNotebook = onDeleteNotebook,
                onChangeColor = onChangeNotebookColor
            )
        },
        canvasContent = {
            CanvasScreen(
                canvasManager = canvasManager,
                currentBrush = currentBrush,
                isDrawingMode = true
            )
        },
        tasksContent = {
            TaskListScreen(
                tasks = tasks,
                selectedFilter = taskFilter,
                onFilterSelected = { taskFilter = it },
                onTaskClick = onTaskClick,
                onTaskComplete = onTaskComplete,
                onTaskDelete = onTaskDelete,
                onTaskToggleImportant = onTaskToggleImportant
            )
        },
        settingsContent = {
            SettingsScreen(
                settings = recognitionSettings,
                onSettingsChanged = onSettingsChanged,
                onBackClick = { selectedDestination = NavigationDestination.CANVAS }
            )
        },
        modifier = modifier
    )
}

/**
 * Preview-friendly version of MainAppScreen for testing layouts.
 */
@Composable
fun MainAppScreenPreview(
    windowSizeClass: WindowSizeClass,
    modifier: Modifier = Modifier
) {
    var selectedDestination by remember { mutableStateOf(NavigationDestination.CANVAS) }
    
    AdaptiveLayout(
        windowSizeClass = windowSizeClass,
        selectedDestination = selectedDestination,
        onDestinationSelected = { selectedDestination = it },
        notebooksContent = {
            Box(modifier = Modifier.fillMaxSize()) {
                Text("Notebooks Content")
            }
        },
        canvasContent = {
            Box(modifier = Modifier.fillMaxSize()) {
                Text("Canvas Content")
            }
        },
        tasksContent = {
            Box(modifier = Modifier.fillMaxSize()) {
                Text("Tasks Content")
            }
        },
        settingsContent = {
            Box(modifier = Modifier.fillMaxSize()) {
                Text("Settings Content")
            }
        },
        modifier = modifier
    )
}
