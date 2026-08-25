package com.example.dossierr.data.remote.supabase.database

import com.example.dossierr.data.remote.dto.CreateEducationDto
import com.example.dossierr.data.remote.dto.EducationDto
import com.example.dossierr.data.remote.services.EducationRemoteService
import javax.inject.Inject

/**
 * Data source responsible for education-related
 * database operations.
 *
 * This class sits between:
 *
 * Repository
 *      ↓
 * EducationRemoteDataSource
 *      ↓
 * EducationRemoteService
 *      ↓
 * Supabase
 *
 * The repository does not communicate directly
 * with the Supabase service.
 */
class EducationRemoteDataSource @Inject constructor(
    private val educationRemoteService: EducationRemoteService
) {

    // =================================================
    // Get Portfolio Education
    // =================================================

    /**
     * Returns all education entries belonging
     * to the specified portfolio.
     */
    suspend fun getPortfolioEducation(
        portfolioId: String
    ): List<EducationDto> {

        return educationRemoteService
            .getPortfolioEducation(
                portfolioId = portfolioId
            )
    }


    // =================================================
    // Get Single Education
    // =================================================

    /**
     * Returns a single education entry by ID.
     *
     * Returns null when no matching entry exists.
     */
    suspend fun getEducation(
        educationId: String
    ): EducationDto? {

        return educationRemoteService
            .getEducation(
                educationId = educationId
            )
    }


    // =================================================
    // Create Education
    // =================================================

    /**
     * Creates a new education entry.
     *
     * Supabase generates:
     *
     * - id
     * - created_at
     * - updated_at
     */
    suspend fun createEducation(
        education: CreateEducationDto
    ): EducationDto {

        return educationRemoteService
            .createEducation(
                education = education
            )
    }


    // =================================================
    // Update Education
    // =================================================

    /**
     * Updates an existing education entry.
     */
    suspend fun updateEducation(
        education: EducationDto
    ): EducationDto {

        return educationRemoteService
            .updateEducation(
                education = education
            )
    }


    // =================================================
    // Delete Education
    // =================================================

    /**
     * Deletes an education entry by ID.
     */
    suspend fun deleteEducation(
        educationId: String
    ) {

        educationRemoteService
            .deleteEducation(
                educationId = educationId
            )
    }
}