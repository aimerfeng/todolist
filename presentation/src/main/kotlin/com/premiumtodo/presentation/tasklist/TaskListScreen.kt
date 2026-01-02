package com.premiumtodo.presentation.tasklist

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.premiumtodo.domain.model.Task
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import kotlin.math.roundToInt

/**
 * Task filter options for the task list.
 */
enum class TaskFilter {
    ALL,
    ACTIVE,
    COMPLETED,
    IMPORTANT,
    TODAY,
    TOMORROW
}

/**
 * Task list screen showing all handwritten tasks.
 * 
 * Features:
 * - Task preview thumbnails showing handwritten content
 * - Filtering by completion status, importance, and due date
 * - Swipe gestures for quick complete and delete actions
 * - Staggered spring animation for list transitions
 * 
 * Requirements: 14.1, 14.2, 14.3, 14.5
 * 
 * @param tasks List of tasks to display
 * @param selectedFilter Current filter selection
 * @param onFilterSelected Callback when filter is changed
 * @param onTaskClick Callback when a task is tapped (navigate to canvas location)
 * @param onTaskComplete Callback to complete a task
 * @param onTaskDelete Callback to delete a task
 * @param onTaskToggleImportant Callback to toggle task importance
 * @param getThumbnailPath Function to get thumbnail path for a task
 * @param modifier Modifier for the composable
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TaskListScreen(
    tasks: List<Task>,
    selectedFilter: TaskFilter,
    onFilterSelected: (TaskFilter) -> Unit,
    onTaskClick: (Task) -> Unit,
    onTaskComplete: (Task) -> Unit,
    onTaskDelete: (Task) -> Unit,
    onTaskToggleImportant: (Task) -> Unit,
    getThumbnailPath: (String) -> String? = { null },
    modifier: Modifier = Modifier
) {
    val filteredTasks = remember(tasks, selectedFilter) {
        filterTasks(tasks, selectedFilter)
    }
    
    Column(modifier = modifier.fillMaxSize()) {
        // Filter chips
        TaskFilterChips(
            selectedFilter = selectedFilter,
            onFilterSelected = onFilterSelected,
            taskCounts = calculateTaskCounts(tasks)
        )
        
        // Task list with staggered animation
        if (filteredTasks.isEmpty()) {
            EmptyTasksPlaceholder(selectedFilter)
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(
                    items = filteredTasks,
                    key = { it.id }
                ) { task ->
                    // Staggered animation for each item
                    val index = filteredTasks.indexOf(task)
                    val animatedOffset by animateFloatAsState(
                        targetValue = 0f,
                        animationSpec = spring(
                            dampingRatio = Spring.DampingRatioMediumBouncy,
                            stiffness = Spring.StiffnessLow,
                            visibilityThreshold = 0.1f
                        ),
                        label = "item_offset_$index"
                    )
                    
                    SwipeableTaskItem(
                        task = task,
                        thumbnailPath = getThumbnailPath(task.pageId),
                        onClick = { onTaskClick(task) },
                        onComplete = { onTaskComplete(task) },
                        onDelete = { onTaskDelete(task) },
                        onToggleImportant = { onTaskToggleImportant(task) },
                        modifier = Modifier.animateItem()
                    )
                }
            }
        }
    }
}

/**
 * Filter chips row for task filtering.
 */
