package com.example.dossierr.features.primary.shared.media

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable

/**
 * Reusable image picker for Dossierr.
 *
 * Uses Android's system Photo Picker.
 *
 * This component is responsible only for selecting
 * an image from the user's device.
 *
 * It does NOT:
 *
 * - crop the image
 * - upload the image
 * - update Supabase
 * - communicate with Cloudinary
 */
@Composable
fun rememberImagePicker(
    onImageSelected: (Uri) -> Unit
): () -> Unit {

    val imagePicker =
        rememberLauncherForActivityResult(
            contract =
                ActivityResultContracts.PickVisualMedia()
        ) { uri: Uri? ->

            if (uri != null) {

                onImageSelected(
                    uri
                )
            }
        }

    return {

        imagePicker.launch(
            PickVisualMediaRequest(
                ActivityResultContracts.PickVisualMedia.ImageOnly
            )
        )
    }
}