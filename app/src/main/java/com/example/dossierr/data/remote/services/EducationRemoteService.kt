package com.example.dossierr.data.remote.services

import com.example.dossierr.data.remote.dto.CreateEducationDto
import com.example.dossierr.data.remote.dto.EducationDto
import io.github.jan.supabase.postgrest.Postgrest
import io.github.jan.supabase.postgrest.from
import io.github.jan.supabase.postgrest.query.Order
import javax.inject.Inject

/**
 * Handles all remote Supabase operations
 * related to education entries.
 *
 * Database table:
 *
 * public.educations
 */
class EducationRemoteService @Inject constructor(
    private val postgrest: Postgrest
) {

    private companion object {

        const val EDUCATION_TABLE = "educations"
    }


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

        return postgrest
            .from(EDUCATION_TABLE)
            .select {

                filter {
                    eq(
                        "portfolio_id",
                        portfolioId
                    )
                }

                order(
                    column = "display_order",
                    order = Order.ASCENDING
                )
            }
            .decodeList<EducationDto>()
    }


    // =================================================
    // Get Single Education
    // =================================================

    /**
     * Returns a single education entry by ID.
     */
    suspend fun getEducation(
        educationId: String
    ): EducationDto? {

        return postgrest
            .from(EDUCATION_TABLE)
            .select {

                filter {
                    eq(
                        "id",
                        educationId
                    )
                }

                limit(1)
            }
            .decodeSingleOrNull<EducationDto>()
    }


    // =================================================
    // Create Education
    // =================================================

    /**
     * Creates a new education entry.
     *
     * The database generates:
     *
     * - id
     * - created_at
     * - updated_at
     */
    suspend fun createEducation(
        education: CreateEducationDto
    ): EducationDto {

        return postgrest
            .from(EDUCATION_TABLE)
            .insert(education) {

                select()
            }
            .decodeSingle<EducationDto>()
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

        return postgrest
            .from(EDUCATION_TABLE)
            .update(education) {

                filter {
                    eq(
                        "id",
                        education.id
                    )
                }

                select()
            }
            .decodeSingle<EducationDto>()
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

        postgrest
            .from(EDUCATION_TABLE)
            .delete {

                filter {
                    eq(
                        "id",
                        educationId
                    )
                }
            }
    }
}