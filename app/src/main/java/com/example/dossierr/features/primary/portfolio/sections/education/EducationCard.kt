package com.example.dossierr.features.primary.portfolio.sections.education

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.MoreVert
import androidx.compose.material.icons.outlined.School
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.unit.dp
import com.example.dossierr.domain.model.Education
import com.example.dossierr.features.primary.portfolio.sections.education.components.EducationDetails
import com.example.dossierr.features.primary.portfolio.sections.education.documents.EducationDocumentItem

// =============================================================================
// Colors
// =============================================================================

private val AquaWatermark = Color(0xFF007A8C)
private val SecondaryText = Color(0xFF64748B)
private val BorderColor = Color(0xFFE2E8F0)
private val DividerColor = Color(0xFFCBD5E1)


// =============================================================================
// Education Card
// =============================================================================

@Composable
fun EducationCard(
    education: Education,

    onClick: () -> Unit,

    onDocumentClick: (String) -> Unit,

    // NEW
    onUpdateClick: () -> Unit,

    // NEW
    onDeleteClick: () -> Unit,

    modifier: Modifier = Modifier
) {

    // =========================================================================
    // Three-dot menu state
    // =========================================================================

    var showMenu by remember {
        mutableStateOf(false)
    }


    Card(
        modifier = modifier
            .fillMaxWidth()
            .clip(
                RoundedCornerShape(20.dp)
            )
            .border(
                width = 1.dp,
                color = BorderColor,
                shape = RoundedCornerShape(20.dp)
            )
            .clickable(
                onClick = onClick
            ),

        shape = RoundedCornerShape(20.dp),

        colors = CardDefaults.cardColors(
            containerColor = Color.White
        ),

        elevation = CardDefaults.cardElevation(
            defaultElevation = 3.dp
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

                tint = AquaWatermark.copy(
                    alpha = 0.12f
                ),

                modifier = Modifier
                    .size(260.dp)
                    .align(Alignment.CenterEnd)
                    .offset(
                        x = 25.dp,
                        y = 8.dp
                    )
            )


            // =================================================================
            // THREE DOT MENU
            // =================================================================

            Box(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(
                        top = 6.dp,
                        end = 6.dp
                    )
            ) {

                IconButton(
                    onClick = {
                        showMenu = true
                    }
                ) {

                    Icon(
                        imageVector =
                            Icons.Outlined.MoreVert,

                        contentDescription =
                            "Education options",

                        tint =
                            Color(0xFF475569)
                    )
                }


                // =============================================================
                // DROPDOWN MENU
                // =============================================================

                DropdownMenu(
                    expanded = showMenu,

                    onDismissRequest = {
                        showMenu = false
                    }
                ) {

                    // ---------------------------------------------------------
                    // UPDATE
                    // ---------------------------------------------------------

                    DropdownMenuItem(

                        text = {
                            Text(
                                text = "Update"
                            )
                        },

                        leadingIcon = {

                            Icon(
                                imageVector =
                                    Icons.Outlined.Edit,

                                contentDescription =
                                    null,

                                tint =
                                    AquaWatermark
                            )
                        },

                        onClick = {

                            showMenu = false

                            onUpdateClick()
                        }
                    )


                    HorizontalDivider()


                    // ---------------------------------------------------------
                    // DELETE
                    // ---------------------------------------------------------

                    DropdownMenuItem(

                        text = {

                            Text(
                                text = "Delete",

                                color =
                                    Color(0xFFD32F2F)
                            )
                        },

                        leadingIcon = {

                            Icon(
                                imageVector =
                                    Icons.Outlined.Delete,

                                contentDescription =
                                    null,

                                tint =
                                    Color(0xFFD32F2F)
                            )
                        },

                        onClick = {

                            showMenu = false

                            onDeleteClick()
                        }
                    )
                }
            }


            // =================================================================
            // MAIN CONTENT
            // =================================================================

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(
                        horizontal = 18.dp,
                        vertical = 16.dp
                    ),

                verticalArrangement =
                    Arrangement.spacedBy(12.dp)
            ) {

                // =============================================================
                // EDUCATION DETAILS
                // =============================================================

                EducationDetails(
                    education = education,

                    modifier =
                        Modifier.fillMaxWidth()
                )


                // =============================================================
                // DOCUMENTS
                // =============================================================

                val visibleDocuments =
                    education.getVisibleDocuments()

                if (visibleDocuments.isNotEmpty()) {

                    DottedDivider()

                    Column(
                        modifier =
                            Modifier.fillMaxWidth(),

                        verticalArrangement =
                            Arrangement.spacedBy(8.dp)
                    ) {

                        // -----------------------------------------------------
                        // Documents title
                        // -----------------------------------------------------

                        Text(
                            text = "Documents",

                            style =
                                MaterialTheme.typography.labelLarge,

                            color =
                                SecondaryText
                        )


                        // -----------------------------------------------------
                        // Dynamic documents
                        // -----------------------------------------------------

                        visibleDocuments.forEach { document ->

                            EducationDocumentItem(

                                document =
                                    document,

                                onViewClick = {

                                    onDocumentClick(
                                        document.id
                                    )
                                }
                            )
                        }
                    }
                }
            }
        }
    }
}


// =============================================================================
// Dotted Divider
// =============================================================================

@Composable
private fun DottedDivider() {

    Canvas(
        modifier = Modifier
            .fillMaxWidth()
            .height(1.dp)
    ) {

        drawLine(
            color = DividerColor,

            start = androidx.compose.ui.geometry.Offset(
                0f,
                0f
            ),

            end = androidx.compose.ui.geometry.Offset(
                size.width,
                0f
            ),

            pathEffect =
                PathEffect.dashPathEffect(
                    floatArrayOf(
                        8f,
                        8f
                    ),
                    0f
                ),

            strokeWidth = 1.5f
        )
    }
}