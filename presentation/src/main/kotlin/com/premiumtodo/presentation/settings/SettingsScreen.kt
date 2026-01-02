package com.premiumtodo.presentation.settings

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.premiumtodo.ink.recognizer.RecognitionSettings
import com.premiumtodo.ink.recognizer.SymbolType

/**
 * Settings screen for configuring symbol recognition and app preferences.
 * 
 * Features:
 * - Master toggle for all symbol recognition
 * - Individual toggles for each symbol type
 * - Visual preview and description for each symbol
 * - Sensitivity slider for recognition threshold
 * - Test area to practice drawing symbols
 * 
 * Requirements: 10.1, 10.2, 10.4, 10.8
 * 
 * @param settings Current recognition settings
 * @param onSettingsChanged Callback when settings are changed
 * @param onBackClick Callback for back navigation
 * @param modifier Modifier for the composable
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    settings: RecognitionSettings,
    onSettingsChanged: (RecognitionSettings) -> Unit,
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    var showTestArea by remember { mutableStateOf(false) }
    
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Settings") },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(
                            imageVector = Icons.Default.ArrowBack,
                            contentDescription = "Back"
                        )
                    }
                }
            )
        },
        modifier = modifier
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .verticalScroll(rememberScrollState())
        ) {
            // Symbol Recognition Section
            SettingsSection(title = "Symbol Recognition") {
                // Master toggle
                MasterToggleItem(
                    isEnabled = settings.masterEnabled,
                    onToggle = { enabled ->
                        onSettingsChanged(settings.copy(masterEnabled = enabled))
                    }
                )
                
                HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))
                
                // Individual symbol toggles
                if (settings.masterEnabled) {
                    SymbolType.values().forEach { symbolType ->
                        SymbolToggleItem(
                            symbolType = symbolType,
                            isEnabled = settings.enabledSymbols[symbolType] ?: true,
                            onToggle = { enabled ->
                                val newEnabledSymbols = settings.enabledSymbols.toMutableMap()
                                newEnabledSymbols[symbolType] = enabled
                                onSettingsChanged(settings.copy(enabledSymbols = newEnabledSymbols))
                            }
                        )
                    }
                } else {
                    // Show disabled state message
                    Text(
                        text = "Enable symbol recognition to configure individual symbols",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f),
                        modifier = Modifier.padding(16.dp)
                    )
                }
            }
            
            // Sensitivity Section
            SettingsSection(title = "Recognition Sensitivity") {
                SensitivitySlider(
                    sensitivity = settings.sensitivity,
                    onSensitivityChanged = { sensitivity ->
                        onSettingsChanged(settings.copy(sensitivity = sensitivity))
                    },
                    enabled = settings.masterEnabled
                )
            }
            
            // Test Area Section
            SettingsSection(title = "Test Area") {
                TestAreaCard(
                    isExpanded = showTestArea,
                    onToggle = { showTestArea = !showTestArea },
                    settings = settings
                )
            }
            
            // Reset Section
            SettingsSection(title = "Reset") {
                ResetSettingsItem(
                    onReset = {
                        onSettingsChanged(RecognitionSettings.DEFAULT)
                    }
                )
            }
            
            Spacer(modifier = Modifier.height(32.dp))
        }
    }
}

/**
 * Settings section with title.
 */
@Composable
private fun SettingsSection(
    title: String,
    content: @Composable ColumnScope.() -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp)
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary,
            modifier = Modifier.padding(bottom = 8.dp)
        )
        
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp)
        ) {
            Column(
                modifier = Modifier.padding(8.dp),
                content = content
            )
        }
    }
}

/**
 * Master toggle for all symbol recognition.
 */
@Composable
private fun MasterToggleItem(
    isEnabled: Boolean,
    onToggle: (Boolean) -> Unit
) {
    val animatedColor by animateColorAsState(
        targetValue = if (isEnabled) {
            MaterialTheme.colorScheme.primaryContainer
        } else {
            MaterialTheme.colorScheme.surfaceVariant
        },
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessLow
        ),
        label = "master_toggle_color"
    )
    
    ListItem(
        headlineContent = {
            Text(
                text = "Enable Symbol Recognition",
                fontWeight = FontWeight.Medium
            )
        },
        supportingContent = {
            Text(
                text = if (isEnabled) {
                    "Drawings will be recognized as commands"
                } else {
                    "All drawings treated as plain ink"
                }
            )
        },
        leadingContent = {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(animatedColor),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = if (isEnabled) Icons.Default.AutoAwesome else Icons.Default.Edit,
                    contentDescription = null,
                    tint = if (isEnabled) {
                        MaterialTheme.colorScheme.onPrimaryContainer
                    } else {
                        MaterialTheme.colorScheme.onSurfaceVariant
                    }
                )
            }
        },
        trailingContent = {
            Switch(
                checked = isEnabled,
                onCheckedChange = onToggle
            )
        }
    )
}

