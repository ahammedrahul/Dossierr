package com.example.dossierr.data.remote.mapper

import com.example.dossierr.data.remote.dto.CreatePortfolioDto
import com.example.dossierr.data.remote.dto.PortfolioDto
import com.example.dossierr.domain.model.Category
import com.example.dossierr.domain.model.Portfolio
import com.example.dossierr.domain.model.PortfolioSectionType
import com.example.dossierr.domain.model.Profession
import com.example.dossierr.domain.model.portfolio.PortfolioLevel

// =====================================================
// PortfolioDto -> Portfolio
// =====================================================

fun PortfolioDto.toDomain(): Portfolio {

    return Portfolio(

        // =================================================
        // Identity
        // =================================================

        id = id,

        userId = userId,

        // =================================================
        // Professional Classification
        // =================================================

        category =
            category.toCategory(),

        profession =
            profession.toProfession(),

        // =================================================
        // Basic Information
        // =================================================

        headline =
            headline,

        organization =
            organization,

        about =
            about,

        // =================================================
        // Portfolio Images
        // =================================================

        portfolioProfileImageUrl =
            portfolioProfileImageUrl,

        portfolioProfileImagePublicId =
            portfolioProfileImagePublicId,

        coverImageUrl =
            coverImageUrl,

        coverImagePublicId =
            coverImagePublicId,

        // =================================================
        // Portfolio Level
        // =================================================

        portfolioLevel =
            portfolioLevel.toPortfolioLevel(),

        // =================================================
        // Availability
        // =================================================

        isOpenToWork =
            isOpenToWork,

        isAvailableForFreelance =
            isAvailableForFreelance,

        // =================================================
        // Analytics
        // =================================================

        totalViews =
            totalViews,

        totalLikes =
            totalLikes,

        // =================================================
        // Skills
        // =================================================

        skills =
            skills.orEmpty(),

        // =================================================
        // Portfolio Sections
        // =================================================

        enabledSections =
            enabledSections.orEmpty().mapNotNull { value ->

                value.toPortfolioSectionTypeOrNull()
            },

        sectionOrder =
            sectionOrder.orEmpty().mapNotNull { value ->

                value.toPortfolioSectionTypeOrNull()
            },

        // =================================================
        // Completion
        // =================================================

        portfolioScore =
            portfolioScore,

        isPublic =
            isPublic,

        isCompleted =
            isCompleted,

        // =================================================
        // Timestamps
        // =================================================

        createdAt =
            createdAt,

        updatedAt =
            updatedAt,

        // =================================================
        // Work Items
        // =================================================
        //
        // WorkItem has its own DTO/table.
        // It will be loaded separately.
        //

        workItems =
            emptyList()
    )
}


// =====================================================
// Portfolio -> CreatePortfolioDto
// =====================================================
//
// Used ONLY when creating a new portfolio.
//
// Notice:
// There is NO id.
// Supabase generates the UUID using
// gen_random_uuid().
//

fun Portfolio.toCreateDto(): CreatePortfolioDto {

    return CreatePortfolioDto(

        // =================================================
        // User
        // =================================================

        userId =
            userId,

        // =================================================
        // Professional Classification
        // =================================================

        category =
            category.name,

        profession =
            profession.name,

        // =================================================
        // Basic Information
        // =================================================

        headline =
            headline,

        organization =
            organization,

        about =
            about,

        // =================================================
        // Portfolio Images
        // =================================================

        portfolioProfileImageUrl =
            portfolioProfileImageUrl,

        portfolioProfileImagePublicId =
            portfolioProfileImagePublicId,

        coverImageUrl =
            coverImageUrl,

        coverImagePublicId =
            coverImagePublicId,

        // =================================================
        // Portfolio Level
        // =================================================

        portfolioLevel =
            portfolioLevel.name,

        // =================================================
        // Availability
        // =================================================

        isOpenToWork =
            isOpenToWork,

        isAvailableForFreelance =
            isAvailableForFreelance,

        // =================================================
        // Analytics
        // =================================================

        totalViews =
            totalViews,

        totalLikes =
            totalLikes,

        // =================================================
        // Skills
        // =================================================

        skills =
            skills,

        // =================================================
        // Portfolio Sections
        // =================================================

        enabledSections =
            enabledSections.map { section ->

                section.name
            },

        sectionOrder =
            sectionOrder.map { section ->

                section.name
            },

        // =================================================
        // Completion
        // =================================================

        portfolioScore =
            portfolioScore,

        isPublic =
            isPublic,

        isCompleted =
            isCompleted
    )
}


// =====================================================
// Portfolio -> PortfolioDto
// =====================================================
//
// Used for UPDATE.
//
// Unlike CreatePortfolioDto, PortfolioDto contains
// the existing portfolio ID.
//

fun Portfolio.toDto(): PortfolioDto {

    return PortfolioDto(

        // =================================================
        // Identity
        // =================================================

        id =
            id,

        userId =
            userId,

        // =================================================
        // Professional Classification
        // =================================================

        category =
            category.name,

        profession =
            profession.name,

        // =================================================
        // Basic Information
        // =================================================

        headline =
            headline,

        organization =
            organization,

        about =
            about,

        // =================================================
        // Portfolio Images
        // =================================================

        portfolioProfileImageUrl =
            portfolioProfileImageUrl,

        portfolioProfileImagePublicId =
            portfolioProfileImagePublicId,

        coverImageUrl =
            coverImageUrl,

        coverImagePublicId =
            coverImagePublicId,

        // =================================================
        // Portfolio Level
        // =================================================

        portfolioLevel =
            portfolioLevel.name,

        // =================================================
        // Availability
        // =================================================

        isOpenToWork =
            isOpenToWork,

        isAvailableForFreelance =
            isAvailableForFreelance,

        // =================================================
        // Analytics
        // =================================================

        totalViews =
            totalViews,

        totalLikes =
            totalLikes,

        // =================================================
        // Skills
        // =================================================

        skills =
            skills,

        // =================================================
        // Portfolio Sections
        // =================================================

        enabledSections =
            enabledSections.map { section ->

                section.name
            },

        sectionOrder =
            sectionOrder.map { section ->

                section.name
            },

        // =================================================
        // Completion
        // =================================================

        portfolioScore =
            portfolioScore,

        isPublic =
            isPublic,

        isCompleted =
            isCompleted,

        // =================================================
        // Timestamps
        // =================================================

        createdAt =
            createdAt,

        updatedAt =
            updatedAt
    )
}


// =====================================================
// Category: String -> Category
// =====================================================

private fun String.toCategory(): Category {

    return Category.fromValue(
        value = this
    )
}


// =====================================================
// Profession: String -> Profession
// =====================================================

private fun String.toProfession(): Profession {

    return Profession.fromValue(
        value = this
    )
}


// =====================================================
// PortfolioLevel: String -> PortfolioLevel
// =====================================================

private fun String.toPortfolioLevel(): PortfolioLevel {

    return runCatching {

        PortfolioLevel.valueOf(
            uppercase()
        )

    }.getOrDefault(
        PortfolioLevel.BRONZE
    )
}


// =====================================================
// PortfolioSectionType: String -> Enum
// =====================================================

private fun String.toPortfolioSectionTypeOrNull():
        PortfolioSectionType? {

    return runCatching {

        PortfolioSectionType.valueOf(
            uppercase()
        )

    }.getOrNull()
}