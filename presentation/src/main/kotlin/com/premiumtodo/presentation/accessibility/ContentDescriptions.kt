package com.premiumtodo.presentation.accessibility

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.semantics.testTag

/**
 * Content descriptions for screen reader support.
 * 
 * Provides semantic information for all UI elements to ensure
 * the app is accessible to users with visual impairments.
 * 
 * Requirement: 19.3 - THE Canvas_Manager SHALL provide content descriptions for screen readers
 */
object ContentDescriptions {
    
    // ============================================
    // Canvas and Drawing
    // ============================================
    
    const val CANVAS_DRAWING_AREA = "Drawing canvas. Double tap and hold to start drawing."
    const val CANVAS_EMPTY = "Empty canvas. Use the toolbar to select a brush and start drawing."
    const val CANVAS_WITH_CONTENT = "Canvas with handwritten content"
    
    fun canvasWithStrokes(strokeCount: Int): String {
        return "Canvas with $strokeCount strokes"
    }
    
    // ============================================
    // Toolbar
    // ============================================
    
    const val FLOATING_TOOLBAR = "Floating toolbar"
    const val TOOLBAR_COLLAPSED = "Toolbar collapsed. Tap to expand."
    const val TOOLBAR_EXPANDED = "Toolbar expanded"
    
    const val BRUSH_FOUNTAIN_PEN = "Fountain pen brush"
    const val BRUSH_PENCIL = "Pencil brush"
    const val BRUSH_MARKER = "Marker brush"
    const val BRUSH_HIGHLIGHTER = "Highlighter brush"
    
    fun brushSelected(brushName: String): String {
        return "$brushName selected"
    }
    
    const val COLOR_PICKER = "Color picker"
    fun colorSelected(colorName: String): String {
        return "Color $colorName selected"
    }
    
    const val UNDO_BUTTON = "Undo last stroke"
    const val REDO_BUTTON = "Redo stroke"
    const val UNDO_DISABLED = "Undo unavailable. No actions to undo."
    const val REDO_DISABLED = "Redo unavailable. No actions to redo."
    
    // ============================================
    // Tasks
    // ============================================
    
    const val TASK_LIST = "Task list"
    const val TASK_LIST_EMPTY = "No tasks. Draw a checkbox to create a task."
    
    fun taskItem(description: String, isCompleted: Boolean, isImportant: Boolean): String {
        val status = if (isCompleted) "Completed" else "Pending"
        val importance = if (isImportant) ", Important" else ""
        return "Task: $description. $status$importance"
    }
    
    fun taskCheckbox(isChecked: Boolean): String {
        return if (isChecked) "Checkbox checked" else "Checkbox unchecked"
    }
    
    const val TASK_COMPLETE_ACTION = "Double tap to complete task"
    const val TASK_UNCOMPLETE_ACTION = "Double tap to mark task as pending"
    const val TASK_DELETE_ACTION = "Swipe to delete task"
    const val TASK_IMPORTANT_ACTION = "Double tap to mark as important"
    
    // ============================================
    // Notebooks
    // ============================================
    
    const val NOTEBOOK_LIST = "Notebook list"
    const val NOTEBOOK_LIST_EMPTY = "No notebooks. Tap add button to create one."
    
    fun notebookItem(name: String, pageCount: Int): String {
        return "Notebook: $name. $pageCount pages"
    }
    
    const val CREATE_NOTEBOOK_BUTTON = "Create new notebook"
    const val DELETE_NOTEBOOK_ACTION = "Swipe to delete notebook"
    
    // ============================================
    // Pages
    // ============================================
    
    const val PAGE_GRID = "Page thumbnails"
    
    fun pageItem(pageNumber: Int, hasContent: Boolean): String {
        val content = if (hasContent) "with content" else "empty"
        return "Page $pageNumber, $content"
    }
    
    const val CREATE_PAGE_BUTTON = "Create new page"
    const val PAGE_NAVIGATION = "Page navigation"
    