/**
 * Individual symbol toggle item with preview and description.
 */
@Composable
private fun SymbolToggleItem(
    symbolType: SymbolType,
    isEnabled: Boolean,
    onToggle: (Boolean) -> Unit
) {
    val symbolInfo = getSymbolInfo(symbolType)
    
    // Spring animation for toggle
    val scale by animateFloatAsState(
        targetValue = if (isEnabled) 1f else 0.9f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessHigh
        ),
        label = "symbol_scale"
    )
    
    ListItem(
        headlineContent = {
            Text(text = symbolInfo.name)
        },
        supportingContent = {
            Text(
                text = symbolInfo.description,
                color = MaterialTheme.colorScheme.onSurface.copy(
                    alpha = if (isEnabled) 0.7f else 0.4f
                )
            )
        },
        leadingContent = {
            SymbolPreview(
                icon = symbolInfo.icon,
                isEnabled = isEnabled,
                scale = scale
            )
        },
        trailingContent = {
            Switch(
                checked = isEnabled,
                onCheckedChange = onToggle
            )
        },
        modifier = Modifier.padding(vertical = 4.dp)
    )
}

/**
 * Symbol preview icon.
 */
@Composable
private fun SymbolPreview(
    icon: ImageVector,
    isEnabled: Boolean,
    scale: Float
) {
    val backgroundColor by animateColorAsState(
        targetValue = if (isEnabled) {
            MaterialTheme.colorScheme.secondaryContainer
        } else {
            MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
        },
        label = "preview_bg"
    )
    
    Box(
        modifier = Modifier
            .size((36 * scale).dp)
            .clip(RoundedCornerShape(8.dp))
            .background(backgroundColor),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = if (isEnabled) {
                MaterialTheme.colorScheme.onSecondaryContainer
            } else {
                MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f)
            },
            modifier = Modifier.size(20.dp)
        )
    }
}

/**
 * Sensitivity slider for recognition threshold.
 */
@Composable
private fun SensitivitySlider(
    sensitivity: Float,
    onSensitivityChanged: (Float) -> Unit,
    enabled: Boolean
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = "Strict",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurface.copy(
                    alpha = if (enabled) 0.7f else 0.3f
                )
            )
            Text(
                text = "Loose",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurface.copy(
                    alpha = if (enabled) 0.7f else 0.3f
                )
            )
        }
        
        Slider(
            value = sensitivity,
            onValueChange = onSensitivityChanged,
            enabled = enabled,
            modifier = Modifier.fillMaxWidth()
        )
        
        Text(
            text = when {
                sensitivity < 0.33f -> "Strict: Only recognize very clear symbols"
                sensitivity < 0.66f -> "Balanced: Good balance of accuracy and flexibility"
                else -> "Loose: Recognize most symbol-like drawings"
            },
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurface.copy(
                alpha = if (enabled) 0.6f else 0.3f
            ),
            modifier = Modifier.padding(top = 8.dp)
        )
    }
}

/**
 * Test area card for practicing symbol drawing.
 */
@Composable
private fun TestAreaCard(
    isExpanded: Boolean,
    onToggle: () -> Unit,
    settings: RecognitionSettings
) {
    Column(
        modifier = Modifier.fillMaxWidth()
    ) {
        ListItem(
            headlineContent = { Text("Practice Drawing Symbols") },
            supportingContent = {
                Text("Draw symbols to see recognition results")
            },
            leadingContent = {
                Icon(
                    imageVector = Icons.Default.Gesture,
                    contentDescription = null
                )
            },
            trailingContent = {
                IconButton(onClick = onToggle) {
                    Icon(
                        imageVector = if (isExpanded) {
                            Icons.Default.ExpandLess
                        } else {
                            Icons.Default.ExpandMore
                        },
                        contentDescription = if (isExpanded) "Collapse" else "Expand"
                    )
                }
            }
        )
        
        if (isExpanded) {
            TestDrawingArea(settings = settings)
        }
    }
}

/**
 * Test drawing area for symbol recognition practice.
 */
