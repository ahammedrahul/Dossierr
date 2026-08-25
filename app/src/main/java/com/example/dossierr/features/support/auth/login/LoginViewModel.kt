package com.example.dossierr.features.support.auth.login

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.dossierr.domain.repository.AuthRepository
import com.example.dossierr.domain.repository.UserRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class LoginViewModel @Inject constructor(
    private val authRepository: AuthRepository,
    private val userRepository: UserRepository
) : ViewModel() {

    private val _uiState =
        MutableStateFlow(LoginUiState())

    val uiState: StateFlow<LoginUiState> =
        _uiState.asStateFlow()

    // =================================================
    // Email
    // =================================================

    fun onEmailChange(
        email: String
    ) {

        _uiState.update { currentState ->
            currentState.copy(
                email = email,
                emailError = null,
                errorMessage = null
            )
        }
    }

    // =================================================
    // Password
    // =================================================

    fun onPasswordChange(
        password: String
    ) {

        _uiState.update { currentState ->
            currentState.copy(
                password = password,
                passwordError = null,
                errorMessage = null
            )
        }
    }

    // =================================================
    // Password Visibility
    // =================================================

    fun togglePasswordVisibility() {

        _uiState.update { currentState ->
            currentState.copy(
                isPasswordVisible =
                    !currentState.isPasswordVisible
            )
        }
    }

    // =================================================
    // Login
    // =================================================

    fun login() {

        val email =
            _uiState.value.email.trim()

        val password =
            _uiState.value.password

        // =================================================
        // Clear Previous Errors
        // =================================================

        _uiState.update { currentState ->
            currentState.copy(
                emailError = null,
                passwordError = null,
                errorMessage = null,
                loginDestination = null
            )
        }

        // =================================================
        // Email Validation
        // =================================================

        if (email.isBlank()) {

            _uiState.update { currentState ->
                currentState.copy(
                    emailError =
                        "Email is required"
                )
            }

            return
        }

        // =================================================
        // Password Validation
        // =================================================

        if (password.isBlank()) {

            _uiState.update { currentState ->
                currentState.copy(
                    passwordError =
                        "Password is required"
                )
            }

            return
        }

        // =================================================
        // Perform Login
        // =================================================

        viewModelScope.launch {

            _uiState.update { currentState ->
                currentState.copy(
                    isLoading = true,
                    errorMessage = null
                )
            }

            // =============================================
            // Authenticate User
            // =============================================

            val loginResult =
                authRepository.login(
                    email = email,
                    password = password
                )

            loginResult.fold(

                // =========================================
                // Login Successful
                // =========================================

                onSuccess = { authenticatedUser ->

                    // Check whether this authenticated user
                    // already has a profile in public.users.

                    val profileExistsResult =
                        userRepository.userExists(
                            userId =
                                authenticatedUser.id
                        )

                    profileExistsResult.fold(

                        // =================================
                        // Profile Check Successful
                        // =================================

                        onSuccess = { profileExists ->

                            val destination =
                                if (profileExists) {

                                    // Existing user.
                                    //
                                    // Profile already exists,
                                    // so onboarding is skipped.

                                    LoginDestination.MAIN

                                } else {

                                    // New authenticated user.
                                    //
                                    // No profile exists yet,
                                    // so onboarding is required.

                                    LoginDestination.ONBOARDING
                                }

                            _uiState.update { currentState ->
                                currentState.copy(
                                    isLoading = false,
                                    loginDestination =
                                        destination,
                                    errorMessage = null
                                )
                            }
                        },

                        // =================================
                        // Profile Check Failed
                        // =================================

                        onFailure = { exception ->

                            _uiState.update { currentState ->
                                currentState.copy(
                                    isLoading = false,
                                    loginDestination = null,
                                    errorMessage =
                                        exception.message
                                            ?: "Unable to check your profile. Please try again."
                                )
                            }
                        }
                    )
                },

                // =========================================
                // Login Failed
                // =========================================

                onFailure = { exception ->

                    _uiState.update { currentState ->
                        currentState.copy(
                            isLoading = false,
                            loginDestination = null,
                            errorMessage =
                                exception.message
                                    ?: "Login failed. Please try again."
                        )
                    }
                }
            )
        }
    }

    // =================================================
    // Navigation Handled
    // =================================================

    /**
     * Clears the navigation destination after
     * LoginScreen handles the navigation event.
     *
     * This prevents navigation from firing again
     * because of recomposition.
     */
    fun onNavigationHandled() {

        _uiState.update { currentState ->
            currentState.copy(
                loginDestination = null
            )
        }
    }
}