@Composable
private fun TaskFilterChips(
    selectedFilter: TaskFilter,
    onFilterSelected: (TaskFilter) -> Unit,
    taskCounts: Map<TaskFilter, Int>
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        TaskFilter.values().forEach { filter ->
            val count = taskCounts[filter] ?: 0
            FilterChip(
                selected = filter == selectedFilter,
                onClick = { onFilterSelected(filter) },
                label = {
                    Text(
                        text = "${getFilterLabel(filter)} ($count)",
                        style = MaterialTheme.typography.labelMedium
                    )
                },
                leadingIcon = if (filter == selectedFilter) {
                    {
                        Icon(
                            imageVector = Icons.Default.Check,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                } else null
            )
        }
    }
}

/**
 * Swipeable task item with complete and delete actions.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun SwipeableTaskItem(
    task: Task,
    thumbnailPath: String?,
    onClick: () -> Unit,
    onComplete: () -> Unit,
    onDelete: () -> Unit,
    onToggleImportant: () -> Unit,
    modifier: Modifier = Modifier
) {
    val dismissState = rememberSwipeToDismissBoxState(
        confirmValueChange = { dismissValue ->
            when (dismissValue) {
                SwipeToDismissBoxValue.StartToEnd -> {
                    onComplete()
                    false // Don't dismiss, just trigger action
                }
                SwipeToDismissBoxValue.EndToStart -> {
                    onDelete()
                    true // Dismiss on delete
                }
                SwipeToDismissBoxValue.Settled -> false
            }
        }
    )
    
    SwipeToDismissBox(
        state = dismissState,
        backgroundContent = {
            SwipeBackground(dismissState)
        },
        modifier = modifier
    ) {
        TaskItemCard(
            task = task,
            thumbnailPath = thumbnailPath,
            onClick = onClick,
            onToggleImportant = onToggleImportant
        )
    }
}

/**
 * Background content for swipe actions.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun SwipeBackground(dismissState: SwipeToDismissBoxState) {
    val direction = dismissState.dismissDirection
    val color by animateColorAsState(
        targetValue = when (direction) {
            SwipeToDismissBoxValue.StartToEnd -> Color(0xFF4CAF50) // Green for complete
            SwipeToDismissBoxValue.EndToStart -> Color(0xFFF44336) // Red for delete
            else -> Color.Transparent
        },
        label = "swipe_color"
    )
    
    val icon = when (direction) {
        SwipeToDismissBoxValue.StartToEnd -> Icons.Default.Check
        SwipeToDismissBoxValue.EndToStart -> Icons.Default.Delete
        else -> null
    }
    
    val alignment = when (direction) {
        SwipeToDismissBoxValue.StartToEnd -> Alignment.CenterStart
        SwipeToDismissBoxValue.EndToStart -> Alignment.CenterEnd
        else -> Alignment.Center
    }
    
    Box(
        modifier = Modifier
            .fillMaxSize()
            .clip(RoundedCornerShape(12.dp))
            .background(color)
            .padding(horizontal = 20.dp),
        contentAlignment = alignment
    ) {
        icon?.let {
            Icon(
                imageVector = it,
                contentDescription = null,
                tint = Color.White,
                modifier = Modifier.size(24.dp)
            )
        }
    }
}

/**
 * Task item card with thumbnail preview.
 */
@Composable
private fun TaskItemCard(
    task: Task,
    thumbnailPath: String?,
    onClick: () -> Unit,
    onToggleImportant: () -> Unit
) {
    val completedAlpha = if (task.isCompleted) 0.6f else 1f
    
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .alpha(completedAlpha)
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (task.isImportant) {
                MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.3f)
            } else {
                MaterialTheme.colorScheme.surface
            }
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Thumbnail preview
            TaskThumbnail(
                thumbnailPath = thumbnailPath,
                isCompleted = task.isCompleted
            )
            
            // Task info
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                // Task ID as placeholder for description
                // In real app, this would show OCR-recognized text
                Text(
                    text = "Task ${task.id.take(8)}...",
                    style = MaterialTheme.typography.bodyLarge,
                    textDecoration = if (task.isCompleted) TextDecoration.LineThrough else null,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                
                // Due date and status
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    task.dueDate?.let { dueDate ->
                        DueDateChip(dueDate = dueDate)
                    }
                    
                    if (task.isCompleted) {
                        AssistChip(
                            onClick = {},
                            label = { Text("Completed") },
                            leadingIcon = {
                                Icon(
                                    imageVector = Icons.Default.CheckCircle,
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp)
                                )
                            },
                            modifier = Modifier.height(24.dp)
                        )
                    }
                }
            }
            
            // Important toggle
            IconButton(onClick = onToggleImportant) {
                Icon(
                    imageVector = if (task.isImportant) Icons.Default.Star else Icons.Default.StarBorder,
                    contentDescription = if (task.isImportant) "Remove importance" else "Mark important",
                    tint = if (task.isImportant) Color(0xFFFFB300) else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f)
                )
            }
        }
    }
}

/**
 * Task thumbnail preview showing handwritten content.
 */
@Composable
private fun TaskThumbnail(
    thumbnailPath: String?,
    isCompleted: Boolean
) {
    Box(
        modifier = Modifier
            .size(60.dp)
            .clip(RoundedCornerShape(8.dp))
            .background(MaterialTheme.colorScheme.surfaceVariant),
        contentAlignment = Alignment.Center
    ) {
        if (thumbnailPath != null) {
            AsyncImage(
                model = thumbnailPath,
                contentDescription = "Task preview",
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
        } else {
            // Placeholder when no thumbnail
            Icon(
                imageVector = Icons.Default.Notes,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f),
                modifier = Modifier.size(24.dp)
            )
        }
        
        // Completed overlay
        if (isCompleted) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.3f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Check,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(24.dp)
                )
            }
        }
    }
}

