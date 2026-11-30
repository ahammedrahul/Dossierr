package com.example.dossierr.data.remote.dto

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class CreateCertificateDto(
    val id: String,
    @SerialName("user_id") val userId: String,
    val title: String,
    val issuer: String? = null,
    @SerialName("certificate_url") val certificateUrl: String,
    @SerialName("image_url") val imageUrl: String,
    @SerialName("completed_at") val completedAt: String? = null
)
