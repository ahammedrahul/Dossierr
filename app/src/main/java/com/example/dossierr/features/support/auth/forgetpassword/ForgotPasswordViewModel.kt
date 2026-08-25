package com.example.dossierr.features.support.auth.forgotpassword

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
class ForgotPasswordViewModel @Inject constructor(
    private val authDataSource: SupabaseAuthDataSource
) : ViewModel() {

    private val _uiState =
        MutableStateFlow(ForgotPasswordUiState())

    val uiState: StateFlow<ForgotPasswordUiState> =
        _uiState.asStateFlow()

    fun onEmailChange(email: String) {
        _uiState.update {
            it.copy(
                email = email,
                emailError = null,
                errorMessage = null,
                emailSent = false
            )
        }
    }

    fun sendResetLink() {

        val email = _uiState.value.email.trim()

        if (email.isBlank()) {
            _uiState.update {
                it.copy(
                    emailError = "Email is required"
                )
            }
            return
        }

        viewModelScope.launch {

            _uiState.update {
                it.copy(
                    isLoading = true,
                    emailError = null,
                    errorMessage = null,
                    emailSent = false
                )
            }

            try {

                authDataSource.sendPasswordResetEmail(
                    email = email
                )

                _uiState.update {
                    it.copy(
                        isLoading = false,
                        emailSent = true
                    )
                }

            } catch (exception: Exception) {

                _uiState.update {
                    it.copy(
                        isLoading = false,
                        errorMessage = "We couldn't send the reset link right now. Please try again shortly."
                    )
                }
            }
        }
    }
}