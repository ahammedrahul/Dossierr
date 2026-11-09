package com.example.dossierr.domain.model

data class Certificate(
    val id: String,
    val userId: String,
    val title: String,
    val issuer: String?,
    val certificateUrl: String,
    /** Private Supabase Storage object path persisted in the database. */
    val imageUrl: String,
    val completedAt: String?,
    val createdAt: String,
    val updatedAt: String,
    /** Short-lived URL used only to render the image. */
    val imageDisplayUrl: String? = null
)
