
package com.example.dossierr.features.support.auth.register

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.dossierr.data.remote.supabase.auth.SupabaseAuthDataSource
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.Locale
import javax.inject.Inject

@HiltViewModel
class RegisterViewModel @Inject constructor(
    private val authDataSource: SupabaseAuthDataSource
) : ViewModel() {

    private val _uiState = MutableStateFlow(RegisterUiState())
    val uiState: StateFlow<RegisterUiState> = _uiState.asStateFlow()

    fun onFullNameChange(value: String) {
        _uiState.update {
            it.copy(
                fullName = value,
                fullNameError = null,
                errorMessage = null
            )
        }
    }

    fun onEmailChange(value: String) {
        _uiState.update {
            it.copy(
                email = value,
                emailError = null,
                errorMessage = null,
                successMessage = null
            )
        }
    }

    fun onPasswordChange(value: String) {
        _uiState.update {
            it.copy(
                password = value,
                passwordError = null,
                errorMessage = null
            )
        }
    }

    fun onConfirmPasswordChange(value: String) {
        _uiState.update {
            it.copy(
                confirmPassword = value,
                confirmPasswordError = null,
                errorMessage = null
            )
        }
    }

    fun togglePasswordVisibility() {
        _uiState.update {
            it.copy(isPasswordVisible = !it.isPasswordVisible)
        }
    }

    fun toggleConfirmPasswordVisibility() {
        _uiState.update {
            it.copy(
                isConfirmPasswordVisible = !it.isConfirmPasswordVisible
            )
        }
    }

    fun register() {
        // Prevent repeated submissions after completion or while a request is running.
        if (_uiState.value.isLoading || _uiState.value.isRegistrationSuccessful) return

        val state = _uiState.value
        val fullName = state.fullName.trim()
        val email = state.email.trim().lowercase(Locale.ROOT)
        val password = state.password
        val confirmPassword = state.confirmPassword

        _uiState.update {
            it.copy(
                fullNameError = null,
                emailError = null,
                passwordError = null,
                confirmPasswordError = null,
                errorMessage = null
            )
        }

        // Full name validation
        if (fullName.isBlank()) {
            _uiState.update {
                it.copy(fullNameError = "Full name is required.")
            }
            return
        }

        if (fullName.length > 100) {
            _uiState.update {
                it.copy(fullNameError = "Full name must be 100 characters or fewer.")
            }
            return
        }

        // Email validation
        if (email.isBlank()) {
            _uiState.update {
                it.copy(emailError = "Email is required.")
            }
            return
        }

        if (!isValidEmail(email)) {
            _uiState.update {
                it.copy(emailError = "Enter a valid Gmail address (name@gmail.com).")
            }
            return
        }

        // Password validation
        if (password.isBlank()) {
            _uiState.update {
                it.copy(passwordError = "Password is required.")
            }
            return
        }

        if (password.length < MIN_PASSWORD_LENGTH) {
            _uiState.update {
                it.copy(
                    passwordError =
                        "Password must be at least $MIN_PASSWORD_LENGTH characters."
                )
            }
            return
        }

        // Confirm password validation
        if (confirmPassword.isBlank()) {
            _uiState.update {
                it.copy(
                    confirmPasswordError = "Please confirm your password."
                )
            }
            return
        }

        if (password != confirmPassword) {
            _uiState.update {
                it.copy(confirmPasswordError = "Passwords do not match.")
            }
            return
        }

        viewModelScope.launch {
            _uiState.update {
                it.copy(isLoading = true, errorMessage = null)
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
                        isRegistrationSuccessful = true,
                        successMessage = "We sent a verification email to $email. Open it and click the link to verify your account, then sign in here."
                    )
                }
            } catch (exception: CancellationException) {
                throw exception
            } catch (exception: Exception) {
                val userMessage = mapRegistrationError(
                    exception.message.orEmpty()
                )

                _uiState.update {
                    it.copy(
                        isLoading = false,
                        isRegistrationSuccessful = false,
                        errorMessage = userMessage
                    )
                }
            }
        }
    }

    private fun isValidEmail(email: String): Boolean {
        if (email.length > 254) return false

        val atIndex = email.indexOf('@')

        if (atIndex <= 0 || atIndex != email.lastIndexOf('@')) {
            return false
        }

        if (atIndex == email.lastIndex) return false

        val localPart = email.substring(0, atIndex)
        val domain = email.substring(atIndex + 1)

        if (localPart.length > 64) return false
        if (localPart.startsWith('.') || localPart.endsWith('.')) return false
        if (localPart.contains("..")) return false
        if (!domain.contains('.')) return false
        if (domain != "gmail.com") return false
        if (domain.startsWith('.') || domain.endsWith('.')) return false
        if (domain.contains("..")) return false

        return email.none { it.isWhitespace() }
    }


    private fun mapRegistrationError(message: String): String {
        val raw = message.lowercase(Locale.ROOT)

        return when {
            "over_email_send_rate_limit" in raw ||
                    "email rate limit exceeded" in raw ||
                    "email rate limit" in raw ||
                    "too many requests" in raw ->
                "Too many verification emails were requested. Please wait and try again."

            "user already registered" in raw ||
                    "already registered" in raw ||
                    "user_already_exists" in raw ||
                    "already been registered" in raw ->
                "An account with this email may already exist. Try signing in."

            "invalid email" in raw ||
                    "email_address_invalid" in raw ||
                    "unable to validate email" in raw ->
                "Please enter a valid email address."

            "weak_password" in raw ||
                    "password should be at least" in raw ||
                    "password is too short" in raw ->
                "Your password does not meet the security requirements."

            "network" in raw ||
                    "timeout" in raw ||
                    "unable to resolve host" in raw ||
                    "unknownhostexception" in raw ||
                    "connectexception" in raw ->
                "Unable to connect. Check your internet connection and try again."

            else ->
                "Registration failed. Please check your details and try again."
        }
    }


    private companion object {
        const val MIN_PASSWORD_LENGTH = 6
    }


    fun clearErrorMessage() {
        _uiState.update { it.copy(errorMessage = null) }
    }

}
