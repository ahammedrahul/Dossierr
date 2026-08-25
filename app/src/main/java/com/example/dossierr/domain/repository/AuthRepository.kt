package com.example.dossierr.domain.repository

import com.example.dossierr.domain.model.User

interface AuthRepository {

    // =================================================
    // Login
    // =================================================

    suspend fun login(
        email: String,
        password: String
    ): Result<User>

    // =================================================
    // Register
    // =================================================

    suspend fun register(
        fullName: String,
        email: String,
        password: String
    ): Result<User>

    // =================================================
    // Logout
    // =================================================

    suspend fun logout(): Result<Unit>

    // =================================================
    // Current User
    // =================================================

    fun getCurrentUser(): User?

    // =================================================
    // Login Status
    // =================================================

    fun isLoggedIn(): Boolean
}