    // ============================================
    // Settings
    // ============================================
    
    const val SETTINGS_SCREEN = "Settings"
    const val RECOGNITION_SETTINGS = "Symbol recognition settings"
    
    const val MASTER_TOGGLE = "Master recognition toggle"
    fun masterToggleState(enabled: Boolean): String {
        return if (enabled) "Recognition enabled" else "Recognition disabled"
    }
    
    fun symbolToggle(symbolName: String, enabled: Boolean): String {
        val state = if (enabled) "enabled" else "disabled"
        return "$symbolName recognition $state"
    }
    
    const val SENSITIVITY_SLIDER = "Recognition sensitivity"
    fun sensitivityValue(value: Float): String {
        val level = when {
            value < 0.33f -> "strict"
            value < 0.66f -> "normal"
            else -> "loose"
        }
        return "Sensitivity: $level"
    }
    
    const val TEST_AREA = "Symbol recognition test area. Draw symbols here to test recognition."
    
    // ============================================
    // Navigation
    // ============================================
    
    const val SIDEBAR_NAVIGATION = "Sidebar navigation"
    const val BOTTOM_NAVIGATION = "Bottom navigation"
    
    const val NAV_CANVAS = "Canvas"
    const val NAV_TASKS = "Tasks"
    const val NAV_NOTEBOOKS = "Notebooks"
    const val NAV_SETTINGS = "Settings"
    
    // ============================================
    // Dialogs
    // ============================================
    
    const val DIALOG_CONFIRM = "Confirm"
    const val DIALOG_CANCEL = "Cancel"
    const val DIALOG_DELETE_CONFIRMATION = "Delete confirmation dialog"
    
    // ============================================
    // Export
    // ============================================
    
    const val EXPORT_BUTTON = "Export page"
    const val EXPORT_PDF = "Export as PDF"
    const val EXPORT_PNG = "Export as PNG"
}

/**
 * Modifier extensions for adding accessibility semantics.
 * 
 * Requirement: 19.3
 */

/**
 * Add content description for screen readers.
 */
fun Modifier.accessibilityDescription(description: String): Modifier {
    return this.semantics {
        contentDescription = description
    }
}

/**
 * Mark element as a heading for screen reader navigation.
 */
fun Modifier.accessibilityHeading(): Modifier {
    return this.semantics {
        heading()
    }
}

/**
 * Add state description for toggleable elements.
 */
fun Modifier.accessibilityState(state: String): Modifier {
    return this.semantics {
        stateDescription = state
    }
}

/**
 * Add role for interactive elements.
 */
fun Modifier.accessibilityRole(role: Role): Modifier {
    return this.semantics {
        this.role = role
    }
}

/**
 * Combine content description with role.
 */
fun Modifier.accessibilityButton(description: String): Modifier {
    return this.semantics {
        contentDescription = description
        role = Role.Button
    }
}

/**
 * Combine content description with checkbox role.
 */
fun Modifier.accessibilityCheckbox(description: String, checked: Boolean): Modifier {
    return this.semantics {
        contentDescription = description
        role = Role.Checkbox
        stateDescription = if (checked) "Checked" else "Unchecked"
    }
}

/**
 * Combine content description with switch role.
 */
fun Modifier.accessibilitySwitch(description: String, checked: Boolean): Modifier {
    return this.semantics {
        contentDescription = description
        role = Role.Switch
        stateDescription = if (checked) "On" else "Off"
    }
}

/**
 * Add test tag for UI testing.
 */
fun Modifier.accessibilityTestTag(tag: String): Modifier {
    return this.semantics {
        testTag = tag
    }
}

/**
 * Clear semantics and set custom description.
 * Useful for composite elements where child semantics should be merged.
 */
fun Modifier.accessibilityMerged(description: String): Modifier {
    return this.clearAndSetSemantics {
        contentDescription = description
    }
}
