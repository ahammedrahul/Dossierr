package com.example.dossierr.data.remote.dto

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class PublicUserDto(
    @SerialName("id") val id: String,
    @SerialName("username") val username: String? = null,
    @SerialName("full_name") val fullName: String? = null,
    @SerialName("avatar_url") val avatarUrl: String? = null,
    @SerialName("headline") val headline: String? = null,
    @SerialName("portfolio_profile_image_url") val portfolioProfileImageUrl: String? = null
)
