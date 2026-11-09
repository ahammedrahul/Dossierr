package com.example.dossierr.data.repository

import android.net.Uri
import android.util.Log
import com.example.dossierr.data.remote.dto.CertificateDto
import com.example.dossierr.data.remote.dto.CreateCertificateDto
import com.example.dossierr.data.remote.services.CertificateRemoteService
import com.example.dossierr.domain.model.Certificate
import com.example.dossierr.domain.repository.CertificateRepository
import java.util.UUID
import javax.inject.Inject

class CertificateRepositoryImpl @Inject constructor(
    private val remote: CertificateRemoteService
) : CertificateRepository {

    override suspend fun getCertificates(userId: String): Result<List<Certificate>> = runCatching {
        remote.getCertificates(userId).map { dto ->
            dto.toDomain(runCatching { remote.signedImageUrl(dto.imageUrl) }.getOrNull())
        }
    }

    override suspend fun addCertificate(certificate: Certificate, imageUri: Uri): Result<Certificate> = runCatching {
        val id = certificate.id.ifBlank { UUID.randomUUID().toString() }
        val path = remote.uploadImage(certificate.userId, id, imageUri)
        try {
            remote.insert(
                CreateCertificateDto(
                    id = id,
                    userId = certificate.userId,
                    title = certificate.title,
                    issuer = certificate.issuer,
                    certificateUrl = certificate.certificateUrl,
                    imageUrl = path,
                    completedAt = certificate.completedAt
                )
            ).toDomain(runCatching { remote.signedImageUrl(path) }.getOrNull())
        } catch (error: Throwable) {
            runCatching { remote.deleteImage(path) }
            throw error
        }
    }

    override suspend fun updateCertificate(certificate: Certificate, replacementImage: Uri?): Result<Certificate> = runCatching {
        val existing = remote.getCertificate(certificate.id, certificate.userId)
            ?: throw IllegalStateException("Certificate no longer exists.")
        val newPath = replacementImage?.let {
            remote.uploadImage(certificate.userId, "${certificate.id}-${UUID.randomUUID()}", it)
        } ?: existing.imageUrl

        val updated = try {
            remote.update(CertificateDto.from(certificate, newPath))
        } catch (error: Throwable) {
            if (replacementImage != null) runCatching { remote.deleteImage(newPath) }
            throw error
        }

        if (replacementImage != null && existing.imageUrl != newPath) {
            runCatching { remote.deleteImage(existing.imageUrl) }
                .onFailure { Log.w("Certificates", "Old certificate image cleanup failed", it) }
        }
        updated.toDomain(runCatching { remote.signedImageUrl(newPath) }.getOrNull())
    }

    override suspend fun deleteCertificate(id: String, userId: String): Result<Boolean> = runCatching {
        val existing = remote.getCertificate(id, userId)
            ?: throw IllegalStateException("Certificate no longer exists.")
        remote.delete(id, userId)
        try {
            remote.deleteImage(existing.imageUrl)
            true
        } catch (error: Exception) {
            Log.w("Certificates", "Certificate was deleted but image cleanup failed", error)
            false
        }
    }
}
