package com.example.dossierr.features.support.auth.login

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
import com.example.dossierr.features.support.auth.login.components.LoginForm
import com.example.dossierr.features.support.auth.login.components.LoginHeader
import com.example.dossierr.features.support.auth.login.components.SocialLoginButtons

@Composable
fun LoginScreen(
    onRegisterClick: () -> Unit = {},
    onForgotPasswordClick: () -> Unit = {},

    // Existing user with completed profile.
    onNavigateToMain: () -> Unit = {},

    // New user without a completed profile.
    onNavigateToOnboarding: () -> Unit = {},

    viewModel: LoginViewModel = hiltViewModel()
) {

    val uiState by
    viewModel.uiState.collectAsStateWithLifecycle()

    // =================================================
    // Handle Login Navigation
    // =================================================

    LaunchedEffect(
        uiState.loginDestination
    ) {

        when (
            uiState.loginDestination
        ) {

            LoginDestination.MAIN -> {

                // Clear the navigation event first.
                viewModel.onNavigationHandled()

                // Existing user goes directly to Main.
                onNavigateToMain()
            }

            LoginDestination.ONBOARDING -> {

                // Clear the navigation event first.
                viewModel.onNavigationHandled()

                // New user must create their profile.
                onNavigateToOnboarding()
            }

            null -> {
                // No navigation required.
            }
        }
    }

    // =================================================
    // Screen Content
    // =================================================

    Column(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .verticalScroll(
                rememberScrollState()
            )
            .padding(
                horizontal = 24.dp,
                vertical = 12.dp
            ),
        verticalArrangement =
            Arrangement.spacedBy(12.dp)
    ) {

        // =================================================
        // Header
        // =================================================

        LoginHeader()

        // =================================================
        // Login Form
        // =================================================

        LoginForm(
            email =
                uiState.email,

            password =
                uiState.password,

            passwordVisible =
                uiState.isPasswordVisible,

            emailError =
                uiState.emailError,

            passwordError =
                uiState.passwordError,

            onEmailChange =
                viewModel::onEmailChange,

            onPasswordChange =
                viewModel::onPasswordChange,

            onTogglePasswordVisibility =
                viewModel::togglePasswordVisibility,

            onForgotPasswordClick =
                onForgotPasswordClick,

            onLoginClick =
                viewModel::login,

            loading =
                uiState.isLoading
        )

        // =================================================
        // Login Error
        // =================================================

        uiState.errorMessage?.let { errorMessage ->

            Text(
                text = errorMessage,
                color =
                    MaterialTheme.colorScheme.error,
                style =
                    MaterialTheme.typography.bodyMedium
            )
        }

        // =================================================
        // Social Login
        // =================================================

        SocialLoginButtons(
            onGoogleClick = {
                // TODO:
                // Google Sign In will eventually need
                // the same profile-existence check.
            }
        )

        // =================================================
        // Register
        // =================================================

        LoginFooter(
            onRegisterClick =
                onRegisterClick
        )
    }
}