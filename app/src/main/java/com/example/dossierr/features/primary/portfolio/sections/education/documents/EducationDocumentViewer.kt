package com.example.dossierr.features.primary.portfolio.sections.education.documents

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

/**
 * Displays an education document to the user.
 *
 * This viewer is responsible only for the UI
 * surrounding the document.
 *
 * The actual document rendering can later support:
 *
 * - Images
 * - PDFs
 * - Other supported document formats
 *
 * The document URL is supplied by the caller.
 */
@Composable
fun EducationDocumentViewer(
    documentTitle: String,
    documentUrl: String,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier
) {

    AlertDialog(
        onDismissRequest = onDismiss,
        modifier = modifier,
        title = {

            Text(
                text = documentTitle.ifBlank {
                    "Education Document"
                }
            )
        },
        text = {

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(
                        vertical = 8.dp
                    ),
                horizontalAlignment =
                    Alignment.CenterHorizontally,
                verticalArrangement =
                    Arrangement.spacedBy(12.dp)
            ) {

                /*
                 * Document rendering will be added here.
                 *
                 * Image:
                 *     AsyncImage(...)
                 *
                 * PDF:
                 *     PDF viewer / Android PDF renderer
                 *
                 * We intentionally keep this separate
                 * from EducationDocumentItem.
                 */

                Text(
                    text = documentUrl,
                    style =
                        MaterialTheme.typography.bodySmall,
                    color = Color(0xFF555555)
                )
            }
        },
        confirmButton = {

            TextButton(
                onClick = onDismiss
            ) {

                Text(
                    text = "Close"
                )
            }
        }
    )
}