package com.example.dossierr.features.primary.profile

import com.example.dossierr.domain.model.Profession
import com.example.dossierr.domain.model.PublicUserSummary

// Simple model for profile suggestions in V1
data class SuggestedUser(
    val id: String,
    val name: String,
    val role: String,
    val avatarUrl: String? = null
)

data class ProfileUiState(

    // =================================================
    // Loading & Action States
    // =================================================

    val isLoading: Boolean = false,

    val isSendingLinkRequest: Boolean = false,

    // =================================================
    // User Identity
    // =================================================

    val userId: String = "",

    val fullName: String = "",

    val username: String = "",

    val profileImageUrl: String? = null,

    // =================================================
    // Profile Information
    // =================================================

    val headline: String = "",

    val bio: String = "",

    val location: String = "",

    // =================================================
    // Professional Information
    // =================================================

    val profession: Profession? = null,

    val skills: List<String> = emptyList(),

    val experienceLevel: String = "",

    // =================================================
    // Account Information
    // =================================================

    val email: String = "",

    val createdAt: String? = null,

    // =================================================
    // Profile Statistics
    // =================================================

    val syncedCount: Int = 0,

    val linkedPeopleCount: Int = 0,

    val linkedPeopleAvatars: List<String> = emptyList(),

    val recentLinkedUsers: List<PublicUserSummary> = emptyList(),

    val followersCount: Int = 0,

    val followingCount: Int = 0,

    val suggestedUsers: List<SuggestedUser> = emptyList(),

    // =================================================
    // Error
    // =================================================

    val errorMessage: String? = null
)