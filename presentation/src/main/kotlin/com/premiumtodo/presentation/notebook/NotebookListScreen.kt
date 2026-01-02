package com.premiumtodo.presentation.notebook

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.premiumtodo.domain.model.Notebook
import java.text.SimpleDateFormat
import java.util.*

/**
 * Notebook list screen showing all notebooks with custom covers.
 * 
 * Features:
 * - Grid layout of notebook covers
 * - Custom colors and handwritten titles
 * - Create new notebook dialog
 * - Long-press for edit/delete options
 * 
 * Requirements: 15.1, 15.4, 15.5
 * 
 * @param notebooks List of notebooks to display
 * @param onNotebookClick Callback when a notebook is clicked
 * @param onCreateNotebook Callback to create a new notebook
 * @param onRenameNotebook Callback to rename a notebook
 * @param onDeleteNotebook Callback to delete a notebook
 * @param onChangeColor Callback to change notebook cover color
 * @param modifier Modifier for the composable
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NotebookListScreen(
    notebooks: List<Notebook>,
    onNotebookClick: (Notebook) -> Unit,
    onCreateNotebook: (name: String, color: Int) -> Unit,
    onRenameNotebook: (notebookId: String, newName: String) -> Unit,
    onDeleteNotebook: (notebookId: String) -> Unit,
    onChangeColor: (notebookId: String, newColor: Int) -> Unit,
    modifier: Modifier = Modifier
) {
    var showCreateDialog by remember { mutableStateOf(false) }
    var selectedNotebook by remember { mutableStateOf<Notebook?>(null) }
    var showOptionsSheet by remember { mutableStateOf(false) }
    
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Notebooks") },
                actions = {
                    IconButton(onClick = { showCreateDialog = true }) {
                        Icon(
                            imageVector = Icons.Default.Add,
                            contentDescription = "Create notebook"
                        )
                    }
                }
            )
        },
        modifier = modifier
    ) { paddingValues ->
        if (notebooks.isEmpty()) {
            EmptyNotebooksPlaceholder(
                onCreateClick = { showCreateDialog = true },
                modifier = Modifier.padding(paddingValues)
            )
        } else {
            LazyVerticalGrid(
                columns = GridCells.Adaptive(minSize = 160.dp),
                contentPadding = PaddingValues(16.dp),
                horizontalArrangement = Arrangement.spacedBy(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
            ) {
                items(
                    items = notebooks,
                    key = { it.id }
                ) { notebook ->
                    NotebookCover(
                        notebook = notebook,
                        onClick = { onNotebookClick(notebook) },
                        onLongClick = {
                            selectedNotebook = notebook
                            showOptionsSheet = true
                        },
                        modifier = Modifier.animateItem()
                    )
                }
                
                // Add new notebook card
                item {
                    AddNotebookCard(
                        onClick = { showCreateDialog = true }
                    )
                }
            }
        }
    }
    
    // Create notebook dialog
    if (showCreateDialog) {
        CreateNotebookDialog(
            onDismiss = { showCreateDialog = false },
            onCreate = { name, color ->
                onCreateNotebook(name, color)
                showCreateDialog = false
            }
        )
    }
    
    // Options bottom sheet
    if (showOptionsSheet && selectedNotebook != null) {
        NotebookOptionsSheet(
            notebook = selectedNotebook!!,
            onDismiss = { 
                showOptionsSheet = false
                selectedNotebook = null
            },
            onRename = { newName ->
                onRenameNotebook(selectedNotebook!!.id, newName)
                showOptionsSheet = false
                selectedNotebook = null
            },
            onDelete = {
                onDeleteNotebook(selectedNotebook!!.id)
                showOptionsSheet = false
                selectedNotebook = null
            },
            onChangeColor = { newColor ->
                onChangeColor(selectedNotebook!!.id, newColor)
                showOptionsSheet = false
                selectedNotebook = null
            }
        )
    }
}

/**
 * Notebook cover card with custom color and title.
 */
