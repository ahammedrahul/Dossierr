package com.example.dossierr.features.support.auth.register

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.dossierr.data.remote.supabase.auth.SupabaseAuthDataSource
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class RegisterViewModel @Inject constructor(
    private val authDataSource: SupabaseAuthDataSource
) : ViewModel() {

    private val _uiState =
        MutableStateFlow(RegisterUiState())

    val uiState: StateFlow<RegisterUiState> =
        _uiState.asStateFlow()

    // =================================================
    // Full Name
    // =================================================

    fun onFullNameChange(value: String) {

        _uiState.update {
            it.copy(
                fullName = value,
                fullNameError = null,
                errorMessage = null
            )
        }
    }

    // =================================================
    // Email
    // =================================================

    fun onEmailChange(value: String) {

        _uiState.update {
            it.copy(
                email = value,
                emailError = null,
                errorMessage = null
            )
        }
    }

    // =================================================
    // Password
    // =================================================

    fun onPasswordChange(value: String) {

        _uiState.update {
            it.copy(
                password = value,
                passwordError = null,
                errorMessage = null
            )
        }
    }

    // =================================================
    // Confirm Password
    // =================================================

    fun onConfirmPasswordChange(value: String) {

        _uiState.update {
            it.copy(
                confirmPassword = value,
                confirmPasswordError = null,
                errorMessage = null
            )
        }
    }

    // =================================================
    // Password Visibility
    // =================================================

    fun togglePasswordVisibility() {

        _uiState.update {
            it.copy(
                isPasswordVisible =
                    !it.isPasswordVisible
            )
        }
    }

    fun toggleConfirmPasswordVisibility() {

        _uiState.update {
            it.copy(
                isConfirmPasswordVisible =
                    !it.isConfirmPasswordVisible
            )
        }
    }

    // =================================================
    // Register
    // =================================================

    fun register() {

        val state = _uiState.value

        val fullName =
            state.fullName.trim()

        val email =
            state.email.trim()

        val password =
            state.password

        val confirmPassword =
            state.confirmPassword

        // =================================================
        // Clear Previous Errors
        // =================================================

        _uiState.update {
            it.copy(
                fullNameError = null,
                emailError = null,
                passwordError = null,
                confirmPasswordError = null,
                errorMessage = null
            )
        }

        // =================================================
        // Full Name Validation
        // =================================================

        if (fullName.isBlank()) {

            _uiState.update {
                it.copy(
                    fullNameError =
                        "Full name is required"
                )
            }

            return
        }

        // =================================================
        // Email Validation
        // =================================================

        if (email.isBlank()) {

            _uiState.update {
                it.copy(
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

            _uiState.update {
                it.copy(
                    passwordError =
                        "Password is required"
                )
            }

            return
        }

        if (password.length < 6) {

            _uiState.update {
                it.copy(
                    passwordError =
                        "Password must be at least 6 characters"
                )
            }

            return
        }

        // =================================================
        // Confirm Password Validation
        // =================================================

        if (confirmPassword.isBlank()) {

            _uiState.update {
                it.copy(
                    confirmPasswordError =
                        "Please confirm your password"
                )
            }

            return
        }

        if (password != confirmPassword) {

            _uiState.update {
                it.copy(
                    confirmPasswordError =
                        "Passwords do not match"
                )
            }

            return
        }

        // =================================================
        // Supabase Registration
        // =================================================

        viewModelScope.launch {

            _uiState.update {
                it.copy(
                    isLoading = true,
                    errorMessage = null
                )
            }

            try {

                authDataSource.register(
                    fullName = fullName,
                    email = email,
                    password = password
                )

                _uiState.update {
                    it.copy(
                        isLoading = false,
                        isRegistrationSuccessful = true
                    )
                }

            } catch (exception: Exception) {

                val rawMessage =
                    exception.message.orEmpty()

                val userMessage =
                    when {

                        rawMessage.contains(
                            "over_email_send_rate_limit",
                            ignoreCase = true
                        ) ||
                                rawMessage.contains(
                                    "email rate limit exceeded",
                                    ignoreCase = true
                                ) -> {

                            "Too many verification emails were requested. Please wait a while and try again."
                        }

                        rawMessage.contains(
                            "user already registered",
                            ignoreCase = true
                        ) -> {

                            "An account with this email already exists. Please sign in instead."
                        }

                        rawMessage.contains(
                            "invalid email",
                            ignoreCase = true
                        ) -> {

                            "Please enter a valid email address."
                        }

                        rawMessage.contains(
                            "network",
                            ignoreCase = true
                        ) -> {

                            "Unable to connect. Please check your internet connection."
                        }

                        else -> {

                            "Registration failed. Please try again."
                        }
                    }

                _uiState.update {
                    it.copy(
                        isLoading = false,
                        errorMessage = userMessage
                    )
                }
            }
        }
    }
}