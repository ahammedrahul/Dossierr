package com.example.dossierr.features.shared.media

import android.net.Uri
import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.dossierr.domain.model.Portfolio
import com.example.dossierr.domain.repository.MediaRepository
import com.example.dossierr.domain.repository.PortfolioRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject


/**
 * UI state for portfolio image operations.
 */
data class PortfolioImageUiState(

    // =================================================
    // General Save State
    // =================================================

    /**
     * Used for image upload operations.
     *
     * This remains separate from deletion states so
     * deleting one image does not make the entire
     * portfolio appear to be saving.
     */
    val isSaving: Boolean = false,

    // =================================================
    // Image Deletion State
    // =================================================

    /**
     * True only while the portfolio profile image
     * is being deleted.
     */
    val isDeletingProfileImage: Boolean = false,

    /**
     * True only while the portfolio cover image
     * is being deleted.
     */
    val isDeletingCoverImage: Boolean = false,

    // =================================================
    // Messages
    // =================================================

    val errorMessage: String? = null,

    val successMessage: String? = null
)


/**
 * Handles image operations used by portfolio features.
 *
 * This ViewModel is responsible for:
 *
 * - uploading portfolio images
 * - removing portfolio image references
 * - communicating with MediaRepository
 * - saving image information through PortfolioRepository
 *
 * It does NOT:
 *
 * - pick images
 * - crop images
 * - display Compose UI
 * - contain Cloudinary credentials
 */
