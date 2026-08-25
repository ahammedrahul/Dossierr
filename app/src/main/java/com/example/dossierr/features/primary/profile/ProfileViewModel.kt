package com.example.dossierr.features.primary.profile

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.dossierr.domain.repository.UserRepository

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject
import com.example.dossierr.domain.usecase.auth.LogoutUseCase
import dagger.hilt.android.lifecycle.HiltViewModel

@HiltViewModel
class ProfileViewModel @Inject constructor(
    private val userRepository: UserRepository
) : ViewModel() {

    private val _uiState =
        MutableStateFlow(ProfileUiState())

    val uiState: StateFlow<ProfileUiState> =
        _uiState.asStateFlow()

    init {
        loadProfile()
    }

    // =================================================
    // Load Current User Profile
    // =================================================

    private fun loadProfile() {

        viewModelScope.launch {

            // =========================================
            // Loading State
            // =========================================

            _uiState.update { currentState ->
                currentState.copy(
                    isLoading = true,
                    errorMessage = null
                )
            }

            // =========================================
            // Get Profile From Repository
            // =========================================

            val result =
                userRepository.getCurrentUser()

            result.fold(

                // =====================================
                // Request Successful
                // =====================================

                onSuccess = { user ->

                    if (user == null) {

                        _uiState.update { currentState ->
                            currentState.copy(
                                isLoading = false,
                                errorMessage =
                                    "Your profile could not be found."
                            )
                        }

                        return@fold
                    }

                    // =================================
                    // Map User Data To Profile UI
                    // =================================

                    _uiState.update { currentState ->

                        currentState.copy(

                            isLoading = false,

                            errorMessage = null,

                            // Identity
                            fullName =
                                user.fullName,

                            username =
                                user.username,

                            profileImageUrl =
                                user.avatarUrl,

                            // Profile Information
                            headline =
                                user.headline,

                            bio =
                                user.bio.orEmpty(),

                            location =
                                user.location,

                            // Professional Information
                            profession =
                                user.profession,

                            skills =
                                user.skills,

                            experienceLevel =
                                user.experienceLevel,

                            // Account Information
                            email =
                                user.email,

                            createdAt =
                                user.createdAt

                            /*
                             * Followers, following and synced
                             * account information will be connected
                             * to their own repositories later.
                             *
                             * We do not create fake values here.
                             */
                        )
                    }
                },

                // =====================================
                // Request Failed
                // =====================================

                onFailure = { exception ->

                    _uiState.update { currentState ->
                        currentState.copy(
                            isLoading = false,

                            errorMessage =
                                exception.message
                                    ?: "Unable to load your profile right now."
                        )
                    }
                }
            )
        }
    }

    // =================================================
    // Select Profile Content Type
    // =================================================

    /**
     * Changes the selected content category.
     *
     * This section will later display the user's:
     *

     * Videos
     * Vlogs
     */
    fun onContentTypeSelected(
        contentType: ProfileContentType
    ) {

        _uiState.update { currentState ->
            currentState.copy(
                selectedContentType =
                    contentType
            )
        }
    }

    // =================================================
    // Retry
    // =================================================

    fun retry() {

        loadProfile()
    }

    // =================================================
    // Refresh Profile
    // =================================================

    /**
     * Can later be called after the user
     * updates their profile.
     */
    fun refreshProfile() {

        loadProfile()
    }


}



