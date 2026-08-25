package com.example.dossierr.features.primary.profile.details

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.dossierr.domain.repository.UserRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ProfileDetailsViewModel @Inject constructor(
    private val userRepository: UserRepository
) : ViewModel() {

    // =================================================
    // UI State
    // =================================================

    private val _uiState = MutableStateFlow(
        ProfileDetailsUiState()
    )

    val uiState: StateFlow<ProfileDetailsUiState> =
        _uiState.asStateFlow()

    // =================================================
    // Initialize
    // =================================================

    init {
        loadProfileDetails()
    }

    // =================================================
    // Load Current User Profile Details
    // =================================================

    private fun loadProfileDetails() {

        viewModelScope.launch {

            _uiState.update {
                it.copy(
                    isLoading = true,
                    errorMessage = null
                )
            }

            userRepository
                .getCurrentUser()
                .fold(

                    onSuccess = { user ->

                        if (user == null) {

                            _uiState.update {
                                it.copy(
                                    isLoading = false,
                                    errorMessage = "Your profile could not be found."
                                )
                            }

                            return@fold
                        }

                        _uiState.update {
                            it.copy(
                                isLoading = false,
                                fullName = user.fullName,
                                email = user.email,
                                createdAt = user.createdAt,
                                errorMessage = null
                            )
                        }
                    },

                    onFailure = { exception ->

                        _uiState.update {
                            it.copy(
                                isLoading = false,
                                errorMessage = exception.message
                                    ?: "Unable to load profile details."
                            )
                        }
                    }
                )
        }
    }

    // =================================================
    // Retry
    // =================================================

    fun retry() {
        loadProfileDetails()
    }
}