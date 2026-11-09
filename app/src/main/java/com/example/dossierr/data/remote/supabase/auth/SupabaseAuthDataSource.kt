package com.example.dossierr.data.remote.supabase.auth

import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.auth.auth
import io.github.jan.supabase.auth.providers.Google
import io.github.jan.supabase.auth.providers.builtin.Email
import io.github.jan.supabase.auth.user.UserInfo
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put
import javax.inject.Inject
import javax.inject.Singleton
import kotlin.time.ExperimentalTime


@Singleton
class SupabaseAuthDataSource @Inject constructor(
    private val supabaseClient: SupabaseClient
) {

    // =================================================
    // Register
    // =================================================

    suspend fun register(
        fullName: String,
        email: String,
        password: String
    ) {

        supabaseClient.auth.signUpWith(
            provider = Email,
            redirectUrl = "dossierr://auth/callback"
        ) {

            this.email = email
            this.password = password

            // Store the full name in Supabase Auth metadata.
            // We will use this later when creating the
            // user's profile in the public.users table.
            data = buildJsonObject {
                put(
                    key = "full_name",
                    value = fullName.trim()
                )
            }
        }
    }

    suspend fun signInWithGoogle() {
        supabaseClient.auth.signInWith(Google)
    }

    // =================================================
    // Login
    // =================================================

    suspend fun login(
        email: String,
        password: String
    ) {

        supabaseClient.auth.signInWith(
            provider = Email
        ) {

            this.email = email
            this.password = password
        }
    }

    // =================================================
    // Forgot Password
    // =================================================

    suspend fun sendPasswordResetEmail(
        email: String
    ) {

        supabaseClient.auth.resetPasswordForEmail(
            email = email,
            redirectUrl = "dossierr://auth/callback"
        )
    }

    // =================================================
    // Logout
    // =================================================

    suspend fun logout() {

        supabaseClient.auth.signOut()
    }

    // =================================================
    // Current Authenticated User
    // =================================================

    fun getCurrentUser(): UserInfo? {

        return supabaseClient
            .auth
            .currentUserOrNull()
    }

    // =================================================
    // Login Status
    // =================================================

    fun isLoggedIn(): Boolean {

        return supabaseClient
            .auth
            .currentSessionOrNull() != null
    }

    // =================================================
    // Email Verification Status
    // =================================================

    /**
     * Refreshes the current authenticated user and checks
     * whether their email address has been verified.
     */
    @OptIn(ExperimentalTime::class)
    suspend fun isEmailVerified(): Boolean {

        supabaseClient.auth
            .retrieveUserForCurrentSession(
                updateSession = true
            )

        val user =
            supabaseClient
                .auth
                .currentUserOrNull()

        return user?.emailConfirmedAt != null
    }
}