@HiltViewModel
class PortfolioImageViewModel @Inject constructor(
    private val mediaRepository: MediaRepository,
    private val portfolioRepository: PortfolioRepository
) : ViewModel() {


    // =================================================
    // UI State
    // =================================================

    private val _uiState =
        MutableStateFlow(
            PortfolioImageUiState()
        )


    val uiState: StateFlow<PortfolioImageUiState> =
        _uiState.asStateFlow()


    // =================================================
    // Upload Cover Image
    // =================================================

    fun uploadCoverImage(
        portfolio: Portfolio,
        imageUri: Uri,
        onPortfolioUpdated: (Portfolio) -> Unit
    ) {

        viewModelScope.launch {

            setSavingState()

            try {

                // -----------------------------------------
                // Upload to Cloudinary
                // -----------------------------------------

                val uploadResult =
                    mediaRepository
                        .uploadImage(
                            imageUri
                        )
                        .getOrThrow()


                // -----------------------------------------
                // Update Portfolio
                // -----------------------------------------

                val updatedPortfolio =
                    portfolio.copy(

                        coverImageUrl =
                            uploadResult.secureUrl,

                        coverImagePublicId =
                            uploadResult.publicId
                    )


                // -----------------------------------------
                // Save to Supabase
                // -----------------------------------------

                val savedPortfolio =
                    portfolioRepository
                        .updatePortfolio(
                            updatedPortfolio
                        )
                        .getOrThrow()


                // -----------------------------------------
                // Update PortfolioViewModel
                // -----------------------------------------

                onPortfolioUpdated(
                    savedPortfolio
                )


                // -----------------------------------------
                // Success
                // -----------------------------------------

                setSuccess(
                    "Cover image updated successfully."
                )

            } catch (
                exception: CancellationException
            ) {

                throw exception

            } catch (
                exception: Exception
            ) {

                setError(
                    "Unable to update cover image."
                )
            }
        }
    }


    // =================================================
    // Upload Profile Image
    // =================================================

    fun uploadProfileImage(
        portfolio: Portfolio,
        imageUri: Uri,
        onPortfolioUpdated: (Portfolio) -> Unit
    ) {

        viewModelScope.launch {

            setSavingState()

            try {

                // -----------------------------------------
                // Upload to Cloudinary
                // -----------------------------------------

                val uploadResult =
                    mediaRepository
                        .uploadImage(
                            imageUri
                        )
                        .getOrThrow()


                // -----------------------------------------
                // Update Portfolio
                // -----------------------------------------

                val updatedPortfolio =
                    portfolio.copy(

                        portfolioProfileImageUrl =
                            uploadResult.secureUrl,

                        portfolioProfileImagePublicId =
                            uploadResult.publicId
                    )


                // -----------------------------------------
                // Save to Supabase
                // -----------------------------------------

                val savedPortfolio =
                    portfolioRepository
                        .updatePortfolio(
                            updatedPortfolio
                        )
                        .getOrThrow()


                // -----------------------------------------
                // Update PortfolioViewModel
                // -----------------------------------------

                onPortfolioUpdated(
                    savedPortfolio
                )


                // -----------------------------------------
                // Success
                // -----------------------------------------

                setSuccess(
                    "Profile image updated successfully."
                )

            } catch (
                exception: CancellationException
            ) {

                throw exception

            } catch (
                exception: Exception
            ) {

                setError(
                    "Unable to update profile image."
                )
            }
        }
    }


    // =================================================
    // Remove Cover Image
    // =================================================

    /**
     * Removes the cover image from Cloudinary
     * and clears its information from the portfolio.
     */
    fun removeCoverImage(
        portfolio: Portfolio,
        onPortfolioUpdated: (Portfolio) -> Unit
    ) {

        viewModelScope.launch {

            // -----------------------------------------
            // Start cover deletion
            // -----------------------------------------

            setDeletingCoverImageState()

            try {

                // -----------------------------------------
                // Get existing Cloudinary public ID
                // -----------------------------------------

                val publicId =
                    portfolio.coverImagePublicId


                Log.d(
                    "PortfolioImageDelete",
                    "Cover publicId = $publicId"
                )


                // -----------------------------------------
                // Delete Cloudinary image
                // -----------------------------------------

                if (!publicId.isNullOrBlank()) {

                    Log.d(
                        "PortfolioImageDelete",
                        "Calling deleteImage for cover"
                    )

                    mediaRepository
                        .deleteImage(
                            publicId = publicId
                        )
                        .getOrThrow()

                } else {

                    Log.e(
                        "PortfolioImageDelete",
                        "Cover publicId is NULL or BLANK"
                    )
                }


                // -----------------------------------------
                // Clear image information
                // -----------------------------------------

                // Clear the two nullable columns explicitly so Supabase
                // receives SQL NULL values, then use the returned row as UI state.
                val savedPortfolio =
                    portfolioRepository
                        .clearCoverImage(portfolio.id)
                        .getOrThrow()


                // -----------------------------------------
                // Update PortfolioViewModel
                // -----------------------------------------

                onPortfolioUpdated(
                    savedPortfolio
                )


                // -----------------------------------------
                // Finish deletion state
                // -----------------------------------------

                setDeletingCoverImageFinished()


                // -----------------------------------------
                // Success
                // -----------------------------------------

                setSuccess(
                    "Cover image removed successfully."
                )

            } catch (
                exception: CancellationException
            ) {

                throw exception

            } catch (
                exception: Exception
            ) {

                setError(
                    "Unable to remove cover image."
                )
            }
        }
    }


    // =================================================
    // Remove Profile Image
    // =================================================

    /**
     * Removes the portfolio profile image from
     * Cloudinary and clears its information from
     * the portfolio.
     */
    fun removeProfileImage(
        portfolio: Portfolio,
        onPortfolioUpdated: (Portfolio) -> Unit
    ) {

        viewModelScope.launch {

            // -----------------------------------------
            // Start profile deletion
            // -----------------------------------------

            setDeletingProfileImageState()

            try {

                // -----------------------------------------
                // Get existing Cloudinary public ID
                // -----------------------------------------

                val publicId =
                    portfolio.portfolioProfileImagePublicId


                Log.d(
                    "PortfolioImageDelete",
                    "Profile publicId = $publicId"
                )


                // -----------------------------------------
                // Delete Cloudinary image
                // -----------------------------------------

                if (!publicId.isNullOrBlank()) {

                    Log.d(
                        "PortfolioImageDelete",
                        "Calling deleteImage for profile"
                    )

                    mediaRepository
                        .deleteImage(
                            publicId = publicId
                        )
                        .getOrThrow()

                } else {

                    Log.e(
                        "PortfolioImageDelete",
                        "Profile publicId is NULL or BLANK"
                    )
                }


                // -----------------------------------------
                // Clear image information
                // -----------------------------------------

                // Clear the two nullable columns explicitly and use the
                // updated database row so the current UI cannot restore stale URLs.
                val savedPortfolio =
                    portfolioRepository
                        .clearProfileImage(portfolio.id)
                        .getOrThrow()

                onPortfolioUpdated(savedPortfolio)


                // -----------------------------------------
                // Finish deletion state
                // -----------------------------------------

                setDeletingProfileImageFinished()


                // -----------------------------------------
                // Success
                // -----------------------------------------

                setSuccess(
                    "Profile image removed successfully."
                )

            } catch (
                exception: CancellationException
            ) {

                throw exception

            } catch (
                exception: Exception
            ) {

                setError(
                    "Unable to remove profile image."
                )
            }
        }
    }


    // =================================================
    // Deleting Profile Image State
    // =================================================

    private fun setDeletingProfileImageState() {

        _uiState.update { state ->

            state.copy(

                isDeletingProfileImage = true,

                errorMessage = null,

                successMessage = null
            )
        }
    }


    private fun setDeletingProfileImageFinished() {

        _uiState.update { state ->

            state.copy(

                isDeletingProfileImage = false
            )
        }
    }


    // =================================================
    // Deleting Cover Image State
    // =================================================

    private fun setDeletingCoverImageState() {

        _uiState.update { state ->

            state.copy(

                isDeletingCoverImage = true,

                errorMessage = null,

                successMessage = null
            )
        }
    }


    private fun setDeletingCoverImageFinished() {

        _uiState.update { state ->

            state.copy(

                isDeletingCoverImage = false
            )
        }
    }


    // =================================================
    // General Saving State
    // =================================================

    private fun setSavingState() {

        _uiState.update { state ->

            state.copy(

                isSaving = true,

                errorMessage = null,

                successMessage = null
            )
        }
    }


    // =================================================
    // Success
    // =================================================

    private fun setSuccess(
        message: String
    ) {

        _uiState.update { state ->

            state.copy(

                isSaving = false,

                isDeletingProfileImage = false,

                isDeletingCoverImage = false,

                errorMessage = null,

                successMessage = message
            )
        }
    }


    // =================================================
    // Error
    // =================================================

    private fun setError(
        message: String
    ) {

        _uiState.update { state ->

            state.copy(

                isSaving = false,

                isDeletingProfileImage = false,

                isDeletingCoverImage = false,

                errorMessage = message,

                successMessage = null
            )        }
    }


    // =================================================
    // Clear Messages
    // =================================================

    fun clearMessages() {

        _uiState.update { state ->

            state.copy(

                errorMessage = null,

                successMessage = null
            )
        }
    }
}