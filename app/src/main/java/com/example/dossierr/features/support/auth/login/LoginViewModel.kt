
package com.example.dossierr.features.support.auth.login
import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.dossierr.domain.repository.AuthRepository
import com.example.dossierr.data.remote.supabase.auth.SupabaseAuthDataSource
import com.example.dossierr.domain.repository.UserRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.Locale
import javax.inject.Inject

@HiltViewModel
class LoginViewModel @Inject constructor(
    private val authRepository: AuthRepository,
    private val userRepository: UserRepository,
    private val authDataSource: SupabaseAuthDataSource
) : ViewModel() {

    companion object {
        private const val TAG = "LoginViewModel"
    }

    private val _uiState = MutableStateFlow(LoginUiState())
    val uiState: StateFlow<LoginUiState> = _uiState.asStateFlow()

    // =================================================
    // Email
    // =================================================

    fun onEmailChange(email: String) {
        _uiState.update { currentState ->
            currentState.copy(
                email = email,
                emailError = null,
                errorMessage = null,
                successMessage = null
            )
        }
    }

    // =================================================
    // Password
    // =================================================

    fun onPasswordChange(password: String) {
        _uiState.update { currentState ->
            currentState.copy(
                password = password,
                passwordError = null,
                errorMessage = null,
                successMessage = null
            )
        }
    }

    // =================================================
    // Password Visibility
    // =================================================

    fun togglePasswordVisibility() {
        _uiState.update { currentState ->
            currentState.copy(
                isPasswordVisible = !currentState.isPasswordVisible
            )
        }
    }

    // =================================================
    // Login
    // =================================================

    fun login() {
        if (_uiState.value.isLoading) return

        val email = _uiState.value.email.trim()
        val password = _uiState.value.password

        // Clear previous errors and navigation state.
        _uiState.update { currentState ->
            currentState.copy(
                emailError = null,
                passwordError = null,
                errorMessage = null,
                successMessage = null,
                loginDestination = null
            )
        }

        // Email validation.
        if (email.isBlank()) {
            _uiState.update { currentState ->
                currentState.copy(
                    emailError = "Email is required."
                )
            }
            return
        }

        // Password validation.
        if (password.isBlank()) {
            _uiState.update { currentState ->
                currentState.copy(
                    passwordError = "Password is required."
                )
            }
            return
        }

        viewModelScope.launch {
            _uiState.update { currentState ->
                currentState.copy(
                    isLoading = true,
                    errorMessage = null
                )
            }

            try {
                // =========================================
                // Authenticate User
                // =========================================

                val loginResult = authRepository.login(
                    email = email,
                    password = password
                )

                loginResult.fold(
                    onSuccess = { authenticatedUser ->

                        try {
                            // =================================
                            // Check User Profile
                            // =================================

                            val profileExistsResult =
                                userRepository.userExists(
                                    userId = authenticatedUser.id
                                )

                            profileExistsResult.fold(
                                onSuccess = { profileExists ->

                                    val destination =
                                        if (profileExists) {
                                            LoginDestination.MAIN
                                        } else {
                                            LoginDestination.ONBOARDING
                                        }

                                    _uiState.update { currentState ->
                                        currentState.copy(
                                            isLoading = false,
                                            successMessage = "Signed in successfully.",
                                            errorMessage = null
                                        )
                                    }
                                    delay(800)
                                    _uiState.update { currentState ->
                                        currentState.copy(loginDestination = destination)
                                    }
                                },

                                onFailure = { exception ->
                                    if (exception is CancellationException) {
                                        throw exception
                                    }

                                    Log.e(
                                        TAG,
                                        "Profile lookup failed",
                                        exception
                                    )

                                    _uiState.update { currentState ->
                                        currentState.copy(
                                            isLoading = false,
                                            loginDestination = null,
                                            errorMessage =
                                                "Unable to load your profile. Please try again."
                                        )
                                    }
                                }
                            )
                        } catch (exception: CancellationException) {
                            throw exception
                        } catch (exception: Exception) {
                            Log.e(
                                TAG,
                                "Unexpected profile lookup error",
                                exception
                            )

                            _uiState.update { currentState ->
                                currentState.copy(
                                    isLoading = false,
                                    loginDestination = null,
                                    errorMessage =
                                        "Unable to load your profile. Please try again."
                                )
                            }
                        }
                    },

                    onFailure = { exception ->
                        if (exception is CancellationException) {
                            throw exception
                        }

                        Log.e(
                            TAG,
                            "Login request failed",
                            exception
                        )

                        _uiState.update { currentState ->
                            currentState.copy(
                                isLoading = false,
                                loginDestination = null,
                                errorMessage = mapAuthError(
                                    exception.message.orEmpty()
                                )
                            )
                        }
                    }
                )
            } catch (exception: CancellationException) {
                throw exception
            } catch (exception: Exception) {
                // Handles exceptions thrown instead of returned as Result.failure.
                Log.e(TAG, "Unexpected login error", exception)

                _uiState.update { currentState ->
                    currentState.copy(
                        isLoading = false,
                        loginDestination = null,
                        errorMessage = mapAuthError(
                            exception.message.orEmpty()
                        )
                    )
                }
            }
        }
    }

    fun signInWithGoogle() {
        if (_uiState.value.isLoading) return
        viewModelScope.launch {
            _uiState.update {
                it.copy(isLoading = true, errorMessage = null, successMessage = null)
            }
            try {
                authDataSource.signInWithGoogle()
                _uiState.update { it.copy(isLoading = false) }
            } catch (exception: CancellationException) {
                throw exception
            } catch (exception: Exception) {
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        errorMessage = "Google sign-in couldn't start. Please try again."
                    )
                }
            }
        }
    }

    // =================================================
    // Clear Error After Snackbar
    // =================================================

    /**
     * Called by LoginScreen after displaying the error Snackbar.
     */
    fun clearErrorMessage() {
        _uiState.update { currentState ->
            currentState.copy(
                errorMessage = null
            )
        }
    }

    // =================================================
    // Map Technical Errors to User-Friendly Messages
    // =================================================

    private fun mapAuthError(message: String): String {
        val raw = message.lowercase(Locale.ROOT)

        return when {
            "timeout" in raw ||
                    "request_timeout" in raw ||
                    "unknownhostexception" in raw ||
                    "connectexception" in raw ||
                    "network" in raw ||
                    "unable to resolve host" in raw ||
                    "connection refused" in raw ->
                "Unable to connect. Please check your internet and try again."

            "invalid login credentials" in raw ||
                    "invalid_credentials" in raw ->
                "Incorrect email or password."

            "email not confirmed" in raw ||
                    "email_not_confirmed" in raw ->
                "Please verify your email before signing in."

            "too many requests" in raw ||
                    "rate limit" in raw ->
                "Too many attempts. Please wait a moment and try again."

            else ->
                "Sign-in failed. Please check your details and try again."
        }
    }

    // =================================================
    // Navigation Handled
    // =================================================

    /**
     * Clears the navigation destination after LoginScreen
     * handles navigation, preventing repeated navigation.
     */
    fun onNavigationHandled() {
        _uiState.update { currentState ->
            currentState.copy(
                loginDestination = null
            )
        }
    }
}
