package com.example.dossierr.features.primary.profile

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.dossierr.domain.repository.UserRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject

@HiltViewModel
class ProfileAvatarViewModel @Inject constructor(
    userRepository: UserRepository
) : ViewModel() {
    private val _avatarUrl = MutableStateFlow<String?>(null)
    val avatarUrl: StateFlow<String?> = _avatarUrl.asStateFlow()

    fun onAvatarSelected(avatarUrl: String) {
        _avatarUrl.value = avatarUrl
    }

    init {
        viewModelScope.launch {
            userRepository.observeCurrentUser().collect { user ->
                _avatarUrl.value = user?.avatarUrl
            }
        }
    }
}
