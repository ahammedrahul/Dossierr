package com.example.dossierr.features.splash

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.dossierr.app.navigation.Destination
import com.example.dossierr.domain.model.User
import com.example.dossierr.domain.repository.AuthRepository
import com.example.dossierr.domain.repository.UserRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class SplashViewModel @Inject constructor(
    private val authRepository: AuthRepository,
    private val userRepository: UserRepository
) : ViewModel() {

    private val _uiState =
        MutableStateFlow(
            SplashUiState()
        )

    val uiState: StateFlow<SplashUiState> =
        _uiState.asStateFlow()

    init {
        initializeApp()
    }

    // =================================================
    // Initialize Application
    // =================================================

    private fun initializeApp() {

        viewModelScope.launch {

            // Keep splash visible while the animation plays.
            delay(1800)

            // Give Supabase Auth a short window to restore
            // the locally persisted session on a cold start.
            val authenticatedUser =
                waitForAuthenticatedUser()

            val destination =
                determineDestination(
                    authenticatedUser = authenticatedUser
                )

            _uiState.update { currentState ->

                currentState.copy(
                    isLoading = false,
                    destination = destination
                )
            }
        }
    }

    // =================================================
    // Wait For Persisted Session
    // =================================================

    /**
     * Supabase Auth restores the previously saved session
     * from local storage when the application starts.
     *
     * On some cold starts the session may not be available
     * immediately when SplashViewModel is created.
     *
     * We therefore give session restoration a short window
     * before deciding that the user is logged out.
     */
    private suspend fun waitForAuthenticatedUser(): User? {

        // Check immediately first.
        authRepository
            .getCurrentUser()
            ?.let { user ->

                return user
            }

        // Retry for approximately 2 seconds.
        repeat(10) {

            delay(200)

            authRepository
                .getCurrentUser()
                ?.let { user ->

                    return user
                }
        }

        return null
    }

    // =================================================
    // Determine Startup Destination
    // =================================================

    private suspend fun determineDestination(
        authenticatedUser: User?
    ): Destination {

        // =================================================
        // 1. Check Authentication
        // =================================================

        if (
            !authRepository.isLoggedIn() ||
            authenticatedUser == null
        ) {

            // Start unauthenticated users on Login, where they can
            // choose to register or sign in.
            return Destination.Login
        }

        // =================================================
        // 2. Check Whether Profile Exists
        // =================================================

        val profileExistsResult =
            userRepository.userExists(
                userId = authenticatedUser.id
            )

        val profileExists =
            profileExistsResult.getOrElse {
                // A profile lookup failure must not send an authenticated
                // user into onboarding as if no profile existed.
                return Destination.Login
            }

        // =================================================
        // 3. Select Destination
        // =================================================

        return if (profileExists) {

            // Logged-in user with an existing profile.

            Destination.Main

        } else {

            // Logged-in user who has not completed
            // profile onboarding yet.

            Destination.Onboarding
        }
    }
}