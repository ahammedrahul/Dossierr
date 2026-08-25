package com.example.dossierr.features.support.auth.register

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.dossierr.features.support.auth.login.components.LoginFooter
import com.example.dossierr.features.support.auth.register.components.RegisterFooter
import com.example.dossierr.features.support.auth.register.components.RegisterForm
import com.example.dossierr.features.support.auth.register.components.RegisterHeader

@Composable
fun RegisterScreen(

    onLoginClick: () -> Unit = {},

    onRegistrationSuccess: () -> Unit = {},

    viewModel: RegisterViewModel = hiltViewModel()

) {

    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(uiState.isRegistrationSuccessful) {

        if (uiState.isRegistrationSuccessful) {
            onRegistrationSuccess()
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(
                horizontal = 24.dp,
                vertical = 20.dp
            ),

        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {

        RegisterHeader()

        RegisterForm(
            fullName = uiState.fullName,
            email = uiState.email,
            password = uiState.password,
            confirmPassword = uiState.confirmPassword,
            passwordVisible = uiState.isPasswordVisible,
            confirmPasswordVisible = uiState.isConfirmPasswordVisible,
            loading = uiState.isLoading,

            onFullNameChange = viewModel::onFullNameChange,
            onEmailChange = viewModel::onEmailChange,
            onPasswordChange = viewModel::onPasswordChange,
            onConfirmPasswordChange = viewModel::onConfirmPasswordChange,

            onTogglePasswordVisibility =
                viewModel::togglePasswordVisibility,

            onToggleConfirmPasswordVisibility =
                viewModel::toggleConfirmPasswordVisibility,

            onRegisterClick = viewModel::register
        )

        uiState.errorMessage?.let { error ->

            Text(
                text = error,
                color = MaterialTheme.colorScheme.error,
                style = MaterialTheme.typography.bodyMedium
            )
        }

        RegisterFooter(
            onLoginClick = onLoginClick
        )
    }
}