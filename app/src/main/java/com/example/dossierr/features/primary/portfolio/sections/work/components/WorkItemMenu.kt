package com.example.dossierr.features.primary.portfolio.sections.work.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.MoreVert
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MenuDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.unit.dp

/**
 * Common options menu used by Work cards.
 */
@Composable
fun WorkItemMenu(
    onUpdateClick: () -> Unit,
    onDeleteClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    var isMenuExpanded by remember { mutableStateOf(false) }
    val isDarkTheme = MaterialTheme.colorScheme.background.luminance() < 0.5f
    val menuBackground = if (isDarkTheme) Color.Black else Color.White
    val menuContent = if (isDarkTheme) Color.White else Color(0xFF1C1B1F)

    MaterialTheme(
        colorScheme = MaterialTheme.colorScheme.copy(
            surface = menuBackground,
            onSurface = menuContent
        ),
        shapes = MaterialTheme.shapes.copy(extraSmall = RoundedCornerShape(12.dp))
    ) {
        Box(modifier = modifier) {
        // --- Three-Dot Button ---
        IconButton(
            onClick = { isMenuExpanded = true },
            modifier = Modifier.size(36.dp)
        ) {
            Icon(
                imageVector = Icons.Outlined.MoreVert,
                contentDescription = "Options",
                tint = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        // --- Dropdown Menu ---
        DropdownMenu(
            expanded = isMenuExpanded,
            onDismissRequest = { isMenuExpanded = false },
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier
                .background(menuBackground)
                .width(156.dp)
        ) {
            // --- Update Action ---
            DropdownMenuItem(
                modifier = Modifier.height(42.dp),
                text = {
                    Text(
                        text = "Edit",
                        color = menuContent,
                        style = MaterialTheme.typography.bodyMedium
                    )
                },
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Outlined.Edit,
                        contentDescription = null,
                        tint = menuContent
                    )
                },
                colors = MenuDefaults.itemColors(
                    textColor = menuContent,
                    leadingIconColor = menuContent
                ),
                onClick = {
                    isMenuExpanded = false
                    onUpdateClick()
                }
            )

            HorizontalDivider(
                color = if (isDarkTheme) Color.White.copy(alpha = 0.16f) else Color(0xFFEAECF0),
                thickness = 1.dp
            )

            // --- Delete Action ---
            DropdownMenuItem(
                modifier = Modifier.height(42.dp),
                text = {
                    Text(
                        text = "Delete",
                        color = Color(0xFFD92D20),
                        style = MaterialTheme.typography.bodyMedium
                    )
                },
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Outlined.Delete,
                        contentDescription = null,
                        tint = Color(0xFFD92D20)
                    )
                },
                colors = MenuDefaults.itemColors(
                    textColor = Color(0xFFD92D20),
                    leadingIconColor = Color(0xFFD92D20)
                ),
                onClick = {
                    isMenuExpanded = false
                    onDeleteClick()
                }
            )
        }
        }
    }
}