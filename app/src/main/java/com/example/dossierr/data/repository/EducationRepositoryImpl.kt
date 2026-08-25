package com.example.dossierr.data.repository

import com.example.dossierr.data.remote.mapper.toCreateDto
import com.example.dossierr.data.remote.mapper.toDomain
import com.example.dossierr.data.remote.mapper.toDto
import com.example.dossierr.data.remote.supabase.database.EducationRemoteDataSource
import com.example.dossierr.domain.model.Education
import com.example.dossierr.domain.repository.EducationRepository
import javax.inject.Inject

/**
 * Implementation of EducationRepository.
 *
 * Responsibilities:
 *
 * - Communicates with EducationRemoteDataSource.
 * - Converts DTOs into domain models.
 * - Converts domain models into DTOs.
 * - Wraps remote operations inside Result.
 *
 * The rest of the application works only
 * with Education and never directly accesses
 * Supabase.
 */
class EducationRepositoryImpl @Inject constructor(
    private val educationRemoteDataSource: EducationRemoteDataSource
) : EducationRepository {

    // =================================================
    // Get Portfolio Education
    // =================================================

    override suspend fun getPortfolioEducation(
        portfolioId: String
    ): Result<List<Education>> {

        return runCatching {

            educationRemoteDataSource
                .getPortfolioEducation(
                    portfolioId = portfolioId
                )
                .map { educationDto ->

                    educationDto.toDomain()
                }
        }
    }


    // =================================================
    // Get Single Education
    // =================================================

    override suspend fun getEducation(
        educationId: String
    ): Result<Education?> {

        return runCatching {

            educationRemoteDataSource
                .getEducation(
                    educationId = educationId
                )
                ?.toDomain()
        }
    }


    // =================================================
    // Create Education
    // =================================================

    override suspend fun createEducation(
        education: Education
    ): Result<Education> {

        return runCatching {

            educationRemoteDataSource
                .createEducation(
                    education = education.toCreateDto()
                )
                .toDomain()
        }
    }


    // =================================================
    // Update Education
    // =================================================

    override suspend fun updateEducation(
        education: Education
    ): Result<Education> {

        return runCatching {

            educationRemoteDataSource
                .updateEducation(
                    education = education.toDto()
                )
                .toDomain()
        }
    }


    // =================================================
    // Delete Education
    // =================================================

    override suspend fun deleteEducation(
        educationId: String
    ): Result<Unit> {

        return runCatching {

            educationRemoteDataSource
                .deleteEducation(
                    educationId = educationId
                )
        }
    }
}