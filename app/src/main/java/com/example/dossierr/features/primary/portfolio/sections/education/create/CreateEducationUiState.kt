package com.example.dossierr.features.primary.portfolio.sections.education.create

import android.net.Uri
import com.example.dossierr.domain.model.EducationDocumentType

/**
 * Represents the complete UI state of the
 * Create Education screen.
 *
 * This state contains only information required
 * while creating a new Education entry.
 */
data class CreateEducationUiState(

    // =================================================
    // Portfolio / Owner
    // =================================================

    /**
     * Portfolio to which this education belongs.
     */
    val portfolioId: String = "",

    /**
     * Current authenticated user.
     *
     *
     */
    /**
     * Existing education ID when editing.
     *
     * null = create mode
     * non-null = edit mode
     */
    val educationId: String? = null,
    val userId: String = "",

    // =================================================
    // Education Information
    // =================================================

    /**
     * Education level or degree.
     *
     * Examples:
     *
     * Class 10
     * Class 12
     * B.Tech
     * B.Sc
     * M.Tech
     * PhD
     */
    val degree: String = "",

    /**
     * Institution / school / university name.
     */
    val institution: String = "",

    /**
     * Field of study or specialization.
     */
    val fieldOfStudy: String = "",

    /**
     * Additional description.
     */
    val description: String = "",

    /**
     * Institution location.
     */
    val location: String = "",

    // =================================================
    // Academic Period
    // =================================================

    /**
     * Starting year/date.
     */
    val startDate: String = "",

    /**
     * Ending year/date.
     */
    val endDate: String = "",

    /**
     * Whether the education is still ongoing.
     */
    val isOngoing: Boolean = false,

    // =================================================
    // Academic Result
    // =================================================

    /**
     * Academic result.
     *
     * Examples:
     *
     * 8.5
     * 88%
     * A
     */
    val grade: String = "",

    /**
     * Type of academic result.
     *
     * Examples:
     *
     * CGPA
     * Percentage
     * GPA
     * Grade
     */
    val gradeType: String = "",

    // =================================================
    // Institution Branding
    // =================================================

    /**
     * Institution logo URL.
     *
     * This can initially remain empty.
     */
    val logoUrl: String = "",

    // =================================================
    // Visibility
    // =================================================

    /**
     * Whether this education entry should
     * appear on the public portfolio.
     */
    val isVisible: Boolean = true,

    /**
     * Display order of the education entry.
     */
    val displayOrder: Int = 0,

    // =================================================
    // Documents
    // =================================================

    /**
     * Documents selected from the device
     * and waiting to be uploaded.
     *
     * These are NOT yet EducationDocument
     * database records.
     */
    val selectedDocuments: List<SelectedEducationDocument> =
        emptyList(),

    // =================================================
    // UI State
    // =================================================

    /**
     * Indicates whether the education is
     * currently being saved.
     */
    val isSaving: Boolean = false,

    /**
     * Indicates whether a document is
     * currently being uploaded.
     */
    val isUploadingDocument: Boolean = false,

    /**
     * Error message intended for the UI.
     */
    val errorMessage: String? = null,

    /**
     * Indicates successful creation.
     */
    val isCreated: Boolean = false
)


/**
 * Represents a document selected from the
 * user's device before it is uploaded.
 *
 * This is a UI/feature-level model.
 *
 * It is intentionally different from
 * EducationDocument.
 *
 * EducationDocument:
 *      Represents a document that has already
 *      been uploaded and stored remotely.
 *
 * SelectedEducationDocument:
 *      Represents a local file selected by
 *      the user and waiting for upload.
 */
data class SelectedEducationDocument(

    // =================================================
    // Local File
    // =================================================

    /**
     * URI of the selected file on the device.
     */
    val uri: Uri,

    // =================================================
    // Document Type
    // =================================================

    /**
     * Type of education document.
     *
     * Examples:
     *
     * MARKSHEET
     * CERTIFICATE
     * TRANSCRIPT
     * OTHER
     */
    val type: EducationDocumentType =
        EducationDocumentType.OTHER,

    // =================================================
    // Display Information
    // =================================================

    /**
     * Name shown to the user.
     *
     * Example:
     *
     * "10th Marksheet"
     */
    val title: String = ""
)