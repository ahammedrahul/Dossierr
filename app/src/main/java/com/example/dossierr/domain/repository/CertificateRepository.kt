package com.example.dossierr.domain.repository

import android.net.Uri
import com.example.dossierr.domain.model.Certificate

interface CertificateRepository {
    suspend fun getCertificates(userId: String): Result<List<Certificate>>
    suspend fun addCertificate(certificate: Certificate, imageUri: Uri): Result<Certificate>
    suspend fun updateCertificate(certificate: Certificate, replacementImage: Uri?): Result<Certificate>
    suspend fun deleteCertificate(id: String, userId: String): Result<Boolean>
}
