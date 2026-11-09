package com.example.dossierr.data.remote.cloudinary

import android.util.Log
import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.functions.functions
import javax.inject.Inject

class CloudinaryDeleteDataSource @Inject constructor(
    private val supabaseClient: SupabaseClient
) {

    suspend fun deleteImage(
        publicId: String
    ): Result<Unit> {

        Log.d(
            "CloudinaryDelete",
            "1. deleteImage() ENTERED"
        )

        Log.d(
            "CloudinaryDelete",
            "2. publicId = [$publicId]"
        )

        return runCatching {

            Log.d(
                "CloudinaryDelete",
                "3. About to invoke Supabase Edge Function"
            )

            val response =
                supabaseClient.functions.invoke(
                    function = "delete-cloudinary-image",
                    body = mapOf(
                        "publicId" to publicId
                    )
                )

            Log.d(
                "CloudinaryDelete",
                "4. Supabase invoke() RETURNED"
            )

            Log.d(
                "CloudinaryDelete",
                "5. response = $response"
            )

            Unit

        }.onFailure { exception ->

            Log.e(
                "CloudinaryDelete",
                "ERROR inside deleteImage()",
                exception
            )
        }
    }
}