package com.example.dossierr.data.remote.supabase.database

import com.example.dossierr.data.remote.dto.UserDto
import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.postgrest.from
import javax.inject.Inject

class UserRemoteDataSource @Inject constructor(
    private val supabaseClient: SupabaseClient
) {

    companion object {
        private const val USERS_TABLE = "users"
    }

    // =================================================
    // Get User By ID
    // =================================================

    suspend fun getUserById(
        userId: String
    ): UserDto? {

        return supabaseClient
            .from(USERS_TABLE)
            .select {
                filter {
                    eq("id", userId)
                }
            }
            .decodeSingleOrNull<UserDto>()
    }

    // =================================================
    // Create User Profile
    // =================================================

    suspend fun createUser(
        user: UserDto
    ): UserDto {

        return supabaseClient
            .from(USERS_TABLE)
            .insert(user) {
                select()
            }
            .decodeSingle<UserDto>()
    }

    // =================================================
    // Update User
    // =================================================

    suspend fun updateUser(
        user: UserDto
    ): UserDto {

        return supabaseClient
            .from(USERS_TABLE)
            .update(user) {
                select()

                filter {
                    eq("id", user.id)
                }
            }
            .decodeSingle<UserDto>()
    }

    // =================================================
    // Update Profession
    // =================================================

    suspend fun updateProfession(
        userId: String,
        profession: String
    ): UserDto {

        return supabaseClient
            .from(USERS_TABLE)
            .update(
                {
                    set(
                        "profession",
                        profession
                    )
                }
            ) {
                select()

                filter {
                    eq("id", userId)
                }
            }
            .decodeSingle<UserDto>()
    }



    // =================================================
    // Update Avatar URL
    // =================================================



    suspend fun updateAvatarUrl(
        userId: String,
        avatarUrl: String?
    ) {

        supabaseClient
            .from(USERS_TABLE)
            .update(
                {
                    set(
                        "avatar_url",
                        avatarUrl
                    )
                }
            ) {
                filter {
                    eq("id", userId)
                }
            }
    }

    // =================================================
    // Check User Exists
    // =================================================

    suspend fun userExists(
        userId: String
    ): Boolean {

        return getUserById(
            userId = userId
        ) != null
    }
}