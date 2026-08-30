package com.example.dossierr.features.primary.shared.media

import android.app.Activity
import android.content.Context
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import com.yalantis.ucrop.UCrop
import java.io.File

/**
 * Defines the crop format required by the image.
 */
enum class ImageCropType {

    /**
     * Portfolio cover/banner.
     *
     * Aspect ratio:
     * 16 : 9
     */
    COVER,

    /**
     * Portfolio profile image.
     *
     * Aspect ratio:
     * 1 : 1
     */
    PROFILE
}


/**
 * Reusable uCrop launcher for Dossierr.
 *
 * Responsibility:
 *
 * - receive the original image Uri
 * - configure the crop ratio
 * - launch uCrop
 * - return the cropped Uri
 * - report cancellation/errors
 *
 * This class does NOT:
 *
 * - upload images
 * - communicate with Cloudinary
 * - communicate with Supabase
 * - know about Portfolio
 * - know about WorkItem
 * - know about Certificates
 */
@Composable
fun rememberImageCropper(
    context: Context,
    onCropCompleted: (Uri) -> Unit,
    onCropCancelled: () -> Unit = {},
    onCropError: (Throwable) -> Unit = {}
): (Uri, ImageCropType) -> Unit {

    val cropLauncher =
        rememberLauncherForActivityResult(
            contract =
                ActivityResultContracts.StartActivityForResult()
        ) { result ->

            // -------------------------------------------------
            // Crop completed
            // -------------------------------------------------

            if (
                result.resultCode ==
                Activity.RESULT_OK
            ) {

                val croppedUri =
                    result.data?.let { intent ->

                        UCrop.getOutput(
                            intent
                        )
                    }

                if (croppedUri != null) {

                    onCropCompleted(
                        croppedUri
                    )

                } else {

                    onCropError(
                        IllegalStateException(
                            "Crop completed but no image was returned."
                        )
                    )
                }

                return@rememberLauncherForActivityResult
            }


            // -------------------------------------------------
            // Crop cancelled
            // -------------------------------------------------

            if (
                result.resultCode ==
                Activity.RESULT_CANCELED
            ) {

                onCropCancelled()

                return@rememberLauncherForActivityResult
            }


            // -------------------------------------------------
            // Crop failed
            // -------------------------------------------------

            val cropError =
                result.data?.let { intent ->

                    UCrop.getError(
                        intent
                    )
                }

            onCropError(
                cropError
                    ?: IllegalStateException(
                        "Image cropping failed."
                    )
            )
        }


    // ---------------------------------------------------------
    // Return crop function
    // ---------------------------------------------------------

    return remember(cropLauncher) {

        { sourceUri: Uri, cropType: ImageCropType ->

            // -------------------------------------------------
            // Create temporary output file
            // -------------------------------------------------

            val outputFile =
                File(
                    context.cacheDir,
                    "cropped_${System.currentTimeMillis()}.jpg"
                )

            val destinationUri =
                Uri.fromFile(
                    outputFile
                )


            // -------------------------------------------------
            // Create uCrop request
            // -------------------------------------------------

            val cropRequest =
                UCrop.of(
                    sourceUri,
                    destinationUri
                )


            // -------------------------------------------------
            // Configure aspect ratio
            // -------------------------------------------------

            when (cropType) {

                ImageCropType.COVER -> {

                    cropRequest.withAspectRatio(
                        16f,
                        9f
                    )
                }

                ImageCropType.PROFILE -> {

                    cropRequest.withAspectRatio(
                        1f,
                        1f
                    )
                }
            }


            // -------------------------------------------------
            // Configure output size
            // -------------------------------------------------

            cropRequest.withMaxResultSize(
                1920,
                1920
            )


            // -------------------------------------------------
            // Launch uCrop
            // -------------------------------------------------

            cropLauncher.launch(
                cropRequest.getIntent(
                    context
                )
            )
        }
    }
}