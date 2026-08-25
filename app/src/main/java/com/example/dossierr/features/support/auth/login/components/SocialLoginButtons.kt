package com.example.dossierr.features.support.auth.login.components

import androidx.compose.foundation.layout.*
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier

@Composable
fun SocialLoginButtons(

    onGoogleClick: () -> Unit

) {

    OutlinedButton(
        modifier = Modifier.fillMaxWidth(),
        onClick = onGoogleClick
    ) {

        Text("Continue with Google")

    }

}