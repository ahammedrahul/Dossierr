package com.example.dossierr.features.support.auth.logout

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.dossierr.domain.usecase.auth.LogoutUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class LogoutViewModel @Inject constructor(
    private val logoutUseCase: LogoutUseCase
) : ViewModel() {

    // =================================================
    // UI State
    // =================================================

    private val _uiState =
        MutableStateFlow(
            LogoutUiState()
        )

    val uiState: StateFlow<LogoutUiState> =
        _uiState.asStateFlow()

    // =================================================
    // Logout
    // =================================================

    fun logout() {

        println("LogoutViewModel -> logout()")

        _uiState.update {
            it.copy(
                isLoading = true,
                errorMessage = null,
                isSuccess = false
            )
        }

        viewModelScope.launch {

            println("Calling LogoutUseCase")

            logoutUseCase()

                .fold(

                    onSuccess = {

                        println("Logout SUCCESS")

                        _uiState.update {
                            it.copy(
                                isLoading = false,
                                isSuccess = true
                            )
                        }
                    },

                    onFailure = { exception ->

                        _uiState.update {
                            it.copy(
                                isLoading = false,
                                errorMessage = exception.localizedMessage ?: "Unable to sign out right now. Please try again."
                            )
                        }
                    }
                )
        }
    }

    // =================================================
    // Reset Success State
    // =================================================

    fun clearSuccess() {

        _uiState.update {

            it.copy(
                isSuccess = false
            )
        }
    }

    // =================================================
    // Clear Error
    // =================================================

    fun clearError() {

        _uiState.update {

            it.copy(
                errorMessage = null
            )
        }
    }
}