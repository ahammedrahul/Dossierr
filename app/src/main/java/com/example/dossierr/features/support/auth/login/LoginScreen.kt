package com.example.dossierr.features.support.auth.login

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.dossierr.features.support.auth.components.AuthFeedbackCard
import com.example.dossierr.features.support.auth.login.components.LoginFooter
import com.example.dossierr.features.support.auth.login.components.LoginForm
import com.example.dossierr.features.support.auth.login.components.LoginHeader
import com.example.dossierr.features.support.auth.login.components.SocialLoginButtons
import kotlinx.coroutines.delay

@Composable
fun LoginScreen(
    onRegisterClick: () -> Unit = {},
    onForgotPasswordClick: () -> Unit = {},
    onNavigateToMain: () -> Unit = {},
    onNavigateToOnboarding: () -> Unit = {},
    viewModel: LoginViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(uiState.errorMessage) {
        if (!uiState.errorMessage.isNullOrBlank()) {
            delay(3500)
            viewModel.clearErrorMessage()
        }
    }

    LaunchedEffect(uiState.loginDestination) {
        when (uiState.loginDestination) {
            LoginDestination.MAIN -> {
                viewModel.onNavigationHandled()
                onNavigateToMain()
            }
            LoginDestination.ONBOARDING -> {
                viewModel.onNavigationHandled()
                onNavigateToOnboarding()
            }
            null -> Unit
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .statusBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 24.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        LoginHeader()

        LoginForm(
            email = uiState.email,
            password = uiState.password,
            passwordVisible = uiState.isPasswordVisible,
            emailError = uiState.emailError,
            passwordError = uiState.passwordError,
            onEmailChange = viewModel::onEmailChange,
            onPasswordChange = viewModel::onPasswordChange,
            onTogglePasswordVisibility = viewModel::togglePasswordVisibility,
            onForgotPasswordClick = onForgotPasswordClick,
            onLoginClick = viewModel::login,
            loading = uiState.isLoading
        )

        SocialLoginButtons(
            onGoogleClick = viewModel::signInWithGoogle,
            loading = uiState.isLoading
        )

        uiState.successMessage?.let { message ->
            AuthFeedbackCard(message = message, isError = false)
        }
        uiState.errorMessage?.let { message ->
            AuthFeedbackCard(message = message, isError = true)
        }

        LoginFooter(onRegisterClick = onRegisterClick)
    }
}
