package com.example.dossierr.features.support.search

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.dossierr.domain.model.PublicUserSummary
import com.example.dossierr.domain.repository.UserRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

@HiltViewModel
class SearchViewModel @Inject constructor(
    private val userRepository: UserRepository
) : ViewModel() {
    private val _uiState = MutableStateFlow(SearchUiState())
    val uiState: StateFlow<SearchUiState> = _uiState.asStateFlow()

    private var searchJob: Job? = null

    init {
        viewModelScope.launch {
            userRepository.getLocallySentLinkRequestIds().onSuccess { sentIds ->
                _uiState.update { it.copy(sentLinkRequestUserIds = it.sentLinkRequestUserIds + sentIds) }
            }
        }
    }

    fun sendLinkRequest(userId: String) {
        val currentState = _uiState.value
        if (
            userId.isBlank() ||
            userId in currentState.sentLinkRequestUserIds ||
            userId in currentState.sendingLinkRequestUserIds
        ) return

        viewModelScope.launch {
            _uiState.update {
                it.copy(
                    sendingLinkRequestUserIds = it.sendingLinkRequestUserIds + userId,
                    linkRequestErrorUserId = null,
                    linkRequestError = null
                )
            }
            userRepository.sendLinkRequest(userId).fold(
                onSuccess = {
                    _uiState.update {
                        it.copy(
                            sendingLinkRequestUserIds = it.sendingLinkRequestUserIds - userId,
                            sentLinkRequestUserIds = it.sentLinkRequestUserIds + userId,
                            linkRequestErrorUserId = null,
                            linkRequestError = null
                        )
                    }
                },
                onFailure = {
                    _uiState.update {
                        it.copy(
                            sendingLinkRequestUserIds = it.sendingLinkRequestUserIds - userId,
                            linkRequestErrorUserId = userId,
                            linkRequestError = "Couldn't send the link request. Please try again."
                        )
                    }
                }
            )
        }
    }

    fun onQueryChange(query: String) {
        searchJob?.cancel()
        _uiState.update {
            it.copy(
                query = query,
                users = emptyList(),
                isSearching = query.trim().length >= MIN_QUERY_LENGTH,
                errorMessage = null
            )
        }

        val normalizedQuery = query.trim()
        if (normalizedQuery.length < MIN_QUERY_LENGTH) {
            _uiState.update { it.copy(isSearching = false) }
            return
        }

        searchJob = viewModelScope.launch {
            delay(300)
            userRepository.searchPublicUsers(normalizedQuery).fold(
                onSuccess = { users ->
                    if (_uiState.value.query.trim() == normalizedQuery) {
                        _uiState.update {
                            it.copy(isSearching = false, users = users, errorMessage = null)
                        }
                    }
                },
                onFailure = {
                    if (_uiState.value.query.trim() == normalizedQuery) {
                        _uiState.update {
                            it.copy(
                                isSearching = false,
                                users = emptyList(),
                                errorMessage = "Search is unavailable right now. Please try again."
                            )
                        }
                    }
                }
            )
        }
    }

    fun retry() {
        val currentQuery = _uiState.value.query
        if (currentQuery.trim().length >= MIN_QUERY_LENGTH) {
            onQueryChange(currentQuery)
        }
    }

    companion object {
        private const val MIN_QUERY_LENGTH = 2
    }
}

data class SearchUiState(
    val query: String = "",
    val users: List<PublicUserSummary> = emptyList(),
    val isSearching: Boolean = false,
    val errorMessage: String? = null,
    val sendingLinkRequestUserIds: Set<String> = emptySet(),
    val sentLinkRequestUserIds: Set<String> = emptySet(),
    val linkRequestErrorUserId: String? = null,
    val linkRequestError: String? = null
)
