package com.example.dossierr.features.support.auth.resetpassword

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.dossierr.R
import com.example.dossierr.features.support.auth.components.AuthButton
import com.example.dossierr.features.support.auth.components.AuthTextField
import com.example.dossierr.features.support.auth.components.PasswordVisibilityToggle

@Composable
fun ResetPasswordScreen(

    onBackToLogin: () -> Unit = {},

    viewModel: ResetPasswordViewModel = hiltViewModel()

) {

    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .statusBarsPadding()
            .verticalScroll(
                rememberScrollState()
            )
            .padding(horizontal = 24.dp, vertical = 20.dp),

        verticalArrangement = Arrangement.spacedBy(20.dp)
    ) {

        Text(
            text = stringResource(R.string.reset_password),
            style = MaterialTheme.typography.headlineMedium
        )

        Text(
            text = stringResource(R.string.reset_password_description),
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        AuthTextField(
            value = uiState.password,
            onValueChange = viewModel::onPasswordChange,
            label = stringResource(R.string.password),
            placeholder = stringResource(R.string.enter_password),
            error = uiState.passwordError,
            visualTransformation =
                if (uiState.isPasswordVisible)
                    VisualTransformation.None
                else
                    PasswordVisualTransformation(),
            trailingIcon = {
                PasswordVisibilityToggle(
                    visible = uiState.isPasswordVisible,
                    onToggle = viewModel::togglePasswordVisibility
                )
            }
        )

        AuthTextField(
            value = uiState.confirmPassword,
            onValueChange = viewModel::onConfirmPasswordChange,
            label = stringResource(R.string.confirm_password),
            placeholder = stringResource(R.string.enter_confirm_password),
            error = uiState.confirmPasswordError,
            visualTransformation =
                if (uiState.isConfirmPasswordVisible)
                    VisualTransformation.None
                else
                    PasswordVisualTransformation(),
            trailingIcon = {
                PasswordVisibilityToggle(
                    visible = uiState.isConfirmPasswordVisible,
                    onToggle = viewModel::toggleConfirmPasswordVisibility
                )
            }
        )

        AuthButton(
            text = stringResource(R.string.reset_password),
            loading = uiState.isLoading,
            onClick = viewModel::resetPassword
        )

        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {

            TextButton(
                onClick = onBackToLogin
            ) {

                Text(
                    text = stringResource(R.string.back_to_login)
                )

            }

        }

    }

}