package com.example.dossierr.data.repository

import com.example.dossierr.data.remote.supabase.auth.SupabaseAuthDataSource
import com.example.dossierr.domain.model.User
import com.example.dossierr.domain.repository.AuthRepository
import io.github.jan.supabase.auth.user.UserInfo
import javax.inject.Inject
import javax.inject.Singleton
import kotlin.time.ExperimentalTime

@Singleton
class AuthRepositoryImpl @Inject constructor(
    private val authDataSource: SupabaseAuthDataSource
) : AuthRepository {

    // =================================================
    // Login
    // =================================================

    override suspend fun login(
        email: String,
        password: String
    ): Result<User> {

        return runCatching {

            authDataSource.login(
                email = email,
                password = password
            )

            val authUser =
                authDataSource.getCurrentUser()
                    ?: error(
                        "Unable to get authenticated user after login."
                    )

            authUser.toDomainUser()
        }
    }

    // =================================================
    // Register
    // =================================================

    override suspend fun register(
        fullName: String,
        email: String,
        password: String
    ): Result<User> {

        return runCatching {

            authDataSource.register(
                fullName = fullName,
                email = email,
                password = password
            )

            val authUser =
                authDataSource.getCurrentUser()
                    ?: error(
                        "Registration succeeded, but no active user session is available. Please verify your email and sign in."
                    )

            authUser.toDomainUser()
        }
    }

    // =================================================
    // Logout
    // =================================================

    override suspend fun logout(): Result<Unit> {

        return runCatching {
            authDataSource.logout()
        }
    }

    // =================================================
    // Current User
    // =================================================

    override fun getCurrentUser(): User? {

        return authDataSource
            .getCurrentUser()
            ?.toDomainUser()
    }

    // =================================================
    // Login Status
    // =================================================

    override fun isLoggedIn(): Boolean {

        return authDataSource.isLoggedIn()
    }
}

// =====================================================
// Supabase Auth User -> Domain User
// =====================================================

@OptIn(ExperimentalTime::class)
private fun UserInfo.toDomainUser(): User {

    val fullName =
        userMetadata
            ?.get("full_name")
            ?.toString()
            ?.removeSurrounding("\"")
            .orEmpty()

    return User(
        id = id,
        email = email.orEmpty(),
        fullName = fullName,
        isEmailVerified = emailConfirmedAt != null
    )
}