package com.example.dossierr.features.primary.shared.media

/**
 * Represents an action that can be performed
 * on a portfolio image.
 */
enum class ImageAction {

    /**
     * Select a new image.
     *
     * Flow:
     * Gallery → Crop → Upload → Save
     */
    CHANGE,

    /**
     * Remove the current image.
     *
     * Flow:
     * Clear image reference from portfolio.
     *
     * Actual Cloudinary asset deletion will
     * be handled later through secure backend logic.
     */
    REMOVE
}