package com.example.dossierr.features.primary.portfolio.sections.work.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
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
                .background(MaterialTheme.colorScheme.surface)
                .width(180.dp)
        ) {
            // --- Update Action ---
            DropdownMenuItem(
                text = {
                    Text(
                        text = "Update",
                        color = MaterialTheme.colorScheme.onSurface // Explicit Black/Dark Gray
                    )
                },
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Outlined.Edit,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurface
                    )
                },
                colors = MenuDefaults.itemColors(
                    textColor = MaterialTheme.colorScheme.onSurface,
                    leadingIconColor = MaterialTheme.colorScheme.onSurface
                ),
                onClick = {
                    isMenuExpanded = false
                    onUpdateClick()
                }
            )

            HorizontalDivider(color = Color(0xFFEAECF0), thickness = 1.dp)

            // --- Delete Action ---
            DropdownMenuItem(
                text = {
                    Text(
                        text = "Delete",
                        color = Color(0xFFD92D20) // Destructive Red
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