package com.example.dossierr.data.remote.supabase.database

import com.example.dossierr.data.remote.dto.UserDto
import com.example.dossierr.data.remote.dto.PublicUserDto
import com.example.dossierr.data.remote.dto.PublicProfileDto
import com.example.dossierr.data.remote.dto.IncomingLinkRequestDto
import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.postgrest.from
import io.github.jan.supabase.postgrest.postgrest
import kotlinx.serialization.json.buildJsonArray
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.put
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import java.util.Locale
import javax.inject.Inject

class UserRemoteDataSource @Inject constructor(
    private val supabaseClient: SupabaseClient
) {

    @Serializable
    private data class PortfolioImageDto(
        @SerialName("portfolio_profile_image_url")
        val portfolioProfileImageUrl: String? = null
    )

    companion object {
        private const val USERS_TABLE = "users"
        private const val PORTFOLIOS_TABLE = "portfolios"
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

    /**
     * Calls a narrowly scoped database function that returns only whether
     * this normalized username is available to the signed-in user.
     */
    suspend fun isUsernameAvailable(username: String): Boolean {
        val response = supabaseClient.postgrest.rpc(
            function = "is_username_available",
            parameters = buildJsonObject {
                put("requested_username", username.lowercase(Locale.ROOT))
            }
        )
        return response.decodeAs<Boolean>()
    }

    suspend fun getPublicUsersByIds(userIds: Set<String>): List<PublicUserDto> {
        if (userIds.isEmpty()) return emptyList()
        return supabaseClient.postgrest.rpc(
            function = "get_public_users_by_ids",
            parameters = buildJsonObject {
                put("target_user_ids", buildJsonArray { userIds.forEach { add(JsonPrimitive(it)) } })
            }
        ).decodeList()
    }

    suspend fun getPortfolioRecommendations(limit: Int): List<PublicUserDto> =
        supabaseClient.postgrest.rpc(
            function = "get_portfolio_recommendations",
            parameters = buildJsonObject { put("result_limit", limit) }
        ).decodeList()

    suspend fun searchPublicUsers(query: String): List<PublicUserDto> {
        val response = supabaseClient.postgrest.rpc(
            function = "search_public_users",
            parameters = buildJsonObject {
                put("search_term", query.trim())
            }
        )
        return response.decodeList()
    }

    suspend fun getPublicUserProfile(userId: String): PublicProfileDto? {
        val response = supabaseClient.postgrest.rpc(
            function = "get_public_user_profile",
            parameters = buildJsonObject {
                put("target_user_id", userId)
            }
        )
        return response.decodeSingleOrNull()
    }

    suspend fun sendLinkRequest(targetUserId: String): Boolean {
        val response = supabaseClient.postgrest.rpc(
            function = "send_profile_link_request",
            parameters = buildJsonObject {
                put("target_user_id", targetUserId)
            }
        )
        return response.decodeAs<Boolean>()
    }

    suspend fun getIncomingLinkRequests(): List<IncomingLinkRequestDto> =
        supabaseClient.postgrest.rpc("get_incoming_profile_link_requests").decodeList()

    suspend fun respondToLinkRequest(requestId: String, accept: Boolean) {
        supabaseClient.postgrest.rpc(
            function = "respond_to_profile_link_request",
            parameters = buildJsonObject {
                put("request_id", requestId)
                put("accept_request", accept)
            }
        )
    }

    suspend fun getLinkedPeopleCount(): Int =
        supabaseClient.postgrest.rpc("get_linked_people_count").decodeAs<Int>()

    suspend fun getProfileLinkedPeopleCount(userId: String): Int =
        supabaseClient.postgrest.rpc(
            function = "get_profile_linked_people_count",
            parameters = buildJsonObject {
                put("target_user_id", userId)
            }
        ).decodeAs<Int>()

    suspend fun unlinkProfileUser(targetUserId: String) {
        supabaseClient.postgrest.rpc(
            function = "unlink_profile_user",
            parameters = buildJsonObject {
                put("target_user_id", targetUserId)
            }
        )
    }

    /** Checks accepted links in either direction for the signed-in user. */
    suspend fun isLinkedToUser(targetUserId: String): Boolean =
        supabaseClient.postgrest.rpc(
            function = "is_profile_linked",
            parameters = buildJsonObject {
                put("target_user_id", targetUserId)
            }
        ).decodeAs<Boolean>()

    suspend fun getRecentLinkedUsers(): List<PublicUserDto> {
        val users = runCatching {
            supabaseClient.postgrest.rpc("get_recent_linked_users").decodeList<PublicUserDto>()
        }.getOrElse {
            runCatching {
                getPortfolioRecommendations(2)
            }.getOrDefault(emptyList())
        }

        return users.map { user ->
            val portfolioImageUrl = runCatching {
                supabaseClient
                    .from(PORTFOLIOS_TABLE)
                    .select {
                        filter { eq("user_id", user.id) }
                        limit(1)
                    }
                    .decodeSingleOrNull<PortfolioImageDto>()
                    ?.portfolioProfileImageUrl
            }.getOrNull()

            user.copy(portfolioProfileImageUrl = portfolioImageUrl)
        }
    }

    suspend fun getRecentLinkedUserAvatars(): List<String> {
        return getRecentLinkedUsers().mapNotNull { it.avatarUrl }.filter { it.isNotBlank() }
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