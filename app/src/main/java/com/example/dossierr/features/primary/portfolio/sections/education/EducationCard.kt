package com.example.dossierr.features.primary.portfolio.sections.education

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.MoreVert
import androidx.compose.material.icons.outlined.School
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.DpOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.dossierr.core.ui.components.DeleteConfirmationDialog
import com.example.dossierr.domain.model.Education
import com.example.dossierr.features.primary.portfolio.sections.education.components.EducationDetails
import com.example.dossierr.features.primary.portfolio.sections.education.documents.EducationDocumentItem

// =============================================================================
// True Deep Aqua & Ocean Palette
// =============================================================================
private val DeepAquaStart = Color(0xFF005F73)
private val DeepAquaEnd = Color(0xFF0A3C52)
private val DeepAquaAccent = Color(0xFF007A8C)
private val AquaWatermark = Color(0xFF007A8C)

private val DeepAquaGradient = Brush.horizontalGradient(
    colors = listOf(DeepAquaStart, DeepAquaEnd)
)

// =============================================================================
// Education Card
// =============================================================================

@Composable
fun EducationCard(
    education: Education,
    onClick: () -> Unit,
    onDocumentClick: (String) -> Unit,
    onUpdateClick: () -> Unit,
    onDeleteClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    var showMenu by remember { mutableStateOf(false) }
    var showDeleteDialog by remember { mutableStateOf(false) }
    val isDarkTheme = MaterialTheme.colorScheme.background.luminance() < 0.5f

    Card(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (isDarkTheme) MaterialTheme.colorScheme.surface.copy(alpha = 0.85f) else Color.White
        ),
        elevation = CardDefaults.cardElevation(
            defaultElevation = 0.dp
        )
    ) {
        Box(
            modifier = Modifier.fillMaxWidth()
        ) {
            // =================================================================
            // LARGE BACKGROUND GRADUATION CAP
            // =================================================================
            Icon(
                imageVector = Icons.Outlined.School,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary.copy(alpha = 0.12f),
                modifier = Modifier
                    .size(260.dp)
                    .align(Alignment.CenterEnd)
                    .offset(x = 25.dp, y = 8.dp)
            )

            // =================================================================
            // THREE DOT MENU & STYLIZED DROPDOWN
            // =================================================================
            Box(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(top = 6.dp, end = 6.dp)
            ) {
                IconButton(
                    onClick = { showMenu = true }
                ) {
                    Icon(
                        imageVector = Icons.Outlined.MoreVert,
                        contentDescription = "Education options",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                // Custom Styled Dropdown Menu
                MaterialTheme(
                    colorScheme = MaterialTheme.colorScheme.copy(
                        surface = if (isDarkTheme) Color.Black else Color.White,
                        onSurface = if (isDarkTheme) Color.White else Color(0xFF1C1B1F)
                    ),
                    shapes = MaterialTheme.shapes.copy(extraSmall = RoundedCornerShape(12.dp))
                ) {
                    DropdownMenu(
                        expanded = showMenu,
                        onDismissRequest = { showMenu = false },
                        offset = DpOffset(x = (-8).dp, y = 0.dp),
                        modifier = Modifier
                            .background(if (isDarkTheme) Color.Black else Color.White)
                            .width(160.dp)
                            .padding(vertical = 2.dp, horizontal = 4.dp)
                    ) {
                        // UPDATE ITEM
                        StyledMenuItem(
                            text = "Update",
                            icon = Icons.Outlined.Edit,
                            iconBgColor = MaterialTheme.colorScheme.primaryContainer,
                            iconTint = MaterialTheme.colorScheme.primary,
                            textColor = MaterialTheme.colorScheme.onSurface,
                            onClick = {
                                showMenu = false
                                onUpdateClick()
                            }
                        )

                        HorizontalDivider(
                            modifier = Modifier.padding(vertical = 4.dp),
                            color = MaterialTheme.colorScheme.outlineVariant
                        )

                        // DELETE ITEM
                        StyledMenuItem(
                            text = "Delete",
                            icon = Icons.Outlined.Delete,
                            iconBgColor = MaterialTheme.colorScheme.errorContainer,
                            iconTint = MaterialTheme.colorScheme.error,
                            textColor = MaterialTheme.colorScheme.error,
                            onClick = {
                                showMenu = false
                                showDeleteDialog = true
                            }
                        )
                    }
                }
            }

            // =================================================================
            // MAIN CONTENT
            // =================================================================
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 18.dp, vertical = 16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                EducationDetails(
                    education = education,
                    modifier = Modifier.fillMaxWidth()
                )

                val visibleDocuments = education.getVisibleDocuments()

                if (visibleDocuments.isNotEmpty()) {
                    DottedDivider()

                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = "Documents",
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )

                        visibleDocuments.forEach { document ->
                            EducationDocumentItem(
                                document = document,
                                onViewClick = {
                                    onDocumentClick(document.id)
                                }
                            )
                        }
                    }
                }
            }

            // =================================================================
            // DELETE CONFIRMATION DIALOG
            // =================================================================
            if (showDeleteDialog) {
                DeleteConfirmationDialog(
                    title = "Delete Education?",
                    message = "Are you sure you want to delete \"${education.degree}\" from ${education.institution}?",
                    onConfirm = {
                        showDeleteDialog = false
                        onDeleteClick()
                    },
                    onDismiss = {
                        showDeleteDialog = false
                    }
                )
            }
        }
    }
}

// =============================================================================
// Helper Components
// =============================================================================

@Composable
private fun StyledMenuItem(
    text: String,
    icon: ImageVector,
    iconBgColor: Color,
    iconTint: Color,
    textColor: Color,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(8.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 8.dp, vertical = 5.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(26.dp)
                .clip(RoundedCornerShape(7.dp))
                .background(iconBgColor),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = iconTint,
                modifier = Modifier.size(16.dp)
            )
        }
        Spacer(modifier = Modifier.width(8.dp))
        Text(
            text = text,
            fontSize = 13.sp,
            fontWeight = FontWeight.Medium,
            color = textColor
        )
    }
}

@Composable
private fun DottedDivider() {
    val dividerColor = MaterialTheme.colorScheme.outlineVariant
    Canvas(
        modifier = Modifier
            .fillMaxWidth()
            .height(1.dp)
    ) {
        drawLine(
            color = dividerColor,
            start = androidx.compose.ui.geometry.Offset(0f, 0f),
            end = androidx.compose.ui.geometry.Offset(size.width, 0f),
            pathEffect = PathEffect.dashPathEffect(
                floatArrayOf(8f, 8f),
                0f
            ),
            strokeWidth = 1.5f
        )
    }
}