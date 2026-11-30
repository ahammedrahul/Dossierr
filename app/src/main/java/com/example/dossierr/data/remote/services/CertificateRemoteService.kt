package com.example.dossierr.data.remote.services

import android.content.ContentResolver
import android.net.Uri
import android.provider.OpenableColumns
import com.example.dossierr.data.remote.dto.CertificateDto
import com.example.dossierr.data.remote.dto.CreateCertificateDto
import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.postgrest.Postgrest
import io.github.jan.supabase.postgrest.from
import io.github.jan.supabase.postgrest.query.Order
import io.github.jan.supabase.storage.storage
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put
import java.util.UUID
import javax.inject.Inject

class CertificateRemoteService @Inject constructor(
    private val postgrest: Postgrest,
    private val supabaseClient: SupabaseClient,
    private val contentResolver: ContentResolver
) {
    private companion object {
        const val TABLE = "certificates"
        const val BUCKET = "certificates"
        const val MAX_IMAGE_BYTES = 5L * 1024L * 1024L
    }

    suspend fun getCertificates(userId: String): List<CertificateDto> =
        runCatching {
            val direct = postgrest.from(TABLE).select {
                filter { eq("user_id", userId) }
                order("created_at", Order.DESCENDING)
            }.decodeList<CertificateDto>()
            direct.ifEmpty { fetchCertificatesViaRpc(userId) }
        }.getOrElse {
            fetchCertificatesViaRpc(userId)
        }

    private suspend fun fetchCertificatesViaRpc(userId: String): List<CertificateDto> =
        runCatching {
            postgrest.rpc(
                function = "get_user_certificates",
                parameters = buildJsonObject { put("target_user_id", userId) }
            ).decodeList<CertificateDto>()
        }.getOrElse {
            runCatching {
                postgrest.rpc(
                    function = "get_public_certificates",
                    parameters = buildJsonObject { put("target_user_id", userId) }
                ).decodeList<CertificateDto>()
            }.getOrElse {
                runCatching {
                    postgrest.rpc(
                        function = "get_user_certificates",
                        parameters = buildJsonObject { put("user_id", userId) }
                    ).decodeList<CertificateDto>()
                }.getOrElse { emptyList() }
            }
        }

    suspend fun getCertificate(id: String, userId: String): CertificateDto? =
        postgrest.from(TABLE).select {
            filter {
                eq("id", id)
                eq("user_id", userId)
            }
            limit(1)
        }.decodeSingleOrNull()

    suspend fun insert(certificate: CreateCertificateDto): CertificateDto =
        postgrest.from(TABLE).insert(certificate) { select() }.decodeSingle()

    suspend fun update(certificate: CertificateDto): CertificateDto =
        postgrest.from(TABLE).update(certificate) {
            filter {
                eq("id", certificate.id)
                eq("user_id", certificate.userId)
            }
            select()
        }.decodeSingle()

    suspend fun delete(id: String, userId: String) {
        postgrest.from(TABLE).delete {
            filter {
                eq("id", id)
                eq("user_id", userId)
            }
        }
    }

    suspend fun uploadImage(userId: String, certificateId: String, uri: Uri): String =
        withContext(Dispatchers.IO) {
            val mimeType = contentResolver.getType(uri)?.lowercase()
                ?: throw IllegalArgumentException("Choose a JPG or PNG image.")
            val extension = when (mimeType) {
                "image/jpeg", "image/jpg" -> "jpg"
                "image/png" -> "png"
                else -> throw IllegalArgumentException("Only JPG and PNG images are supported.")
            }
            val bytes = contentResolver.openInputStream(uri)?.use { input ->
                val output = java.io.ByteArrayOutputStream()
                val buffer = ByteArray(16 * 1024)
                var total = 0L
                while (true) {
                    val read = input.read(buffer)
                    if (read < 0) break
                    total += read
                    require(total <= MAX_IMAGE_BYTES) { "Image must be 5 MB or smaller." }
                    output.write(buffer, 0, read)
                }
                output.toByteArray()
            } ?: throw IllegalArgumentException("The selected image could not be opened.")
            require(bytes.isNotEmpty()) { "The selected image is empty." }

            // Verify the picker-provided name when available; MIME type is the primary check.
            contentResolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)?.use { cursor ->
                if (cursor.moveToFirst()) {
                    val name = cursor.getString(0).orEmpty().lowercase()
                    require(name.isBlank() || name.endsWith(".jpg") || name.endsWith(".jpeg") || name.endsWith(".png")) {
                        "Only JPG and PNG images are supported."
                    }
                }
            }

            val path = "$userId/$certificateId.$extension"
            supabaseClient.storage.from(BUCKET).upload(path, bytes) {
                upsert = false
            }
            path
        }

    suspend fun signedImageUrl(path: String): String =
        if (path.isBlank()) ""
        else if (path.startsWith("http://", ignoreCase = true) || path.startsWith("https://", ignoreCase = true)) path
        else runCatching {
            supabaseClient.storage.from(BUCKET).createSignedUrl(path, expiresIn = kotlin.time.Duration.parse("30m"))
        }.getOrElse {
            runCatching {
                supabaseClient.storage.from(BUCKET).publicUrl(path)
            }.getOrDefault(path)
        }

    suspend fun deleteImage(path: String) {
        if (path.isNotBlank()) supabaseClient.storage.from(BUCKET).delete(path)
    }
}
