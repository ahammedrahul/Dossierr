package com.example.dossierr.data.remote.mapper

import com.example.dossierr.data.remote.dto.CreateEducationDto
import com.example.dossierr.data.remote.dto.EducationDto
import com.example.dossierr.domain.model.Education

// =====================================================
// DTO → Domain
// =====================================================

/**
 * Converts EducationDto received from Supabase
 * into the domain Education model.
 *
 * Documents are loaded separately from the
 * education_documents table, so this mapper
 * initially keeps documents empty.
 */
fun EducationDto.toDomain(): Education {

    return Education(

        // =================================================
        // Identity
        // =================================================

        id = id,

        portfolioId = portfolioId,

        userId = userId,

        // =================================================
        // Education Information
        // =================================================

        degree = degree,

        institution = institution,

        fieldOfStudy = fieldOfStudy,



        location = location,

        // =================================================
        // Academic Period
        // =================================================

        startDate = startDate,

        endDate = endDate,

        isOngoing = isOngoing,

        // =================================================
        // Academic Result
        // =================================================

        grade = grade,

        gradeType = gradeType,

        // =================================================
        // Institution Branding
        // =================================================

        logoUrl = logoUrl,

        // =================================================
        // Visibility / Ordering
        // =================================================

        isVisible = isVisible,

        displayOrder = displayOrder,

        // =================================================
        // Documents
        // =================================================

        // Documents are loaded separately.
        documents = emptyList(),

        // =================================================
        // Timestamps
        // =================================================

        createdAt = createdAt,

        updatedAt = updatedAt
    )
}


// =====================================================
// Domain → DTO
// =====================================================

/**
 * Converts a domain Education model into
 * EducationDto.
 *
 * Used when updating an existing education entry.
 */
fun Education.toDto(): EducationDto {

    return EducationDto(

        // =================================================
        // Identity
        // =================================================

        id = id,

        portfolioId = portfolioId,

        userId = userId,

        // =================================================
        // Education Information
        // =================================================

        degree = degree,

        institution = institution,

        fieldOfStudy = fieldOfStudy,



        location = location,

        // =================================================
        // Academic Period
        // =================================================

        startDate = startDate,

        endDate = endDate,

        isOngoing = isOngoing,

        // =================================================
        // Academic Result
        // =================================================

        grade = grade,

        gradeType = gradeType,

        // =================================================
        // Institution Branding
        // =================================================

        logoUrl = logoUrl,

        // =================================================
        // Visibility / Ordering
        // =================================================

        isVisible = isVisible,

        displayOrder = displayOrder,

        // =================================================
        // Timestamps
        // =================================================

        createdAt = createdAt,

        updatedAt = updatedAt
    )
}


// =====================================================
// Domain → Create DTO
// =====================================================

/**
 * Converts a domain Education model into
 * CreateEducationDto.
 *
 * Database-generated fields are intentionally
 * excluded:
 *
 * - id
 * - created_at
 * - updated_at
 */
fun Education.toCreateDto(): CreateEducationDto {

    return CreateEducationDto(

        // =================================================
        // Owner
        // =================================================

        portfolioId = portfolioId,

        userId = userId,

        // =================================================
        // Education Information
        // =================================================

        degree = degree,

        institution = institution,

        fieldOfStudy = fieldOfStudy,


        location = location,

        // =================================================
        // Academic Period
        // =================================================

        startDate = startDate,

        endDate = endDate,

        isOngoing = isOngoing,

        // =================================================
        // Academic Result
        // =================================================

        grade = grade,

        gradeType = gradeType,

        // =================================================
        // Institution Branding
        // =================================================

        logoUrl = logoUrl,

        // =================================================
        // Visibility / Ordering
        // =================================================

        isVisible = isVisible,

        displayOrder = displayOrder
    )
}