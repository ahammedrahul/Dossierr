package com.example.dossierr.features.primary.profile

import com.example.dossierr.domain.model.Profession

data class ProfileUiState(

    // =================================================
    // Loading
    // =================================================

    val isLoading: Boolean = false,

    // =================================================
    // User Identity
    // =================================================

    val fullName: String = "",

    val username: String = "",

    /**
     * Profile avatar only.
     *
     * This is NOT the portfolio image.
     */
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

    /**
     * These will later be loaded from their
     * respective repositories/database tables.
     *
     * For now they remain zero instead of
     * displaying fake hardcoded data.
     */
    val syncedCount: Int = 0,

    val followersCount: Int = 0,

    val followingCount: Int = 0,

    // =================================================
    // Selected Content Category
    // =================================================

    val selectedContentType: ProfileContentType =
        ProfileContentType.POSTS,

    // =================================================
    // Profile Content
    // =================================================

    /**
     * These will later contain the user's
     * real uploaded content.
     *
     * The Profile page will work similarly
     * to Instagram:
     *
     * Profile Header
     *      ↓
     * Content Tabs
     *      ↓
     * User Content
     */
    val posts: List<ProfileContentItem> =
        emptyList(),

    val images: List<ProfileContentItem> =
        emptyList(),

    val videos: List<ProfileContentItem> =
        emptyList(),

    val vlogs: List<ProfileContentItem> =
        emptyList(),


    // =================================================
    // Error
    // =================================================

    val errorMessage: String? = null
)

// =====================================================
// Profile Content Type
// =====================================================

enum class ProfileContentType {

    POSTS,

    IMAGES,

    VIDEOS,

    VLOGS
}

// =====================================================
// Profile Content Item
// =====================================================

data class ProfileContentItem(

    val id: String,

    val title: String = "",

    val description: String = "",

    val mediaUrl: String? = null,

    val thumbnailUrl: String? = null,

    val createdAt: String = ""
)