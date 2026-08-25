package com.example.dossierr.domain.model


// =====================================================
// Education
// =====================================================

data class Education(

    // =================================================
    // Identity
    // =================================================

    val id: String = "",

    val portfolioId: String = "",

    val userId: String = "",


    // =================================================
    // Education Information
    // =================================================

    val degree: String = "",

    val institution: String = "",

    val fieldOfStudy: String? = null,

    val description: String? = null,

    val location: String? = null,


    // =================================================
    // Education Period
    // =================================================

    val startDate: String? = null,

    val endDate: String? = null,

    val isOngoing: Boolean = false,


    // =================================================
    // Grade
    // =================================================

    val grade: String? = null,

    val gradeType: String? = null,


    // =================================================
    // Institution Logo
    // =================================================

    val logoUrl: String? = null,


    // =================================================
    // Visibility / Ordering
    // =================================================

    val isVisible: Boolean = true,

    val displayOrder: Int = 0,


    // =================================================
    // Documents
    // =================================================

    /**
     * Documents attached to this education entry.
     *
     * Examples:
     *
     * - Marksheet
     * - Certificate
     * - Transcript
     * - Other
     */
    val documents: List<EducationDocument> = emptyList(),


    // =================================================
    // Timestamps
    // =================================================

    val createdAt: String = "",

    val updatedAt: String = ""

) {

    // =================================================
    // Visible Documents
    // =================================================

    /**
     * Returns only documents that are marked
     * as visible.
     */
    fun getVisibleDocuments(): List<EducationDocument> {

        return documents.filter { document ->
            document.isVisible
        }
    }


    // =================================================
    // Has Visible Documents
    // =================================================

    /**
     * Returns true when this education entry
     * contains at least one visible document.
     */
    fun hasVisibleDocuments(): Boolean {

        return getVisibleDocuments().isNotEmpty()
    }


    // =================================================
    // Display Period
    // =================================================

    /**
     * Returns a human-readable education period.
     *
     * Examples:
     *
     * 2022 - 2026
     * 2022 - Present
     * 2022
     */
    fun getDisplayPeriod(): String {

        val start =
            startDate
                ?.trim()
                ?.takeIf {
                    it.isNotBlank()
                }

        val end =
            endDate
                ?.trim()
                ?.takeIf {
                    it.isNotBlank()
                }

        return when {

            // -----------------------------------------
            // Currently studying
            // -----------------------------------------

            isOngoing && start != null -> {

                "$start - Present"
            }


            // -----------------------------------------
            // Start + End
            // -----------------------------------------

            start != null && end != null -> {

                "$start - $end"
            }


            // -----------------------------------------
            // Only Start
            // -----------------------------------------

            start != null -> {

                start
            }


            // -----------------------------------------
            // Only End
            // -----------------------------------------

            end != null -> {

                end
            }


            // -----------------------------------------
            // No Date
            // -----------------------------------------

            else -> {

                ""
            }
        }
    }
}


// =====================================================
// Education Document
// =====================================================

/**
 * Represents a document attached to
 * an education entry.
 *
 * Examples:
 *
 * 10th Marksheet
 * 10th Certificate
 * B.Tech Transcript
 */
data class EducationDocument(

    // =================================================
    // Identity
    // =================================================

    val id: String = "",

    /**
     * ID of the education entry to which
     * this document belongs.
     */
    val educationId: String = "",


    // =================================================
    // Document Type
    // =================================================

    val type: EducationDocumentType =
        EducationDocumentType.OTHER,


    // =================================================
    // Document Information
    // =================================================

    val title: String = "",

    /**
     * URL of the document stored in
     * Supabase Storage.
     */
    val url: String = "",


    // =================================================
    // Visibility
    // =================================================

    /**
     * Whether other users are allowed to
     * see this document.
     */
    val isVisible: Boolean = true,


    // =================================================
    // Timestamps
    // =================================================

    val createdAt: String = "",

    val updatedAt: String = ""
)


// =====================================================
// Education Document Type
// =====================================================

enum class EducationDocumentType(

    val displayName: String

) {

    MARKSHEET(
        displayName = "Marksheet"
    ),

    CERTIFICATE(
        displayName = "Certificate"
    ),

    TRANSCRIPT(
        displayName = "Transcript"
    ),

    OTHER(
        displayName = "Other"
    )
}