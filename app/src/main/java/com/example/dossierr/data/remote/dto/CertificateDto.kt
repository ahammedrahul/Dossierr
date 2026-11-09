package com.example.dossierr.data.remote.dto

import com.example.dossierr.domain.model.Certificate
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class CertificateDto(
    val id: String,
    @SerialName("user_id") val userId: String,
    val title: String,
    val issuer: String? = null,
    @SerialName("certificate_url") val certificateUrl: String,
    @SerialName("image_url") val imageUrl: String,
    @SerialName("completed_at") val completedAt: String? = null,
    @SerialName("created_at") val createdAt: String,
    @SerialName("updated_at") val updatedAt: String
) {
    fun toDomain(imageDisplayUrl: String? = null) = Certificate(
        id = id,
        userId = userId,
        title = title,
        issuer = issuer,
        certificateUrl = certificateUrl,
        imageUrl = imageUrl,
        completedAt = completedAt,
        createdAt = createdAt,
        updatedAt = updatedAt,
        imageDisplayUrl = imageDisplayUrl
    )

    companion object {
        fun from(certificate: Certificate, imagePath: String = certificate.imageUrl) = CertificateDto(
            id = certificate.id,
            userId = certificate.userId,
            title = certificate.title,
            issuer = certificate.issuer,
            certificateUrl = certificate.certificateUrl,
            imageUrl = imagePath,
            completedAt = certificate.completedAt,
            createdAt = certificate.createdAt,
            updatedAt = certificate.updatedAt
        )
    }
}
