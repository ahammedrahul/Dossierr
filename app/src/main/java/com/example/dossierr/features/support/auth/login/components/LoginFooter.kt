
package com.example.dossierr.features.support.auth.login.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color

@Composable
fun LoginFooter(
    onRegisterClick: () -> Unit
) {

    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {

        Row(
            verticalAlignment = Alignment.CenterVertically
        ) {

            Text(
                text = "Don't have an account?",
                color = Color(0xFF000000)
            )

            TextButton(
                onClick = onRegisterClick
            ) {
                Text(
                    text = "Create Account",
                    color = Color(0xFF1976D2)
                )
            }
        }

        Text(
            text = "By continuing you agree to our Terms & Privacy Policy.",
            style = MaterialTheme.typography.bodySmall,
            color = Color.Black
        )
    }
}

