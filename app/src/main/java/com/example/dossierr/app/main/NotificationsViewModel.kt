package com.example.dossierr.app.main

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.dossierr.domain.model.IncomingLinkRequest
import com.example.dossierr.domain.repository.NotificationRepository
import com.example.dossierr.domain.repository.UserRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class NotificationsUiState(
    val isLoading: Boolean = true,
    val requests: List<IncomingLinkRequest> = emptyList(),
    val notifications: List<AppNotification> = emptyList(),
    val busyRequestId: String? = null,
    val message: String? = null
)

@HiltViewModel
class NotificationsViewModel @Inject constructor(
    private val userRepository: UserRepository,
    private val notificationRepository: NotificationRepository
) : ViewModel() {
    private val _uiState = MutableStateFlow(NotificationsUiState())
    val uiState: StateFlow<NotificationsUiState> = _uiState.asStateFlow()

    fun load() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, message = null) }
            val requests = userRepository.getIncomingLinkRequests().getOrDefault(emptyList())
            val domainNotifications = notificationRepository.getNotifications().getOrDefault(emptyList())

            val notifications = domainNotifications.map { notif ->
                AppNotification(
                    id = notif.id,
                    title = notif.title,
                    message = notif.message,
                    createdAt = notif.createdAt,
                    isRead = notif.isRead
                )
            }

            _uiState.update {
                it.copy(
                    isLoading = false,
                    requests = requests,
                    notifications = notifications
                )
            }
        }
    }

    fun respond(request: IncomingLinkRequest, accept: Boolean) {
        if (_uiState.value.busyRequestId != null) return
        viewModelScope.launch {
            _uiState.update { it.copy(busyRequestId = request.id, message = null) }
            userRepository.respondToLinkRequest(request.id, accept).fold(
                onSuccess = {
                    _uiState.update {
                        it.copy(
                            busyRequestId = null,
                            requests = it.requests.filterNot { item -> item.id == request.id },
                            message = if (accept) "Link request accepted." else "Link request removed."
                        )
                    }
                },
                onFailure = {
                    _uiState.update {
                        it.copy(busyRequestId = null, message = "Unable to update this link request.")
                    }
                }
            )
        }
    }

    fun clearMessage() = _uiState.update { it.copy(message = null) }
}