@Composable
private fun TestDrawingArea(settings: RecognitionSettings) {
    var lastRecognizedSymbol by remember { mutableStateOf<SymbolType?>(null) }
    var recognitionConfidence by remember { mutableStateOf(0f) }
    
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp)
    ) {
        // Drawing canvas placeholder
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(200.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(MaterialTheme.colorScheme.surfaceVariant)
                .border(
                    width = 2.dp,
                    color = MaterialTheme.colorScheme.outline.copy(alpha = 0.3f),
                    shape = RoundedCornerShape(12.dp)
                ),
            contentAlignment = Alignment.Center
        ) {
            if (!settings.masterEnabled) {
                Text(
                    text = "Enable symbol recognition to test",
                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f)
                )
            } else {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Draw,
                        contentDescription = null,
                        modifier = Modifier.size(48.dp),
                        tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.3f)
                    )
                    Text(
                        text = "Draw a symbol here",
                        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f)
                    )
                }
            }
        }
        
        // Recognition result
        if (lastRecognizedSymbol != null) {
            Spacer(modifier = Modifier.height(16.dp))
            
            Card(
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer
                )
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Check,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                    Column {
                        Text(
                            text = "Recognized: ${getSymbolInfo(lastRecognizedSymbol!!).name}",
                            fontWeight = FontWeight.Medium
                        )
                        Text(
                            text = "Confidence: ${(recognitionConfidence * 100).toInt()}%",
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                }
            }
        }
        
        // Clear button
        Spacer(modifier = Modifier.height(8.dp))
        
        OutlinedButton(
            onClick = {
                lastRecognizedSymbol = null
                recognitionConfidence = 0f
            },
            modifier = Modifier.align(Alignment.End)
        ) {
            Icon(
                imageVector = Icons.Default.Clear,
                contentDescription = null,
                modifier = Modifier.size(18.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text("Clear")
        }
    }
}

/**
 * Reset settings item.
 */
@Composable
private fun ResetSettingsItem(onReset: () -> Unit) {
    var showConfirmDialog by remember { mutableStateOf(false) }
    
    ListItem(
        headlineContent = {
            Text(
                text = "Reset to Defaults",
                color = MaterialTheme.colorScheme.error
            )
        },
        supportingContent = {
            Text("Restore all recognition settings to defaults")
        },
        leadingContent = {
            Icon(
                imageVector = Icons.Default.RestartAlt,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.error
            )
        },
        modifier = Modifier.clickable { showConfirmDialog = true }
    )
    
    if (showConfirmDialog) {
        AlertDialog(
            onDismissRequest = { showConfirmDialog = false },
            title = { Text("Reset Settings?") },
            text = { Text("This will restore all symbol recognition settings to their default values.") },
            confirmButton = {
                TextButton(
                    onClick = {
                        onReset()
                        showConfirmDialog = false
                    },
                    colors = ButtonDefaults.textButtonColors(
                        contentColor = MaterialTheme.colorScheme.error
                    )
                ) {
                    Text("Reset")
                }
            },
            dismissButton = {
                TextButton(onClick = { showConfirmDialog = false }) {
                    Text("Cancel")
                }
            }
        )
    }
}

/**
 * Symbol information data class.
 */
private data class SymbolInfo(
    val name: String,
    val description: String,
    val icon: ImageVector
)

/**
 * Get information for a symbol type.
 */
private fun getSymbolInfo(symbolType: SymbolType): SymbolInfo {
    return when (symbolType) {
        SymbolType.CHECKBOX -> SymbolInfo(
            name = "Checkbox",
            description = "Draw a square to create a todo item",
            icon = Icons.Default.CheckBox
        )
        SymbolType.STRIKETHROUGH -> SymbolInfo(
            name = "Strikethrough",
            description = "Draw a line through text to complete a task",
            icon = Icons.Default.StrikethroughS
        )
        SymbolType.STAR -> SymbolInfo(
            name = "Star",
            description = "Draw a star to mark content as important",
            icon = Icons.Default.Star
        )
        SymbolType.WAVY_LINE -> SymbolInfo(
            name = "Wavy Line",
            description = "Draw a wavy line under a task to move it to tomorrow",
            icon = Icons.Default.WavingHand
        )
        SymbolType.ARROW -> SymbolInfo(
            name = "Arrow",
            description = "Draw an arrow to indent content as a sub-item",
            icon = Icons.Default.ArrowForward
        )
        SymbolType.CIRCLE -> SymbolInfo(
            name = "Circle",
            description = "Draw a circle around text to create a tag",
            icon = Icons.Default.Circle
        )
    }
}

// Extension for clickable modifier
@Composable
private fun Modifier.clickable(onClick: () -> Unit): Modifier {
    return this.then(
        androidx.compose.foundation.clickable(onClick = onClick)
    )
}
