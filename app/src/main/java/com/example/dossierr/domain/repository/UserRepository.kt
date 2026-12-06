package com.example.dossierr.domain.repository

import com.example.dossierr.domain.model.User
import com.example.dossierr.domain.model.PublicUserSummary
import com.example.dossierr.domain.model.IncomingLinkRequest
import com.example.dossierr.domain.model.ProfileLinkStatus
import kotlinx.coroutines.flow.Flow

interface UserRepository {

    /**
     * Returns the currently logged-in user's profile.
     *
     * Returns null when:
     * - No user is authenticated
     * - The user's profile does not exist yet
     */
    suspend fun getCurrentUser(): Result<User?>

    /**
     * Returns a user by their unique user ID.
     */
    suspend fun getUserById(
        userId: String
    ): Result<User?>

    /** Checks username availability without exposing profile data. */
    suspend fun isUsernameAvailable(username: String): Result<Boolean>

    suspend fun searchPublicUsers(query: String): Result<List<PublicUserSummary>>

    suspend fun getPublicUsersByIds(userIds: Set<String>): Result<List<PublicUserSummary>>

    suspend fun getPortfolioRecommendations(limit: Int = 12): Result<List<PublicUserSummary>>

    suspend fun getPublicUserProfile(userId: String): Result<User?>

    /** Returns true when a new request was created, false when one is already pending. */
    suspend fun sendLinkRequest(targetUserId: String): Result<Boolean>

    suspend fun getLocallySentLinkRequestIds(): Result<Set<String>>

    suspend fun getIncomingLinkRequests(): Result<List<IncomingLinkRequest>>

    suspend fun respondToLinkRequest(requestId: String, accept: Boolean): Result<Unit>

    suspend fun getLinkedPeopleCount(): Result<Int>

    suspend fun getProfileLinkedPeopleCount(userId: String): Result<Int>

    suspend fun unlinkProfileUser(targetUserId: String): Result<Unit>

    suspend fun getRecentLinkedUserAvatars(): Result<List<String>>

    suspend fun getRecentLinkedUsers(): Result<List<PublicUserSummary>>

    suspend fun getLinkStatus(targetUserId: String): Result<ProfileLinkStatus>

    suspend fun setLinkStatus(targetUserId: String, status: ProfileLinkStatus): Result<Unit>

    suspend fun isPortfolioLiked(portfolioId: String): Result<Boolean>

    suspend fun setPortfolioLiked(portfolioId: String, liked: Boolean): Result<Unit>

    /**
     * Observes the current user's profile.
     *
     * Useful for screens that should automatically
     * update when profile information changes.
     */
    fun observeCurrentUser(): Flow<User?>

    // =================================================
    // Create User
    // =================================================

    /**
     * Creates a new user profile.
     *
     * This is used after authentication when the
     * authenticated user does not yet have a profile
     * row in the database.
     *
     * The user's ID should be the same ID generated
     * by Supabase Auth.
     */
    suspend fun createUser(
        user: User
    ): Result<User>

    // =================================================
    // Update User
    // =================================================

    /**
     * Updates an existing user's profile information.
     */
    suspend fun updateUser(
        user: User
    ): Result<User>

    /**
     * Updates the user's profile image.
     *
     * The actual image upload should be handled by
     * AvatarStorageDataSource. This repository only
     * stores the resulting URL in the user's profile.
     */
    suspend fun updateAvatarUrl(
        userId: String,
        avatarUrl: String?
    ): Result<Unit>

    /**
     * Checks whether a user profile exists.
     */
    suspend fun userExists(
        userId: String
    ): Result<Boolean>
}