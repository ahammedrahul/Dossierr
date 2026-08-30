package com.example.dossierr.data.remote.cloudinary

import android.net.Uri
import com.cloudinary.android.MediaManager
import com.cloudinary.android.callback.ErrorInfo
import com.cloudinary.android.callback.UploadCallback
import com.example.dossierr.BuildConfig
import kotlinx.coroutines.suspendCancellableCoroutine
import javax.inject.Inject
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException

class CloudinaryMediaDataSource @Inject constructor() {

    suspend fun uploadImage(
        uri: Uri
    ): Result<CloudinaryUploadResult> {

        return runCatching {

            suspendCancellableCoroutine { continuation ->

                val requestId =
                    MediaManager
                        .get()
                        .upload(uri)
                        .unsigned(
                            BuildConfig.CLOUDINARY_UPLOAD_PRESET
                        )
                        .callback(
                            object : UploadCallback {

                                override fun onStart(
                                    requestId: String
                                ) {
                                }

                                override fun onProgress(
                                    requestId: String,
                                    bytes: Long,
                                    totalBytes: Long
                                ) {
                                }

                                override fun onSuccess(
                                    requestId: String,
                                    resultData: Map<*, *>
                                ) {

                                    val publicId =
                                        resultData["public_id"]
                                            ?.toString()
                                            ?: throw IllegalStateException(
                                                "Cloudinary response does not contain public_id"
                                            )

                                    val secureUrl =
                                        resultData["secure_url"]
                                            ?.toString()
                                            ?: throw IllegalStateException(
                                                "Cloudinary response does not contain secure_url"
                                            )

                                    val resourceType =
                                        resultData["resource_type"]
                                            ?.toString()
                                            ?: "image"

                                    val format =
                                        resultData["format"]
                                            ?.toString()

                                    val bytes =
                                        (resultData["bytes"] as? Number)
                                            ?.toLong()

                                    continuation.resume(

                                        CloudinaryUploadResult(

                                            publicId =
                                                publicId,

                                            secureUrl =
                                                secureUrl,

                                            resourceType =
                                                resourceType,

                                            format =
                                                format,

                                            bytes =
                                                bytes
                                        )
                                    )
                                }

                                override fun onError(
                                    requestId: String,
                                    error: ErrorInfo
                                ) {

                                    continuation.resumeWithException(

                                        IllegalStateException(
                                            error.description
                                        )
                                    )
                                }

                                override fun onReschedule(
                                    requestId: String,
                                    error: ErrorInfo
                                ) {
                                }
                            }
                        )
                        .dispatch()

                continuation.invokeOnCancellation {

                    MediaManager
                        .get()
                        .cancelRequest(
                            requestId
                        )
                }
            }
        }
    }
}