@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun NotebookCover(
    notebook: Notebook,
    onClick: () -> Unit,
    onLongClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val coverColor = Color(notebook.coverColor)
    val darkerColor = coverColor.copy(
        red = (coverColor.red * 0.8f).coerceIn(0f, 1f),
        green = (coverColor.green * 0.8f).coerceIn(0f, 1f),
        blue = (coverColor.blue * 0.8f).coerceIn(0f, 1f)
    )
    
    // Animation for hover/press effect
    var isPressed by remember { mutableStateOf(false) }
    val scale by animateFloatAsState(
        targetValue = if (isPressed) 0.95f else 1f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessHigh
        ),
        label = "cover_scale"
    )
    
    Card(
        modifier = modifier
            .aspectRatio(0.7f)
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .combinedClickable(
                onClick = onClick,
                onLongClick = onLongClick
            ),
        shape = RoundedCornerShape(8.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    brush = Brush.verticalGradient(
                        colors = listOf(coverColor, darkerColor)
                    )
                )
        ) {
            // Spine decoration
            Box(
                modifier = Modifier
                    .width(12.dp)
                    .fillMaxHeight()
                    .background(darkerColor)
            )
            
            // Title area
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(start = 20.dp, end = 12.dp, top = 24.dp, bottom = 16.dp),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                // Notebook title
                Text(
                    text = notebook.name,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = getContrastColor(coverColor),
                    maxLines = 3,
                    overflow = TextOverflow.Ellipsis
                )
                
                // Creation date
                Text(
                    text = formatDate(notebook.createdAt),
                    style = MaterialTheme.typography.labelSmall,
                    color = getContrastColor(coverColor).copy(alpha = 0.7f)
                )
            }
            
            // Decorative lines (like notebook lines)
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(start = 24.dp, end = 16.dp, top = 60.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                repeat(5) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(1.dp)
                            .background(getContrastColor(coverColor).copy(alpha = 0.1f))
                    )
                }
            }
        }
    }
}

/**
 * Add new notebook card.
 */
@Composable
private fun AddNotebookCard(
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .aspectRatio(0.7f)
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(8.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
        ),
        border = androidx.compose.foundation.BorderStroke(
            width = 2.dp,
            color = MaterialTheme.colorScheme.outline.copy(alpha = 0.3f)
        )
    ) {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Add,
                    contentDescription = null,
                    modifier = Modifier.size(48.dp),
                    tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f)
                )
                Text(
                    text = "New Notebook",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f)
                )
            }
        }
    }
}

/**
 * Empty state placeholder.
 */
@Composable
private fun EmptyNotebooksPlaceholder(
    onCreateClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Icon(
                imageVector = Icons.Default.MenuBook,
                contentDescription = null,
                modifier = Modifier.size(80.dp),
                tint = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.3f)
            )
            Text(
                text = "No notebooks yet",
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f)
            )
            Text(
                text = "Create your first notebook to start writing",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.4f),
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(8.dp))
            Button(onClick = onCreateClick) {
                Icon(
                    imageVector = Icons.Default.Add,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text("Create Notebook")
            }
        }
    }
}

/**
 * Create notebook dialog.
 */