/**
 * Due date chip with color coding.
 */
@Composable
private fun DueDateChip(dueDate: LocalDate) {
    val today = LocalDate.now()
    val isOverdue = dueDate.isBefore(today)
    val isToday = dueDate.isEqual(today)
    val isTomorrow = dueDate.isEqual(today.plusDays(1))
    
    val (backgroundColor, textColor) = when {
        isOverdue -> Color(0xFFFFEBEE) to Color(0xFFD32F2F)
        isToday -> Color(0xFFFFF3E0) to Color(0xFFFF8F00)
        isTomorrow -> Color(0xFFE3F2FD) to Color(0xFF1976D2)
        else -> MaterialTheme.colorScheme.surfaceVariant to MaterialTheme.colorScheme.onSurfaceVariant
    }
    
    val dateText = when {
        isToday -> "Today"
        isTomorrow -> "Tomorrow"
        isOverdue -> "Overdue"
        else -> dueDate.format(DateTimeFormatter.ofPattern("MMM d"))
    }
    
    Surface(
        shape = RoundedCornerShape(4.dp),
        color = backgroundColor,
        modifier = Modifier.height(20.dp)
    ) {
        Text(
            text = dateText,
            style = MaterialTheme.typography.labelSmall,
            color = textColor,
            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
        )
    }
}

/**
 * Empty state placeholder.
 */
@Composable
private fun EmptyTasksPlaceholder(filter: TaskFilter) {
    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Icon(
                imageVector = Icons.Default.CheckCircleOutline,
                contentDescription = null,
                modifier = Modifier.size(64.dp),
                tint = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.3f)
            )
            Text(
                text = getEmptyMessage(filter),
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f)
            )
        }
    }
}

/**
 * Filter tasks based on selected filter.
 */
private fun filterTasks(tasks: List<Task>, filter: TaskFilter): List<Task> {
    val today = LocalDate.now()
    return when (filter) {
        TaskFilter.ALL -> tasks
        TaskFilter.ACTIVE -> tasks.filter { !it.isCompleted }
        TaskFilter.COMPLETED -> tasks.filter { it.isCompleted }
        TaskFilter.IMPORTANT -> tasks.filter { it.isImportant }
        TaskFilter.TODAY -> tasks.filter { it.dueDate == today }
        TaskFilter.TOMORROW -> tasks.filter { it.dueDate == today.plusDays(1) }
    }
}

/**
 * Calculate task counts for each filter.
 */
private fun calculateTaskCounts(tasks: List<Task>): Map<TaskFilter, Int> {
    val today = LocalDate.now()
    return mapOf(
        TaskFilter.ALL to tasks.size,
        TaskFilter.ACTIVE to tasks.count { !it.isCompleted },
        TaskFilter.COMPLETED to tasks.count { it.isCompleted },
        TaskFilter.IMPORTANT to tasks.count { it.isImportant },
        TaskFilter.TODAY to tasks.count { it.dueDate == today },
        TaskFilter.TOMORROW to tasks.count { it.dueDate == today.plusDays(1) }
    )
}

/**
 * Get display label for filter.
 */
private fun getFilterLabel(filter: TaskFilter): String {
    return when (filter) {
        TaskFilter.ALL -> "All"
        TaskFilter.ACTIVE -> "Active"
        TaskFilter.COMPLETED -> "Done"
        TaskFilter.IMPORTANT -> "Important"
        TaskFilter.TODAY -> "Today"
        TaskFilter.TOMORROW -> "Tomorrow"
    }
}

/**
 * Get empty state message for filter.
 */
private fun getEmptyMessage(filter: TaskFilter): String {
    return when (filter) {
        TaskFilter.ALL -> "No tasks yet. Draw a checkbox to create one!"
        TaskFilter.ACTIVE -> "All tasks completed!"
        TaskFilter.COMPLETED -> "No completed tasks"
        TaskFilter.IMPORTANT -> "No important tasks"
        TaskFilter.TODAY -> "No tasks due today"
        TaskFilter.TOMORROW -> "No tasks due tomorrow"
    }
}
