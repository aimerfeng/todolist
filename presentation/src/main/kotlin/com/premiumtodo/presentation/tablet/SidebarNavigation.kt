package com.premiumtodo.presentation.tablet

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.ripple.rememberRipple
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.premiumtodo.presentation.animation.AnimationSpecs

/**
 * Sidebar navigation for tablet layout.
 * 
 * Features:
 * - Collapsible rail/drawer navigation
 * - Smooth spring animations for expand/collapse
 * - Visual feedback for selected destination
 * - Notebook navigation integration
 * 
 * Requirements: 17.1
 * 
 * @param selectedDestination Currently selected navigation destination
 * @param onDestinationSelected Callback when a destination is selected
 * @param isExpanded Whether the sidebar is expanded (drawer mode)
 * @param onExpandedChange Callback to toggle expanded state
 * @param modifier Modifier for the composable
 */
@Composable
fun SidebarNavigation(
    selectedDestination: NavigationDestination,
    onDestinationSelected: (NavigationDestination) -> Unit,
    isExpanded: Boolean,
    onExpandedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    // Animate sidebar width
    val sidebarWidth by animateDpAsState(
        targetValue = if (isExpanded) 280.dp else 80.dp,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMedium
        ),
        label = "sidebar_width"
    )
    
    Surface(
        modifier = modifier
            .width(sidebarWidth)
            .fillMaxHeight(),
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        tonalElevation = 1.dp
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(vertical = 12.dp),
            horizontalAlignment = if (isExpanded) Alignment.Start else Alignment.CenterHorizontally
        ) {
            // Menu toggle button
            SidebarHeader(
                isExpanded = isExpanded,
                onToggle = { onExpandedChange(!isExpanded) }
            )
            
            Spacer(modifier = Modifier.height(16.dp))
            
            // Navigation items
            NavigationDestination.mainDestinations.forEach { destination ->
                SidebarNavigationItem(
                    destination = destination,
                    isSelected = destination == selectedDestination,
                    isExpanded = isExpanded,
                    onClick = { onDestinationSelected(destination) }
                )
            }
            
            Spacer(modifier = Modifier.weight(1f))
            
            // App branding at bottom (when expanded)
            AnimatedVisibility(
                visible = isExpanded,
                enter = fadeIn() + expandVertically(),
                exit = fadeOut() + shrinkVertically()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 8.dp)
                ) {
                    HorizontalDivider(modifier = Modifier.padding(bottom = 12.dp))
                    Text(
                        text = "Premium Todo",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f)
                    )
                }
            }
        }
    }
}

/**
 * Sidebar header with menu toggle.
 */
@Composable
private fun SidebarHeader(
    isExpanded: Boolean,
    onToggle: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Menu toggle button
        IconButton(
            onClick = onToggle,
            modifier = Modifier.size(48.dp)
        ) {
            Icon(
                imageVector = Icons.Default.Menu,
                contentDescription = if (isExpanded) "Collapse sidebar" else "Expand sidebar",
                tint = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        
        // App title (when expanded)
        AnimatedVisibility(
            visible = isExpanded,
            enter = fadeIn() + expandHorizontally(),
            exit = fadeOut() + shrinkHorizontally()
        ) {
            Text(
                text = "Premium Todo",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.padding(start = 8.dp)
            )
        }
    }
}

/**
 * Individual navigation item in the sidebar.
 */
@Composable
private fun SidebarNavigationItem(
    destination: NavigationDestination,
    isSelected: Boolean,
    isExpanded: Boolean,
    onClick: () -> Unit
) {
    // Animation for selection indicator
    val backgroundColor by animateColorAsState(
        targetValue = if (isSelected) {
            MaterialTheme.colorScheme.secondaryContainer
        } else {
            Color.Transparent
        },
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMedium
        ),
        label = "nav_item_bg"
    )
    
    val contentColor by animateColorAsState(
        targetValue = if (isSelected) {
            MaterialTheme.colorScheme.onSecondaryContainer
        } else {
            MaterialTheme.colorScheme.onSurfaceVariant
        },
        label = "nav_item_content"
    )
    
    val icon = if (isSelected) destination.selectedIcon else destination.unselectedIcon
    
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp, vertical = 4.dp)
    ) {
        Row(
            modifier = Modifier
                .then(
                    if (isExpanded) {
                        Modifier.fillMaxWidth()
                    } else {
                        Modifier.size(56.dp)
                    }
                )
                .clip(RoundedCornerShape(16.dp))
                .background(backgroundColor)
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = rememberRipple(bounded = true),
                    role = Role.Tab,
                    onClick = onClick
                )
                .padding(
                    horizontal = if (isExpanded) 16.dp else 0.dp,
                    vertical = 12.dp
                ),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = if (isExpanded) Arrangement.Start else Arrangement.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = destination.contentDescription,
                tint = contentColor,
                modifier = Modifier.size(24.dp)
            )
            
            AnimatedVisibility(
                visible = isExpanded,
                enter = fadeIn() + expandHorizontally(),
                exit = fadeOut() + shrinkHorizontally()
            ) {
                Text(
                    text = destination.label,
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                    color = contentColor,
                    modifier = Modifier.padding(start = 12.dp)
                )
            }
        }
    }
}

/**
 * Navigation rail for medium-sized tablets (compact sidebar).
 * 
 * Requirements: 17.1
 */
@Composable
fun TabletNavigationRail(
    selectedDestination: NavigationDestination,
    onDestinationSelected: (NavigationDestination) -> Unit,
    modifier: Modifier = Modifier
) {
    NavigationRail(
        modifier = modifier,
        containerColor = MaterialTheme.colorScheme.surfaceContainerLow
    ) {
        Spacer(modifier = Modifier.height(12.dp))
        
        NavigationDestination.mainDestinations.forEach { destination ->
            val isSelected = destination == selectedDestination
            
            NavigationRailItem(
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
                label = { Text(destination.label) },
                alwaysShowLabel = false
            )
        }
    }
}
