package com.example.dossierr.data.remote.cloudinary

data class CloudinaryUploadResult(

    val publicId: String,

    val secureUrl: String,

    val resourceType: String,

    val format: String?,

    val bytes: Long?

)