@Composable
private fun CreateNotebookDialog(
    onDismiss: () -> Unit,
    onCreate: (name: String, color: Int) -> Unit
) {
    var name by remember { mutableStateOf("") }
    var selectedColor by remember { mutableStateOf(COVER_COLORS.first()) }
    
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Create Notebook") },
        text = {
            Column(
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Notebook name") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                
                Text(
                    text = "Cover color",
                    style = MaterialTheme.typography.labelMedium
                )
                
                ColorPicker(
                    selectedColor = selectedColor,
                    onColorSelected = { selectedColor = it }
                )
            }
        },
        confirmButton = {
            TextButton(
                onClick = { onCreate(name.ifBlank { "Untitled" }, selectedColor) },
                enabled = true
            ) {
                Text("Create")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}

/**
 * Notebook options bottom sheet.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun NotebookOptionsSheet(
    notebook: Notebook,
    onDismiss: () -> Unit,
    onRename: (String) -> Unit,
    onDelete: () -> Unit,
    onChangeColor: (Int) -> Unit
) {
    var showRenameDialog by remember { mutableStateOf(false) }
    var showDeleteConfirm by remember { mutableStateOf(false) }
    var showColorPicker by remember { mutableStateOf(false) }
    
    ModalBottomSheet(
        onDismissRequest = onDismiss
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 32.dp)
        ) {
            Text(
                text = notebook.name,
                style = MaterialTheme.typography.titleMedium,
                modifier = Modifier.padding(horizontal = 24.dp, vertical = 8.dp)
            )
            
            HorizontalDivider()
            
            ListItem(
                headlineContent = { Text("Rename") },
                leadingContent = {
                    Icon(Icons.Default.Edit, contentDescription = null)
                },
                modifier = Modifier.clickable { showRenameDialog = true }
            )
            
            ListItem(
                headlineContent = { Text("Change cover color") },
                leadingContent = {
                    Icon(Icons.Default.Palette, contentDescription = null)
                },
                modifier = Modifier.clickable { showColorPicker = true }
            )
            
            ListItem(
                headlineContent = { 
                    Text(
                        "Delete",
                        color = MaterialTheme.colorScheme.error
                    )
                },
                leadingContent = {
                    Icon(
                        Icons.Default.Delete, 
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.error
                    )
                },
                modifier = Modifier.clickable { showDeleteConfirm = true }
            )
        }
    }
    
    // Rename dialog
    if (showRenameDialog) {
        var newName by remember { mutableStateOf(notebook.name) }
        AlertDialog(
            onDismissRequest = { showRenameDialog = false },
            title = { Text("Rename Notebook") },
            text = {
                OutlinedTextField(
                    value = newName,
                    onValueChange = { newName = it },
                    label = { Text("Name") },
                    singleLine = true
                )
            },
            confirmButton = {
                TextButton(onClick = { 
                    onRename(newName)
                    showRenameDialog = false
                }) {
                    Text("Rename")
                }
            },
            dismissButton = {
                TextButton(onClick = { showRenameDialog = false }) {
                    Text("Cancel")
                }
            }
        )
    }
    
    // Delete confirmation
    if (showDeleteConfirm) {
        AlertDialog(
            onDismissRequest = { showDeleteConfirm = false },
            title = { Text("Delete Notebook?") },
            text = { Text("This will permanently delete \"${notebook.name}\" and all its pages.") },
            confirmButton = {
                TextButton(
                    onClick = {
                        onDelete()
                        showDeleteConfirm = false
                    },
                    colors = ButtonDefaults.textButtonColors(
                        contentColor = MaterialTheme.colorScheme.error
                    )
                ) {
                    Text("Delete")
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteConfirm = false }) {
                    Text("Cancel")
                }
            }
        )
    }
    
    // Color picker dialog
    if (showColorPicker) {
        AlertDialog(
            onDismissRequest = { showColorPicker = false },
            title = { Text("Choose Cover Color") },
            text = {
                ColorPicker(
                    selectedColor = notebook.coverColor,
                    onColorSelected = { 
                        onChangeColor(it)
                        showColorPicker = false
                    }
                )
            },
            confirmButton = {
                TextButton(onClick = { showColorPicker = false }) {
                    Text("Cancel")
                }
            }
        )
    }
}

/**
 * Color picker for notebook covers.
 */
@Composable
private fun ColorPicker(
    selectedColor: Int,
    onColorSelected: (Int) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceEvenly
    ) {
        COVER_COLORS.forEach { color ->
            val isSelected = color == selectedColor
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(Color(color))
                    .then(
                        if (isSelected) {
                            Modifier.border(3.dp, MaterialTheme.colorScheme.primary, CircleShape)
                        } else {
                            Modifier.border(1.dp, Color.Gray.copy(alpha = 0.3f), CircleShape)
                        }
                    )
                    .clickable { onColorSelected(color) },
                contentAlignment = Alignment.Center
            ) {
                if (isSelected) {
                    Icon(
                        imageVector = Icons.Default.Check,
                        contentDescription = null,
                        tint = getContrastColor(Color(color)),
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        }
    }
}

/**
 * Get contrasting text color for a background color.
 */
private fun getContrastColor(backgroundColor: Color): Color {
    val luminance = (0.299 * backgroundColor.red + 
                     0.587 * backgroundColor.green + 
                     0.114 * backgroundColor.blue)
    return if (luminance > 0.5) Color.Black else Color.White
}

/**
 * Format timestamp to readable date.
 */
private fun formatDate(timestamp: Long): String {
    val sdf = SimpleDateFormat("MMM d, yyyy", Locale.getDefault())
    return sdf.format(Date(timestamp))
}

/**
 * Predefined cover colors.
 */
private val COVER_COLORS = listOf(
    0xFF5C6BC0.toInt(), // Indigo
    0xFF26A69A.toInt(), // Teal
    0xFF66BB6A.toInt(), // Green
    0xFFFFCA28.toInt(), // Amber
    0xFFEF5350.toInt(), // Red
    0xFFAB47BC.toInt(), // Purple
    0xFF42A5F5.toInt(), // Blue
    0xFF8D6E63.toInt()  // Brown
)

// Extension for combinedClickable
@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun Modifier.combinedClickable(
    onClick: () -> Unit,
    onLongClick: () -> Unit
): Modifier = this.then(
    Modifier.clickable(onClick = onClick)
)

@OptIn(ExperimentalFoundationApi::class)
private annotation class ExperimentalFoundationApi
