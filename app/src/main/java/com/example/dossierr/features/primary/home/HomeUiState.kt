package com.example.dossierr.features.primary.home

import com.example.dossierr.domain.model.PublicUserSummary
import com.example.dossierr.domain.model.WorkItem
import com.example.dossierr.domain.model.WorkItemComment

data class HomeCommentUiModel(
    val comment: WorkItemComment,
    val author: PublicUserSummary?
)

data class HomeProjectUiModel(
    val work: WorkItem,
    val owner: PublicUserSummary?,
    val portfolioProfileImageUrl: String? = null
)

data class HomeUiState(
    val isLoading: Boolean = true,
    val projects: List<HomeProjectUiModel> = emptyList(),
    val recommendations: List<PublicUserSummary> = emptyList(),
    val selectedProfession: String? = null,
    val isLoadingMore: Boolean = false,
    val hasMore: Boolean = true,
    val errorMessage: String? = null,
    val actionError: String? = null,
    val busyLikeWorkIds: Set<String> = emptySet(),
    val savedWorkIds: Set<String> = emptySet(),
    val reportedWorkIds: Set<String> = emptySet(),
    val sentLinkRequestIds: Set<String> = emptySet(),
    val busyUserIds: Set<String> = emptySet(),
    val commentsByWorkId: Map<String, List<HomeCommentUiModel>> = emptyMap(),
    val loadingCommentsFor: Set<String> = emptySet(),
    val postingCommentFor: Set<String> = emptySet(),
    val commentError: String? = null,
    val currentUserFullName: String? = null
) {
    val featuredProjects: List<HomeProjectUiModel>
        get() = projects.filter { it.work.isPinned }.take(3)

    val visibleRecommendations: List<PublicUserSummary>
        get() = recommendations.filter { person ->
            selectedProfession == null ||
                person.headline.contains(selectedProfession.removeSuffix("s"), ignoreCase = true)
        }
}
