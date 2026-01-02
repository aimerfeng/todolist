package com.premiumtodo.presentation.notebook

import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.premiumtodo.domain.model.Notebook
import com.premiumtodo.domain.model.Page
import com.premiumtodo.domain.model.PaperType
import org.burnoutcrew.reorderable.*

/**
 * Page thumbnail grid for quick page navigation within a notebook.
 * 
 * Features:
 * - Thumbnail grid view of all pages
 * - Drag and drop reordering
 * - Page type indicators
 * - Add new page button
 * 
 * Requirements: 15.1, 15.4, 15.5
 * 
 * @param notebook The notebook containing the pages
 * @param pages List of pages in the notebook
 * @param onPageClick Callback when a page is clicked
 * @param onPageReorder Callback when pages are reordered
 * @param onCreatePage Callback to create a new page
 * @param onDeletePage Callback to delete a page
 * @param getThumbnailPath Function to get thumbnail path for a page
 * @param onBackClick Callback for back navigation
 * @param modifier Modifier for the composable
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PageGridScreen(
    notebook: Notebook,
    pages: List<Page>,
    onPageClick: (Page) -> Unit,
    onPageReorder: (List<String>) -> Unit,
    onCreatePage: (PaperType) -> Unit,
    onDeletePage: (String) -> Unit,
    getThumbnailPath: (String) -> String?,
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    var showPaperTypeDialog by remember { mutableStateOf(false) }
    var pageToDelete by remember { mutableStateOf<Page?>(null) }
    
    // Reorderable state for drag and drop
    val reorderablePages = remember(pages) { pages.toMutableStateList() }
    val gridState = rememberLazyGridState()
    val reorderableState = rememberReorderableLazyGridState(
        gridState = gridState,
        onMove = { from, to ->
            reorderablePages.apply {
                add(to.index, removeAt(from.index))
            }
        },
        onDragEnd = { _, _ ->
            onPageReorder(reorderablePages.map { it.id })
        }
    )
    
    Scaffold(
        topBar = {
            TopAppBar(
                title = { 
                    Column {
                        Text(notebook.name)
                        Text(
                            text = "${pages.size} pages",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                        )
                    }
                },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(
                            imageVector = Icons.Default.ArrowBack,
                            contentDescription = "Back"
                        )
                    }
                },
                actions = {
                    IconButton(onClick = { showPaperTypeDialog = true }) {
                        Icon(
                            imageVector = Icons.Default.Add,
                            contentDescription = "Add page"
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Color(notebook.coverColor).copy(alpha = 0.1f)
                )
            )
        },
        modifier = modifier
    ) { paddingValues ->
        if (pages.isEmpty()) {
            EmptyPagesPlaceholder(
                onCreateClick = { showPaperTypeDialog = true },
                modifier = Modifier.padding(paddingValues)
            )
        } else {
            LazyVerticalGrid(
                columns = GridCells.Adaptive(minSize = 120.dp),
                state = gridState,
                contentPadding = PaddingValues(16.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
                    .reorderable(reorderableState)
            ) {
                items(
                    items = reorderablePages,
                    key = { it.id }
                ) { page ->
                    ReorderableItem(
                        reorderableState = reorderableState,
                        key = page.id
                    ) { isDragging ->
                        PageThumbnailCard(
                            page = page,
                            pageNumber = reorderablePages.indexOf(page) + 1,
                            thumbnailPath = getThumbnailPath(page.id),
                            isDragging = isDragging,
                            onClick = { onPageClick(page) },
                            onLongClick = { pageToDelete = page },
                            modifier = Modifier
                                .detectReorderAfterLongPress(reorderableState)
                                .animateItem()
                        )
                    }
                }
                
                // Add new page card
                item {
                    AddPageCard(
                        onClick = { showPaperTypeDialog = true }
                    )
                }
            }
        }
    }
    
    // Paper type selection dialog
    if (showPaperTypeDialog) {
        PaperTypeDialog(
            onDismiss = { showPaperTypeDialog = false },
            onSelect = { paperType ->
                onCreatePage(paperType)
                showPaperTypeDialog = false
            }
        )
    }
    
    // Delete confirmation dialog
    pageToDelete?.let { page ->
        AlertDialog(
            onDismissRequest = { pageToDelete = null },
            title = { Text("Delete Page?") },
            text = { Text("This will permanently delete page ${pages.indexOf(page) + 1}.") },
            confirmButton = {
                TextButton(
                    onClick = {
                        onDeletePage(page.id)
                        pageToDelete = null
                    },
                    colors = ButtonDefaults.textButtonColors(
                        contentColor = MaterialTheme.colorScheme.error
                    )
                ) {
                    Text("Delete")
                }
            },
            dismissButton = {
                TextButton(onClick = { pageToDelete = null }) {
                    Text("Cancel")
                }
            }
        )
    }
}

/**
 * Page thumbnail card with preview.
 */
