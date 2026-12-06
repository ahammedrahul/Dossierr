package com.example.dossierr.domain.model

data class PublicUserSummary(
    val id: String,
    val username: String,
    val fullName: String,
    val avatarUrl: String?,
    val headline: String,
    val portfolioProfileImageUrl: String? = null
)
