package com.example.dossierr.features.support.search

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.dossierr.domain.repository.UserRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

@HiltViewModel
class PublicPortfolioViewModel @Inject constructor(
    private val userRepository: UserRepository
) : ViewModel() {
    private val _uiState = MutableStateFlow(PublicPortfolioUiState())
    val uiState: StateFlow<PublicPortfolioUiState> = _uiState.asStateFlow()

    fun sendLinkRequest(userId: String) {
        if (_uiState.value.isSendingRequest) return
        viewModelScope.launch {
            _uiState.update { it.copy(isSendingRequest = true, message = null) }
            userRepository.sendLinkRequest(userId).fold(
                onSuccess = { created ->
                    _uiState.update {
                        it.copy(
                            isSendingRequest = false,
                            message = if (created) {
                                "Link request sent."
                            } else {
                                "A link request is already pending."
                            }
                        )
                    }
                },
                onFailure = {
                    _uiState.update {
                        it.copy(
                            isSendingRequest = false,
                            message = "Couldn't send the link request. Please try again."
                        )
                    }
                }
            )
        }
    }

    fun clearMessage() {
        _uiState.update { it.copy(message = null) }
    }
}

data class PublicPortfolioUiState(
    val isSendingRequest: Boolean = false,
    val message: String? = null
)