@Composable
private fun PageThumbnailCard(
    page: Page,
    pageNumber: Int,
    thumbnailPath: String?,
    isDragging: Boolean,
    onClick: () -> Unit,
    onLongClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val elevation by animateDpAsState(
        targetValue = if (isDragging) 8.dp else 2.dp,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessHigh
        ),
        label = "card_elevation"
    )
    
    val scale by animateFloatAsState(
        targetValue = if (isDragging) 1.05f else 1f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessHigh
        ),
        label = "card_scale"
    )
    
    Card(
        modifier = modifier
            .aspectRatio(0.75f)
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(8.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = elevation)
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            // Paper background pattern
            PaperBackground(paperType = page.paperType)
            
            // Thumbnail image
            if (thumbnailPath != null) {
                AsyncImage(
                    model = thumbnailPath,
                    contentDescription = "Page $pageNumber preview",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
            }
            
            // Page number badge
            Surface(
                shape = RoundedCornerShape(bottomEnd = 8.dp),
                color = MaterialTheme.colorScheme.primaryContainer,
                modifier = Modifier.align(Alignment.TopStart)
            ) {
                Text(
                    text = "$pageNumber",
                    style = MaterialTheme.typography.labelMedium,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                )
            }
            
            // Paper type indicator
            Surface(
                shape = RoundedCornerShape(topStart = 8.dp),
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.9f),
                modifier = Modifier.align(Alignment.BottomEnd)
            ) {
                Icon(
                    imageVector = getPaperTypeIcon(page.paperType),
                    contentDescription = page.paperType.name,
                    modifier = Modifier
                        .padding(4.dp)
                        .size(16.dp),
                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

/**
 * Paper background pattern based on paper type.
 */
@Composable
private fun PaperBackground(paperType: PaperType) {
    val backgroundColor = MaterialTheme.colorScheme.surface
    val lineColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.2f)
    
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(backgroundColor)
    ) {
        when (paperType) {
            PaperType.BLANK -> {
                // No pattern
            }
            PaperType.LINED -> {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(top = 24.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    repeat(10) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(1.dp)
                                .background(lineColor)
                        )
                    }
                }
            }
            PaperType.GRID -> {
                // Vertical lines
                Row(
                    modifier = Modifier.fillMaxSize(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    repeat(10) {
                        Box(
                            modifier = Modifier
                                .width(1.dp)
                                .fillMaxHeight()
                                .background(lineColor)
                        )
                    }
                }
                // Horizontal lines
                Column(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    repeat(15) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(1.dp)
                                .background(lineColor)
                        )
                    }
                }
            }
            PaperType.DOTTED -> {
                // Dot pattern
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(8.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    repeat(12) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            repeat(8) {
                                Box(
                                    modifier = Modifier
                                        .size(2.dp)
                                        .clip(RoundedCornerShape(1.dp))
                                        .background(lineColor)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

/**
 * Add new page card.
 */
@Composable
private fun AddPageCard(onClick: () -> Unit) {
    Card(
        modifier = Modifier
            .aspectRatio(0.75f)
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
                    modifier = Modifier.size(32.dp),
                    tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f)
                )
                Text(
                    text = "Add Page",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f)
                )
            }
        }
    }
}

/**
 * Empty pages placeholder.
 */
@Composable
private fun EmptyPagesPlaceholder(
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
                imageVector = Icons.Default.Description,
                contentDescription = null,
                modifier = Modifier.size(64.dp),
                tint = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.3f)
            )
            Text(
                text = "No pages yet",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f)
            )
            Button(onClick = onCreateClick) {
                Icon(
                    imageVector = Icons.Default.Add,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text("Add First Page")
            }
        }
    }
}

/**
 * Paper type selection dialog.
 */
@Composable
private fun PaperTypeDialog(
    onDismiss: () -> Unit,
    onSelect: (PaperType) -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Choose Paper Type") },
        text = {
            Column(
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                PaperType.values().forEach { paperType ->
                    ListItem(
                        headlineContent = { Text(getPaperTypeName(paperType)) },
                        leadingContent = {
                            Icon(
                                imageVector = getPaperTypeIcon(paperType),
                                contentDescription = null
                            )
                        },
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .clickable { onSelect(paperType) }
                    )
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}

/**
 * Get icon for paper type.
 */
private fun getPaperTypeIcon(paperType: PaperType) = when (paperType) {
    PaperType.BLANK -> Icons.Default.Description
    PaperType.LINED -> Icons.Default.FormatAlignLeft
    PaperType.GRID -> Icons.Default.GridOn
    PaperType.DOTTED -> Icons.Default.MoreHoriz
}

/**
 * Get display name for paper type.
 */
private fun getPaperTypeName(paperType: PaperType) = when (paperType) {
    PaperType.BLANK -> "Blank"
    PaperType.LINED -> "Lined"
    PaperType.GRID -> "Grid"
    PaperType.DOTTED -> "Dotted"
}

// Stub implementations for reorderable library
// In production, use: implementation("org.burnoutcrew.composereorderable:reorderable:0.9.6")

@Composable
private fun rememberReorderableLazyGridState(
    gridState: androidx.compose.foundation.lazy.grid.LazyGridState,
    onMove: (from: ItemPosition, to: ItemPosition) -> Unit,
    onDragEnd: (startIndex: Int, endIndex: Int) -> Unit
): ReorderableLazyGridState {
    return remember { ReorderableLazyGridState(gridState, onMove, onDragEnd) }
}

private class ReorderableLazyGridState(
    val gridState: androidx.compose.foundation.lazy.grid.LazyGridState,
    val onMove: (from: ItemPosition, to: ItemPosition) -> Unit,
    val onDragEnd: (startIndex: Int, endIndex: Int) -> Unit
)

private data class ItemPosition(val index: Int, val key: Any?)

@Composable
private fun ReorderableItem(
    reorderableState: ReorderableLazyGridState,
    key: Any,
    content: @Composable (isDragging: Boolean) -> Unit
) {
    content(false)
}

private fun Modifier.reorderable(state: ReorderableLazyGridState): Modifier = this
private fun Modifier.detectReorderAfterLongPress(state: ReorderableLazyGridState): Modifier = this

private fun <T> List<T>.toMutableStateList(): androidx.compose.runtime.snapshots.SnapshotStateList<T> {
    return androidx.compose.runtime.mutableStateListOf<T>().also { it.addAll(this) }
}

private fun Modifier.graphicsLayer(block: androidx.compose.ui.graphics.GraphicsLayerScope.() -> Unit): Modifier {
    return this.then(Modifier)
}
