package com.example.dossierr.features.support.auth.verifyemail

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Email
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.dossierr.R
import com.example.dossierr.features.support.auth.components.AuthButton

@Composable
fun VerifyEmailScreen(

    onContinue: () -> Unit = {},

    onBackToLogin: () -> Unit = {},

    viewModel: VerifyEmailViewModel = hiltViewModel()

) {

    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(Unit) {
        viewModel.checkVerificationStatus()
    }

    // Navigate only after Supabase confirms verification
    LaunchedEffect(uiState.isVerified) {
        if (uiState.isVerified) {
            onContinue()
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .statusBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(
                horizontal = 24.dp,
                vertical = 20.dp
            ),

        horizontalAlignment = Alignment.CenterHorizontally,

        verticalArrangement = Arrangement.spacedBy(24.dp)
    ) {

        Icon(
            imageVector = Icons.Outlined.Email,
            contentDescription = null,
            modifier = Modifier.padding(top = 32.dp)
        )

        Text(
            text = stringResource(R.string.verify_email),
            style = MaterialTheme.typography.headlineMedium
        )

        Text(
            text = stringResource(
                R.string.verify_email_description
            ),
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center
        )

        AuthButton(
            text = stringResource(R.string.i_verified),
            loading = false,
            onClick = onContinue
        )

        // Show verification error
        uiState.errorMessage?.let { error ->

            Text(
                text = error,
                color = MaterialTheme.colorScheme.error,
                style = MaterialTheme.typography.bodyMedium,
                textAlign = TextAlign.Center
            )
        }

        // Show success message
        uiState.successMessage?.let { message ->

            Text(
                text = message,
                color = MaterialTheme.colorScheme.primary,
                style = MaterialTheme.typography.bodyMedium,
                textAlign = TextAlign.Center
            )
        }

        OutlinedButton(
            modifier = Modifier.fillMaxWidth(),
            enabled = !uiState.isLoading,
            onClick = viewModel::resendVerificationEmail
        ) {

            Text(
                text = stringResource(R.string.resend_email)
            )
        }

        TextButton(
            enabled = !uiState.isLoading,
            onClick = onBackToLogin
        ) {

            Text(
                text = stringResource(R.string.back_to_login)
            )
        }
    }
}