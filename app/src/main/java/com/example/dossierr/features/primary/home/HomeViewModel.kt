package com.example.dossierr.features.primary.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.dossierr.domain.model.PublicUserSummary
import com.example.dossierr.domain.model.WorkItem
import com.example.dossierr.domain.repository.AuthRepository
import com.example.dossierr.domain.repository.NotificationRepository
import com.example.dossierr.domain.repository.PortfolioRepository
import com.example.dossierr.domain.repository.UserRepository
import com.example.dossierr.domain.repository.WorkRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

@HiltViewModel
class HomeViewModel @Inject constructor(
    private val workRepository: WorkRepository,
    private val userRepository: UserRepository,
    private val portfolioRepository: PortfolioRepository,
    private val authRepository: AuthRepository,
    private val notificationRepository: NotificationRepository
) : ViewModel() {
    private val _uiState = MutableStateFlow(
        HomeUiState(currentUserFullName = authRepository.getCurrentUser()?.fullName)
    )
    val uiState: StateFlow<HomeUiState> = _uiState.asStateFlow()

    private var isLoadingPage = false
    private val currentUserId: String?
        get() = authRepository.getCurrentUser()?.id

    init {
        loadNextPage(initial = true)
        viewModelScope.launch {
            userRepository.getLocallySentLinkRequestIds().onSuccess { sentIds ->
                _uiState.update { it.copy(sentLinkRequestIds = it.sentLinkRequestIds + sentIds) }
            }
        }
        viewModelScope.launch {
            userRepository.getPortfolioRecommendations().onSuccess { people ->
                _uiState.update { it.copy(recommendations = people) }
            }
        }
    }

    fun selectProfession(profession: String?) {
        _uiState.update { it.copy(selectedProfession = profession) }
    }

    fun retry() {
        if (_uiState.value.projects.isEmpty()) loadNextPage(initial = true)
        else loadNextPage()
    }

    fun loadNextPage(initial: Boolean = false) {
        if (isLoadingPage || !_uiState.value.hasMore) return
        isLoadingPage = true
        viewModelScope.launch {
            _uiState.update {
                it.copy(
                    isLoading = initial && it.projects.isEmpty(),
                    isLoadingMore = !initial && it.projects.isNotEmpty(),
                    errorMessage = null
                )
            }

            val existing = _uiState.value.projects.map { it.work.id }.toSet()
            val cursor = _uiState.value.projects.lastOrNull()?.work
            workRepository.getHomeFeed(
                cursorCreatedAt = cursor?.createdAt,
                cursorId = cursor?.id,
                pageSize = PAGE_SIZE,
                excludeUserId = currentUserId.orEmpty()
            ).fold(
                onSuccess = { page ->
                    val uniqueItems = page.filterNot { it.id in existing }
                    val requestedUserIds = uniqueItems.map { it.userId }.toSet()
                    val users = userRepository
                        .getPublicUsersByIds(requestedUserIds)
                        .getOrDefault(emptyList())
                        .associateBy(PublicUserSummary::id)
                        .toMutableMap()
                    (requestedUserIds - users.keys).forEach { missingUserId ->
                        userRepository.getPublicUserProfile(missingUserId).getOrNull()?.let { profile ->
                            users[missingUserId] = PublicUserSummary(
                                id = profile.id,
                                username = profile.username,
                                fullName = profile.fullName,
                                avatarUrl = profile.avatarUrl,
                                headline = profile.headline
                            )
                        }
                    }
                    val portfolioImages = coroutineScope {
                        requestedUserIds.map { ownerId ->
                            async {
                                ownerId to portfolioRepository.getPortfolioByUserId(ownerId)
                                    .getOrNull()?.portfolioProfileImageUrl
                            }
                        }.awaitAll().toMap()
                    }
                    val interactions = workRepository
                        .getWorkItemInteractions(uniqueItems.map { it.id }.toSet())
                        .getOrDefault(emptyList())
                        .associateBy { it.workItemId }
                    val pageItems = uniqueItems.map { work ->
                        HomeProjectUiModel(
                            work = work.copy(isLiked = interactions[work.id]?.isLiked == true),
                            owner = users[work.userId],
                            portfolioProfileImageUrl = portfolioImages[work.userId]
                        )
                    }
                    _uiState.update { state ->
                        val combined = state.projects + pageItems
                        val currentId = currentUserId
                        state.copy(
                            isLoading = false,
                            isLoadingMore = false,
                            projects = combined,
                            savedWorkIds = state.savedWorkIds + interactions.values.filter { it.isSaved }.map { it.workItemId },
                            recommendations = (state.recommendations + combined
                                .mapNotNull(HomeProjectUiModel::owner))
                                .filterNot { it.id == currentId }
                                .distinctBy(PublicUserSummary::id)
                                .take(12),
                            hasMore = page.size == PAGE_SIZE && uniqueItems.isNotEmpty(),
                            errorMessage = null
                        )
                    }
                },
                onFailure = {
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            isLoadingMore = false,
                            errorMessage = "We couldn't load projects. Check your connection and try again."
                        )
                    }
                }
            )
            isLoadingPage = false
        }
    }

    fun toggleLike(workId: String) {
        val current = _uiState.value
        if (workId in current.busyLikeWorkIds) return
        val before = current.projects.firstOrNull { it.work.id == workId } ?: return
        val shouldLike = !before.work.isLiked
        _uiState.update { it.copy(busyLikeWorkIds = it.busyLikeWorkIds + workId) }
        updateProject(workId) { work ->
            work.copy(isLiked = shouldLike, totalLikes = (work.totalLikes + if (shouldLike) 1 else -1).coerceAtLeast(0))
        }
        viewModelScope.launch {
            workRepository.setWorkLike(workId, shouldLike).fold(
                onSuccess = { count ->
                    updateProject(workId) { it.copy(totalLikes = count) }
                    _uiState.update { it.copy(busyLikeWorkIds = it.busyLikeWorkIds - workId) }
                    if (shouldLike) {
                        val ownerUserId = before.owner?.id ?: before.work.userId
                        if (ownerUserId.isNotBlank() && ownerUserId != currentUserId) {
                            val senderName = _uiState.value.currentUserFullName
                                ?: userRepository.getCurrentUser().getOrNull()?.let { user ->
                                    user.fullName.ifBlank { "@${user.username}" }
                                }
                                ?: "Someone"

                            val projectTitle = before.work.title.takeIf { it.isNotBlank() }
                            val notifMessage = if (projectTitle != null) {
                                "$senderName liked your project '$projectTitle'"
                            } else {
                                "$senderName liked your project"
                            }

                            notificationRepository.sendNotification(
                                recipientUserId = ownerUserId,
                                type = "LIKE_PROJECT",
                                title = "Project Liked",
                                message = notifMessage,
                                targetId = workId
                            )
                        }
                    }
                },
                onFailure = {
                    updateProject(workId) { work ->
                        work.copy(isLiked = before.work.isLiked, totalLikes = before.work.totalLikes)
                    }
                    _uiState.update {
                        it.copy(
                            busyLikeWorkIds = it.busyLikeWorkIds - workId,
                            actionError = "Couldn't update the like. Please try again."
                        )
                    }
                }
            )
        }
    }

    fun clearActionError() {
        _uiState.update { it.copy(actionError = null) }
    }

    fun toggleBookmark(workId: String) {
        val wasSaved = workId in _uiState.value.savedWorkIds
        _uiState.update { state ->
            state.copy(savedWorkIds = if (wasSaved) state.savedWorkIds - workId else state.savedWorkIds + workId)
        }
        viewModelScope.launch {
            workRepository.setWorkBookmark(workId, !wasSaved).onFailure {
                _uiState.update { state ->
                    state.copy(
                        savedWorkIds = if (wasSaved) state.savedWorkIds + workId else state.savedWorkIds - workId,
                        actionError = "Couldn't update saved projects. Please try again."
                    )
                }
            }
        }
    }

    fun report(workId: String) {
        if (workId in _uiState.value.reportedWorkIds) return
        viewModelScope.launch {
            workRepository.reportWorkItem(workId).fold(
                onSuccess = { _uiState.update { it.copy(reportedWorkIds = it.reportedWorkIds + workId) } },
                onFailure = { _uiState.update { it.copy(actionError = "Couldn't send the report. Please try again.") } }
            )
        }
    }

    fun loadComments(workId: String) {
        val state = _uiState.value
        if (workId in state.loadingCommentsFor || workId in state.commentsByWorkId) return
        viewModelScope.launch {
            _uiState.update { it.copy(loadingCommentsFor = it.loadingCommentsFor + workId, commentError = null) }
            workRepository.getWorkItemComments(workId).fold(
                onSuccess = { comments ->
                    val authors = userRepository.getPublicUsersByIds(comments.map { it.userId }.toSet()).getOrDefault(emptyList()).associateBy { it.id }
                    _uiState.update { current ->
                        current.copy(
                            loadingCommentsFor = current.loadingCommentsFor - workId,
                            commentsByWorkId = current.commentsByWorkId + (workId to comments.map { HomeCommentUiModel(it, authors[it.userId]) })
                        )
                    }
                },
                onFailure = {
                    _uiState.update { current -> current.copy(loadingCommentsFor = current.loadingCommentsFor - workId, commentError = "Couldn't load comments. Please try again.") }
                }
            )
        }
    }

    fun postComment(workId: String, body: String) {
        val trimmedBody = body.trim()
        if (trimmedBody.isEmpty() || workId in _uiState.value.postingCommentFor) return
        viewModelScope.launch {
            _uiState.update { it.copy(postingCommentFor = it.postingCommentFor + workId, commentError = null) }
            workRepository.createWorkItemComment(workId, trimmedBody).fold(
                onSuccess = { comment ->
                    val user = userRepository.getCurrentUser().getOrNull()
                    val author = user?.let { PublicUserSummary(it.id, it.username, it.fullName, it.avatarUrl, it.headline) }
                    _uiState.update { state ->
                        state.copy(
                            postingCommentFor = state.postingCommentFor - workId,
                            commentsByWorkId = state.commentsByWorkId + (workId to (state.commentsByWorkId[workId].orEmpty() + HomeCommentUiModel(comment, author))),
                            projects = state.projects.map { item ->
                                if (item.work.id == workId) item.copy(work = item.work.copy(totalComments = item.work.totalComments + 1)) else item
                            }
                        )
                    }
                },
                onFailure = {
                    _uiState.update { state -> state.copy(postingCommentFor = state.postingCommentFor - workId, commentError = "Couldn't post your comment. Please try again.") }
                }
            )
        }
    }

    fun clearCommentError() {
        _uiState.update { it.copy(commentError = null) }
    }

    fun sendLinkRequest(userId: String) {
        if (userId in _uiState.value.sentLinkRequestIds || userId in _uiState.value.busyUserIds) return
        viewModelScope.launch {
            _uiState.update { it.copy(busyUserIds = it.busyUserIds + userId, actionError = null) }
            userRepository.sendLinkRequest(userId).fold(
                onSuccess = { _uiState.update { it.copy(busyUserIds = it.busyUserIds - userId, sentLinkRequestIds = it.sentLinkRequestIds + userId) } },
                onFailure = { _uiState.update { it.copy(busyUserIds = it.busyUserIds - userId, actionError = "Couldn't send the connection request.") } }
            )
        }
    }

    private fun updateProject(workId: String, transform: (WorkItem) -> WorkItem) {
        _uiState.update { state ->
            state.copy(projects = state.projects.map { item ->
                if (item.work.id == workId) item.copy(work = transform(item.work)) else item
            })
        }
    }

    companion object {
        const val PAGE_SIZE = 10
    }
}
