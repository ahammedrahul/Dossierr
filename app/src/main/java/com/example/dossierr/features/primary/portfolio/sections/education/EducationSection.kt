package com.example.dossierr.features.primary.portfolio.sections.education

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.School
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.dossierr.domain.model.Education
import com.example.dossierr.features.primary.portfolio.components.PortfolioSection

// =============================================================================
// Dark Aqua Design Tokens
// =============================================================================

private val PureWhite = Color(0xFFFFFFFF)
private val DarkText = Color(0xFF0F172A)
private val MutedText = Color(0xFF64748B)
private val LightBorder = Color(0xFFE2E8F0)

private val DarkAquaPrimary = Color(0xFF003554)
private val DarkAquaSecondary = Color(0xFF006494)
private val DarkAquaAccent = Color(0xFF00A8E8)

private val DarkAquaGradient = Brush.horizontalGradient(
    colors = listOf(
        DarkAquaPrimary,
        DarkAquaSecondary,
        DarkAquaAccent
    )
)


// =============================================================================
// Education Section
// =============================================================================

@Composable
fun EducationSection(
    educationItems: List<Education>,

    onAddEducationClick: () -> Unit,

    onEducationClick: (Education) -> Unit,

    onDocumentClick: (String) -> Unit,

    // NEW
    onUpdateEducationClick: (Education) -> Unit,

    // NEW
    onDeleteEducationClick: (Education) -> Unit,

    modifier: Modifier = Modifier,

    title: String = "Education"
) {

    // =================================================
    // Visible Education
    // =================================================

    val visibleEducationItems =
        educationItems
            .filter { education ->
                education.isVisible
            }
            .sortedBy { education ->
                education.displayOrder
            }


    // =================================================
    // Portfolio Section
    // =================================================

    PortfolioSection(
        title = title,

        modifier =
            modifier.fillMaxWidth(),

        action = {

            if (visibleEducationItems.isNotEmpty()) {

                TextButton(
                    onClick =
                        onAddEducationClick
                ) {

                    Icon(
                        imageVector =
                            Icons.Outlined.Add,

                        contentDescription =
                            "Add $title",

                        tint =
                            DarkAquaSecondary
                    )

                    Text(
                        text = "Add",

                        color =
                            DarkAquaSecondary,

                        fontWeight =
                            FontWeight.SemiBold
                    )
                }
            }
        }
    ) {

        // =================================================
        // EMPTY STATE
        // =================================================

        if (visibleEducationItems.isEmpty()) {

            EducationEmptyState(
                onAddEducationClick =
                    onAddEducationClick
            )

        } else {

            // =================================================
            // EDUCATION CARDS
            // =================================================

            Column(
                modifier =
                    Modifier.fillMaxWidth(),

                verticalArrangement =
                    Arrangement.spacedBy(14.dp)
            ) {

                visibleEducationItems.forEach { education ->

                    EducationCard(

                        education =
                            education,

                        // -------------------------------------
                        // Card click
                        // -------------------------------------

                        onClick = {

                            onEducationClick(
                                education
                            )
                        },

                        // -------------------------------------
                        // Document View
                        // -------------------------------------

                        onDocumentClick = { documentId ->

                            onDocumentClick(
                                documentId
                            )
                        },

                        // -------------------------------------
                        // Update
                        // -------------------------------------

                        onUpdateClick = {

                            onUpdateEducationClick(
                                education
                            )
                        },

                        // -------------------------------------
                        // Delete
                        // -------------------------------------

                        onDeleteClick = {

                            onDeleteEducationClick(
                                education
                            )
                        }
                    )
                }
            }
        }
    }
}


// =============================================================================
// Premium Empty Education State
// =============================================================================

@Composable
private fun EducationEmptyState(
    onAddEducationClick: () -> Unit,
    modifier: Modifier = Modifier
) {

    Box(
        modifier = modifier
            .fillMaxWidth()
            .clip(
                RoundedCornerShape(20.dp)
            )
            .background(
                PureWhite
            )
            .border(
                1.dp,
                LightBorder,
                RoundedCornerShape(20.dp)
            )
            .padding(28.dp),

        contentAlignment =
            Alignment.Center
    ) {

        Column(
            horizontalAlignment =
                Alignment.CenterHorizontally,

            verticalArrangement =
                Arrangement.Center
        ) {

            // =================================================
            // Icon
            // =================================================

            Box(
                modifier = Modifier
                    .size(64.dp)
                    .clip(CircleShape)
                    .background(
                        Color(0xFFE0F7FA)
                            .copy(alpha = 0.7f)
                    ),

                contentAlignment =
                    Alignment.Center
            ) {

                Icon(
                    imageVector =
                        Icons.Outlined.School,

                    contentDescription =
                        null,

                    tint =
                        DarkAquaSecondary,

                    modifier =
                        Modifier.size(32.dp)
                )
            }


            Spacer(
                modifier =
                    Modifier.height(16.dp)
            )


            // =================================================
            // Title
            // =================================================

            Text(
                text =
                    "No education details added yet",

                style =
                    MaterialTheme.typography.titleMedium
                        .copy(
                            fontWeight =
                                FontWeight.Bold,

                            fontSize =
                                17.sp
                        ),

                color =
                    DarkText,

                textAlign =
                    TextAlign.Center
            )


            Spacer(
                modifier =
                    Modifier.height(6.dp)
            )


            // =================================================
            // Description
            // =================================================

            Text(
                text =
                    "Add your degrees, certifications, and academic accomplishments to highlight your qualifications.",

                style =
                    MaterialTheme.typography.bodySmall
                        .copy(
                            fontSize =
                                13.sp,

                            lineHeight =
                                19.sp
                        ),

                color =
                    MutedText,

                textAlign =
                    TextAlign.Center,

                modifier =
                    Modifier.padding(
                        horizontal = 8.dp
                    )
            )


            Spacer(
                modifier =
                    Modifier.height(20.dp)
            )


            // =================================================
            // Add Education Button
            // =================================================

            Box(
                modifier = Modifier
                    .shadow(
                        elevation = 10.dp,
                        shape =
                            RoundedCornerShape(50.dp),
                        ambientColor =
                            DarkAquaPrimary
                                .copy(alpha = 0.35f),
                        spotColor =
                            DarkAquaSecondary
                                .copy(alpha = 0.45f)
                    )
                    .clip(
                        RoundedCornerShape(50.dp)
                    )
                    .background(
                        DarkAquaGradient
                    )
                    .clickable {
                        onAddEducationClick()
                    }
                    .padding(
                        horizontal = 24.dp,
                        vertical = 12.dp
                    ),

                contentAlignment =
                    Alignment.Center
            ) {

                Row(
                    verticalAlignment =
                        Alignment.CenterVertically,

                    horizontalArrangement =
                        Arrangement.Center
                ) {

                    Icon(
                        imageVector =
                            Icons.Default.Add,

                        contentDescription =
                            "Add Education",

                        tint =
                            PureWhite,

                        modifier =
                            Modifier.size(18.dp)
                    )

                    Spacer(
                        modifier =
                            Modifier.width(8.dp)
                    )

                    Text(
                        text =
                            "Add Education",

                        style =
                            MaterialTheme.typography
                                .labelLarge
                                .copy(
                                    fontWeight =
                                        FontWeight.Bold,

                                    fontSize =
                                        14.sp
                                ),

                        color =
                            PureWhite
                    )
                }
            }
        }
    }
}