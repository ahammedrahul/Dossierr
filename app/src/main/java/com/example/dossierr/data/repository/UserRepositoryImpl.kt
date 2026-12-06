package com.example.dossierr.data.repository

import android.content.Context
import com.example.dossierr.data.remote.mapper.toDomain
import com.example.dossierr.data.remote.mapper.toDto
import com.example.dossierr.data.remote.supabase.database.UserRemoteDataSource
import com.example.dossierr.domain.model.User
import com.example.dossierr.domain.model.PublicUserSummary
import com.example.dossierr.domain.model.IncomingLinkRequest
import com.example.dossierr.domain.model.ProfileLinkStatus
import com.example.dossierr.domain.repository.AuthRepository
import com.example.dossierr.domain.repository.UserRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import java.util.Locale
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class UserRepositoryImpl @Inject constructor(
    private val userRemoteDataSource: UserRemoteDataSource,
    private val authRepository: AuthRepository,
    @ApplicationContext private val context: Context
) : UserRepository {

    // =================================================
    // Get Current User
    // =================================================

    /**
     * Returns the profile of the currently
     * authenticated user.
     *
     * Returns null when:
     *
     * - No user is authenticated.
     * - The authenticated user does not yet have
     *   a profile in the users table.
     */
    override suspend fun getCurrentUser(): Result<User?> {

        return runCatching {

            val authenticatedUser =
                authRepository.getCurrentUser()
                    ?: return@runCatching null

            userRemoteDataSource
                .getUserById(
                    userId = authenticatedUser.id
                )
                ?.toDomain()
        }
    }

    // =================================================
    // Get User By ID
    // =================================================

    /**
     * Returns a user profile using
     * the provided user ID.
     */
    override suspend fun getUserById(
        userId: String
    ): Result<User?> {

        return runCatching {

            userRemoteDataSource
                .getUserById(
                    userId = userId
                )
                ?.toDomain()
        }
    }

    override suspend fun isUsernameAvailable(username: String): Result<Boolean> {
        return runCatching {
            userRemoteDataSource.isUsernameAvailable(username.lowercase(Locale.ROOT))
        }
    }

    override suspend fun searchPublicUsers(query: String): Result<List<PublicUserSummary>> = runCatching {
        userRemoteDataSource.searchPublicUsers(query).map { result ->
            PublicUserSummary(result.id, result.username.orEmpty(), result.fullName.orEmpty(), result.avatarUrl, result.headline.orEmpty(), result.portfolioProfileImageUrl)
        }
    }

    override suspend fun getPortfolioRecommendations(limit: Int): Result<List<PublicUserSummary>> = runCatching {
        userRemoteDataSource.getPortfolioRecommendations(limit).map { result ->
            PublicUserSummary(result.id, result.username.orEmpty(), result.fullName.orEmpty(), result.avatarUrl, result.headline.orEmpty(), result.portfolioProfileImageUrl)
        }
    }

    override suspend fun getPublicUsersByIds(userIds: Set<String>): Result<List<PublicUserSummary>> = runCatching {
        userRemoteDataSource.getPublicUsersByIds(userIds).map { result ->
            PublicUserSummary(result.id, result.username.orEmpty(), result.fullName.orEmpty(), result.avatarUrl, result.headline.orEmpty(), result.portfolioProfileImageUrl)
        }
    }

    override suspend fun getPublicUserProfile(userId: String): Result<User?> {
        return runCatching {
            userRemoteDataSource.getPublicUserProfile(userId)?.let { profile ->
                User(
                    id = profile.id,
                    email = "",
                    username = profile.username.orEmpty(),
                    fullName = profile.fullName.orEmpty(),
                    avatarUrl = profile.avatarUrl,
                    headline = profile.headline.orEmpty(),
                    bio = profile.bio,
                    location = profile.location.orEmpty(),
                    profession = profile.profession?.let(com.example.dossierr.domain.model.Profession::fromValue),
                    skills = profile.skills.orEmpty(),
                    experienceLevel = profile.experienceLevel.orEmpty()
                )
            }
        }
    }

    override suspend fun sendLinkRequest(targetUserId: String): Result<Boolean> = runCatching {
        val created = userRemoteDataSource.sendLinkRequest(targetUserId)
        val userId = authRepository.getCurrentUser()?.id
        if (!userId.isNullOrBlank()) {
            val prefs = context.getSharedPreferences("link_request_cache", Context.MODE_PRIVATE)
            val key = "sent_$userId"
            val updatedIds = prefs.getStringSet(key, emptySet()).orEmpty().toMutableSet().apply { add(targetUserId) }
            prefs.edit().putStringSet(key, updatedIds).apply()
            prefs.edit().putString("status_${userId}_$targetUserId", ProfileLinkStatus.LINKING.name).apply()
        }
        created
    }

    override suspend fun getLocallySentLinkRequestIds(): Result<Set<String>> = runCatching {
        val userId = authRepository.getCurrentUser()?.id ?: return@runCatching emptySet()
        context.getSharedPreferences("link_request_cache", Context.MODE_PRIVATE)
            .getStringSet("sent_$userId", emptySet()).orEmpty().toSet()
    }

    override suspend fun getIncomingLinkRequests(): Result<List<IncomingLinkRequest>> = runCatching {
        userRemoteDataSource.getIncomingLinkRequests().map { request ->
            IncomingLinkRequest(
                id = request.requestId,
                senderId = request.senderId,
                senderName = request.senderFullName.orEmpty().ifBlank { "Dossierr user" },
                senderUsername = request.senderUsername,
                createdAt = request.createdAt
            )
        }
    }

    override suspend fun respondToLinkRequest(requestId: String, accept: Boolean): Result<Unit> = runCatching {
        val requests = userRemoteDataSource.getIncomingLinkRequests()
        val targetRequest = requests.find { it.requestId == requestId }
        userRemoteDataSource.respondToLinkRequest(requestId, accept)
        if (accept && targetRequest != null) {
            val userId = authRepository.getCurrentUser()?.id
            if (!userId.isNullOrBlank()) {
                setLinkStatus(targetRequest.senderId, ProfileLinkStatus.LINKED)
            }
        }
    }

    override suspend fun getLinkedPeopleCount(): Result<Int> = runCatching {
        userRemoteDataSource.getLinkedPeopleCount()
    }

    override suspend fun getProfileLinkedPeopleCount(userId: String): Result<Int> = runCatching {
        userRemoteDataSource.getProfileLinkedPeopleCount(userId)
    }

    override suspend fun unlinkProfileUser(targetUserId: String): Result<Unit> = runCatching {
        userRemoteDataSource.unlinkProfileUser(targetUserId)
        setLinkStatus(targetUserId, ProfileLinkStatus.NOT_LINKED).getOrThrow()
    }

    override suspend fun getRecentLinkedUserAvatars(): Result<List<String>> = runCatching {
        userRemoteDataSource.getRecentLinkedUserAvatars()
    }

    override suspend fun getRecentLinkedUsers(): Result<List<PublicUserSummary>> = runCatching {
        userRemoteDataSource.getRecentLinkedUsers().map { result ->
            PublicUserSummary(
                id = result.id,
                username = result.username.orEmpty(),
                fullName = result.fullName.orEmpty(),
                avatarUrl = result.avatarUrl,
                headline = result.headline.orEmpty(),
                portfolioProfileImageUrl = result.portfolioProfileImageUrl
            )
        }
    }

    override suspend fun getLinkStatus(targetUserId: String): Result<ProfileLinkStatus> = runCatching {
        val userId = authRepository.getCurrentUser()?.id ?: return@runCatching ProfileLinkStatus.NOT_LINKED
        val prefs = context.getSharedPreferences("link_request_cache", Context.MODE_PRIVATE)

        // The requester may still have LINKING cached locally after the recipient
        // accepted. Reconcile that stale state with the server's accepted links.
        val isLinkedRemotely = runCatching {
            userRemoteDataSource.isLinkedToUser(targetUserId)
        }.getOrDefault(false)
        if (isLinkedRemotely) {
            prefs.edit()
                .putString("status_${userId}_$targetUserId", ProfileLinkStatus.LINKED.name)
                .putStringSet(
                    "sent_$userId",
                    prefs.getStringSet("sent_$userId", emptySet()).orEmpty()
                        .toMutableSet()
                        .apply { remove(targetUserId) }
                )
                .apply()
            return@runCatching ProfileLinkStatus.LINKED
        }

        val savedStatusStr = prefs.getString("status_${userId}_$targetUserId", null)
        if (savedStatusStr != null) {
            return@runCatching try {
                ProfileLinkStatus.valueOf(savedStatusStr)
            } catch (_: Exception) {
                ProfileLinkStatus.NOT_LINKED
            }
        }
        val sentRequests = prefs.getStringSet("sent_$userId", emptySet()).orEmpty()
        if (targetUserId in sentRequests) {
            return@runCatching ProfileLinkStatus.LINKING
        }
        ProfileLinkStatus.NOT_LINKED
    }

    override suspend fun setLinkStatus(targetUserId: String, status: ProfileLinkStatus): Result<Unit> = runCatching {
        val userId = authRepository.getCurrentUser()?.id ?: return@runCatching
        val prefs = context.getSharedPreferences("link_request_cache", Context.MODE_PRIVATE)
        val sentRequests = prefs.getStringSet("sent_$userId", emptySet()).orEmpty().toMutableSet()
        when (status) {
            ProfileLinkStatus.LINKING -> sentRequests.add(targetUserId)
            ProfileLinkStatus.LINKED,
            ProfileLinkStatus.NOT_LINKED -> sentRequests.remove(targetUserId)
        }
        prefs.edit()
            .putString("status_${userId}_$targetUserId", status.name)
            .putStringSet("sent_$userId", sentRequests)
            .apply()
    }

    override suspend fun isPortfolioLiked(portfolioId: String): Result<Boolean> = runCatching {
        val userId = authRepository.getCurrentUser()?.id ?: return@runCatching false
        val prefs = context.getSharedPreferences("portfolio_likes_cache", Context.MODE_PRIVATE)
        prefs.getBoolean("liked_${userId}_$portfolioId", false)
    }

    override suspend fun setPortfolioLiked(portfolioId: String, liked: Boolean): Result<Unit> = runCatching {
        val userId = authRepository.getCurrentUser()?.id ?: return@runCatching
        val prefs = context.getSharedPreferences("portfolio_likes_cache", Context.MODE_PRIVATE)
        prefs.edit().putBoolean("liked_${userId}_$portfolioId", liked).apply()
    }

    // =================================================
    // Observe Current User
    // =================================================

    /**
     * Emits the current user's profile.
     *
     * Currently this performs a one-time fetch.
     *
     * Supabase Realtime support can be added later
     * if live profile updates are required.
     */
    override fun observeCurrentUser(): Flow<User?> {

        return flow {

            val result =
                getCurrentUser()

            emit(
                result.getOrNull()
            )
        }
    }

    // =================================================
    // Create User
    // =================================================

    /**
     * Creates a new profile in the users table.
     *
     * The user's ID should match the ID generated
     * by Supabase Auth.
     */
    override suspend fun createUser(
        user: User
    ): Result<User> {

        return runCatching {

            userRemoteDataSource
                .createUser(
                    user = user.toDto()
                )
                .toDomain()
        }
    }

    // =================================================
    // Update User
    // =================================================

    /**
     * Updates an existing user profile
     * in the users table.
     */
    override suspend fun updateUser(
        user: User
    ): Result<User> {

        return runCatching {

            userRemoteDataSource
                .updateUser(
                    user = user.toDto()
                )
                .toDomain()
        }
    }

    // =================================================
    // Update Avatar URL
    // =================================================

    /**
     * Updates only the avatar URL of
     * an existing user profile.
     */
    override suspend fun updateAvatarUrl(
        userId: String,
        avatarUrl: String?
    ): Result<Unit> {

        return runCatching {

            userRemoteDataSource
                .updateAvatarUrl(
                    userId = userId,
                    avatarUrl = avatarUrl
                )
        }
    }

    // =================================================
    // Check User Exists
    // =================================================

    /**
     * Checks whether a profile exists
     * in the users table for the given ID.
     */
    override suspend fun userExists(
        userId: String
    ): Result<Boolean> {

        return runCatching {

            userRemoteDataSource
                .userExists(
                    userId = userId
                )
        }
    }
}