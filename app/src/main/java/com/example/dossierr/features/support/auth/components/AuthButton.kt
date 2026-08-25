package com.example.dossierr.features.support.auth.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

@Composable
fun AuthButton(
    text: String,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    loading: Boolean = false,
    onClick: () -> Unit
) {
    // Define your Aqua to Dark gradient colors
    val gradientColors = if (enabled && !loading) {
        listOf(
            Color(0xFF00F5D4), // Bright Aqua
            Color(0xFF005F73), // Dark Teal/Blue-Green
            Color(0xFF0F172A)  // Very Dark Slate
        )
    } else {
        // Disabled state colors
        listOf(
            Color(0xFF94A3B8),
            Color(0xFF475569)
        )
    }

    Button(
        modifier = modifier
            .fillMaxWidth()
            .height(56.dp)
            .background(
                brush = Brush.linearGradient(colors = gradientColors),
                shape = MaterialTheme.shapes.large
            ),
        enabled = enabled && !loading,
        onClick = onClick,
        shape = MaterialTheme.shapes.large,
        // Set background to transparent so the modifier gradient shows through
        colors = ButtonDefaults.buttonColors(
            containerColor = Color.Transparent,
            disabledContainerColor = Color.Transparent,
            contentColor = Color.White,
            disabledContentColor = Color.LightGray
        ),
        // Remove default padding/elevation behavior that might clip the gradient
        contentPadding = androidx.compose.foundation.layout.PaddingValues(0.dp)
    ) {
        Box(
            modifier = Modifier.fillMaxWidth(),
            contentAlignment = Alignment.Center
        ) {
            if (loading) {
                CircularProgressIndicator(
                    color = Color.White,
                    strokeWidth = 2.dp
                )
            } else {
                Text(
                    text = text,
                    style = MaterialTheme.typography.titleMedium
                )
            }
        }
    }
}