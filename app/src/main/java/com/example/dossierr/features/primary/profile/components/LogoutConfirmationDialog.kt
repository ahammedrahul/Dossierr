package com.example.dossierr.features.primary.profile.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

private val DarkAqua = Color(0xFF00796B) // Dark Aqua

@Composable
fun LogoutConfirmationDialog(
    isLoading: Boolean,
    onDismiss: () -> Unit,
    onLogout: () -> Unit
) {

    AlertDialog(

        containerColor = MaterialTheme.colorScheme.surface,
        titleContentColor = MaterialTheme.colorScheme.onSurface,
        textContentColor = MaterialTheme.colorScheme.onSurface,

        // Prevent closing while logout is running
        onDismissRequest = {
            if (!isLoading) {
                onDismiss()
            }
        },

        title = {
            Text(
                text = "Log out",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )
        },

        text = {

            if (isLoading) {

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 12.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {

                    CircularProgressIndicator(
                        color = DarkAqua,
                        strokeWidth = 3.dp
                    )

                    Text(
                        text = "Logging out...",
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurface,
                        fontWeight = FontWeight.Medium
                    )

                    Text(
                        text = "Please wait.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

            } else {

                Text(
                    text = "Are you sure?",
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
        },

        dismissButton = {

            if (!isLoading) {

                OutlinedButton(
                    onClick = onDismiss
                ) {
                    Text(
                        text = "Back",
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            }
        },

        confirmButton = {

            if (!isLoading) {

                TextButton(
                    onClick = onLogout
                ) {
                    Text(
                        text = "Yes, Log out",
                        color = DarkAqua,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        }
    )
}