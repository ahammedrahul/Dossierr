package com.example.dossierr.features.primary.profile

import com.example.dossierr.core.ui.components.profileAvatarOptions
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
class ProfileViewModel @Inject constructor(
    private val userRepository: UserRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(ProfileUiState())
    val uiState: StateFlow<ProfileUiState> = _uiState.asStateFlow()

    init {
        loadProfile()
    }

    // =================================================
    // Load Current User Profile
    // =================================================

    private fun loadProfile() {
        viewModelScope.launch {
            _uiState.update { currentState ->
                currentState.copy(
                    isLoading = true,
                    errorMessage = null
                )
            }

            val result = userRepository.getCurrentUser()
            val linkedPeopleCount = userRepository.getLinkedPeopleCount().getOrDefault(0)
            val recentLinkedUsers = userRepository.getRecentLinkedUsers().getOrDefault(emptyList())
            val linkedPeopleAvatars = recentLinkedUsers.mapNotNull { it.avatarUrl }

            result.fold(
                onSuccess = { user ->
                    if (user == null) {
                        _uiState.update { currentState ->
                            currentState.copy(
                                isLoading = false,
                                errorMessage = "Your profile could not be found."
                            )
                        }
                        return@fold
                    }

                    _uiState.update { currentState ->
                        currentState.copy(
                            isLoading = false,
                            errorMessage = null,
                            userId = user.id,
                            fullName = user.fullName,
                            username = user.username,
                            profileImageUrl = user.avatarUrl,
                            headline = user.headline,
                            bio = user.bio.orEmpty(),
                            location = user.location,
                            profession = user.profession,
                            skills = user.skills,
                            experienceLevel = user.experienceLevel,
                            email = user.email,
                            createdAt = user.createdAt,
                            syncedCount = linkedPeopleCount,
                            linkedPeopleCount = linkedPeopleCount,
                            linkedPeopleAvatars = linkedPeopleAvatars,
                            recentLinkedUsers = recentLinkedUsers
                        )
                    }
                },
                onFailure = { exception ->
                    _uiState.update { currentState ->
                        currentState.copy(
                            isLoading = false,
                            errorMessage = "Unable to load your profile right now."
                        )
                    }
                }
            )
        }
    }

    fun sendLinkRequest(targetUserId: String) {
        _uiState.update { state ->
            state.copy(suggestedUsers = state.suggestedUsers.filterNot { it.id == targetUserId })
        }
    }

    fun dismissSuggestedUser(userId: String) {
        _uiState.update { state ->
            state.copy(suggestedUsers = state.suggestedUsers.filterNot { it.id == userId })
        }
    }

    // =================================================
    // Select a built-in profile avatar
    // =================================================

    fun selectProfileAvatar(avatarId: String) {
        val avatar = profileAvatarOptions.firstOrNull { it.id == avatarId } ?: return
        val userId = _uiState.value.userId
        if (userId.isBlank()) return

        viewModelScope.launch {
            val previousAvatar = _uiState.value.profileImageUrl
            _uiState.update { it.copy(profileImageUrl = avatar.storedValue, errorMessage = null) }
            userRepository.updateAvatarUrl(userId, avatar.storedValue)
                .onFailure { error ->
                    _uiState.update {
                        it.copy(
                            profileImageUrl = previousAvatar,
                            errorMessage = "Unable to update your avatar."
                        )
                    }
                }
        }
    }

    // =================================================
    // Refresh & Retry
    // =================================================

    fun retry() {
        loadProfile()
    }

    fun refreshProfile() {
        loadProfile()
    }
}