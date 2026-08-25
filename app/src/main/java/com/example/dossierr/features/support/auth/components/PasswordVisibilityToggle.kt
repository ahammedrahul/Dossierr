package com.example.dossierr.features.support.auth.components

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Visibility
import androidx.compose.material.icons.outlined.VisibilityOff
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.runtime.Composable

@Composable
fun PasswordVisibilityToggle(
    visible: Boolean,
    onToggle: () -> Unit
) {

    IconButton(
        onClick = onToggle
    ) {

        Icon(
            imageVector = if (visible)
                Icons.Outlined.VisibilityOff
            else
                Icons.Outlined.Visibility,
            contentDescription = null
        )

    }

}