package com.example.dossierr.domain.repository

import android.net.Uri
import com.example.dossierr.data.remote.cloudinary.CloudinaryUploadResult

interface MediaRepository {

    // =================================================
    // Upload Image
    // =================================================

    suspend fun uploadImage(
        uri: Uri
    ): Result<CloudinaryUploadResult>


    // =================================================
    // Delete Image
    // =================================================

    suspend fun deleteImage(
        publicId: String
    ): Result<Unit>
}