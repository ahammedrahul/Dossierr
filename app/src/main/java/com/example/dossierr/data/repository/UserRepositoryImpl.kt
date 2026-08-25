package com.example.dossierr.data.repository

import com.example.dossierr.data.remote.mapper.toDomain
import com.example.dossierr.data.remote.mapper.toDto
import com.example.dossierr.data.remote.supabase.database.UserRemoteDataSource
import com.example.dossierr.domain.model.User
import com.example.dossierr.domain.repository.AuthRepository
import com.example.dossierr.domain.repository.UserRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class UserRepositoryImpl @Inject constructor(
    private val userRemoteDataSource: UserRemoteDataSource,
    private val authRepository: AuthRepository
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