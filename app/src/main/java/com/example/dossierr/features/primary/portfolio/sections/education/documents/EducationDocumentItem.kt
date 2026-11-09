package com.example.dossierr.features.primary.portfolio.sections.education.documents

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material.icons.outlined.Visibility
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.dossierr.domain.model.EducationDocument

/**
 * Displays one education document.
 *
 * Examples:
 *
 * - Marksheet
 * - Certificate
 * - Transcript
 * - Other
 *
 * The actual document is not displayed here.
 * This component only provides the document
 * information and a View action.
 */
@Composable
fun EducationDocumentItem(
    document: EducationDocument,
    onViewClick: () -> Unit,
    modifier: Modifier = Modifier
) {

    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(
                horizontal = 4.dp,
                vertical = 2.dp
            ),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement =
            Arrangement.SpaceBetween
    ) {

        // =============================================
        // Document Information
        // =============================================

        Row(
            modifier = Modifier.weight(1f),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement =
                Arrangement.spacedBy(8.dp)
        ) {

            Icon(
                imageVector =
                    Icons.Outlined.Description,
                contentDescription = null,
                tint = Color(0xFF007C8A)
            )

            Text(
                text = document.title.ifBlank {
                    document.type.displayName
                },
                color = MaterialTheme.colorScheme.onSurface,
                fontWeight = FontWeight.Medium
            )
        }

        // =============================================
        // View Button
        // =============================================

        IconButton(
            onClick = onViewClick
        ) {

            Icon(
                imageVector =
                    Icons.Outlined.Visibility,
                contentDescription = "View ${document.title}",
                tint = MaterialTheme.colorScheme.onSurface
            )
        }
    }
}