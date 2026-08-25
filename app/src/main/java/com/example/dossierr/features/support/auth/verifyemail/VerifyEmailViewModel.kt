package com.example.dossierr.features.support.auth.verifyemail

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
class VerifyEmailViewModel @Inject constructor(
    private val authDataSource: SupabaseAuthDataSource
) : ViewModel() {

    private val _uiState =
        MutableStateFlow(VerifyEmailUiState())

    val uiState: StateFlow<VerifyEmailUiState> =
        _uiState.asStateFlow()

    fun checkVerificationStatus() {

        viewModelScope.launch {

            _uiState.update {
                it.copy(
                    isLoading = true,
                    errorMessage = null
                )
            }

            try {

                val isVerified =
                    authDataSource.isEmailVerified()

                if (isVerified) {

                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            isVerified = true
                        )
                    }

                } else {

                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            errorMessage = "Your email has not been verified yet."
                        )
                    }
                }

            } catch (exception: Exception) {

                _uiState.update {
                    it.copy(
                        isLoading = false,
                        errorMessage = exception.message
                            ?: "Unable to check verification status."
                    )
                }
            }
        }
    }

    fun resendVerificationEmail() {

        // We'll connect this after verification checking works.

    }
}