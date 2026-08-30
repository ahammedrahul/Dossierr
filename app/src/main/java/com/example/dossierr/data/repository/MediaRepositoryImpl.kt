package com.example.dossierr.data.repository

import android.net.Uri
import com.example.dossierr.data.remote.cloudinary.CloudinaryMediaDataSource
import com.example.dossierr.data.remote.cloudinary.CloudinaryUploadResult
import com.example.dossierr.domain.repository.MediaRepository
import javax.inject.Inject

class MediaRepositoryImpl @Inject constructor(
    private val cloudinaryMediaDataSource: CloudinaryMediaDataSource
) : MediaRepository {

    override suspend fun uploadImage(
        uri: Uri
    ): Result<CloudinaryUploadResult> {

        return cloudinaryMediaDataSource
            .uploadImage(uri)
    }
}