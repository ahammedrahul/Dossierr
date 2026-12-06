package com.example.dossierr.features.primary.home.components

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.OpenInNew
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.example.dossierr.features.primary.home.HomeProjectUiModel

@Composable
fun ProjectDetailsDialog(project: HomeProjectUiModel, onDismiss: () -> Unit) {
    val work = project.work
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(work.title) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(work.detailedDescription?.takeIf(String::isNotBlank) ?: work.shortDescription.orEmpty())
                if (work.technologies.isNotEmpty()) Text(work.technologies.joinToString(" · "), color = MaterialTheme.colorScheme.primary)
                if (!work.workLink.isNullOrBlank()) {
                    val context = LocalContext.current
                    TextButton(onClick = {
                        runCatching {
                            context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(work.workLink)))
                        }
                    }) {
                        Icon(Icons.Outlined.OpenInNew, contentDescription = null)
                        Text(work.workLinkTitle?.ifBlank { "View work" } ?: "View work")
                    }
                }
            }
        },
        confirmButton = { TextButton(onClick = onDismiss) { Text("Close") } }
    )
}
