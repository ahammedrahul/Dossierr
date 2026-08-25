package com.example.dossierr.domain.template.engineering.professions

import com.example.dossierr.domain.model.Category
import com.example.dossierr.domain.model.CategoryPreference
import com.example.dossierr.domain.model.PortfolioSectionType
import com.example.dossierr.domain.model.Profession
import com.example.dossierr.domain.model.WorkItemType

object CivilEngineerTemplate {

    fun getPreference(): CategoryPreference {

        return CategoryPreference(
            category = Category.ENGINEERING,
            profession = Profession.CIVIL_ENGINEER,

            recommendedWorkItemTypes = listOf(
                WorkItemType.ENGINEERING_PROJECT,
                WorkItemType.TECHNICAL_PROJECT,
                WorkItemType.CASE_STUDY,
                WorkItemType.RESEARCH
            ),

            defaultWorkItemType =
                WorkItemType.ENGINEERING_PROJECT,

            recommendedSections = listOf(
                PortfolioSectionType.ABOUT,
                PortfolioSectionType.PROJECTS,
                PortfolioSectionType.SKILLS,
                PortfolioSectionType.EXPERIENCE,
                PortfolioSectionType.EDUCATION,
                PortfolioSectionType.CERTIFICATIONS,
                PortfolioSectionType.ACHIEVEMENTS
            ),

            suggestedSkills = listOf(
                "Structural Design",
                "AutoCAD",
                "Construction Management",
                "Site Planning",
                "Surveying",
                "Project Management",
                "Technical Drawing"
            ),

            recommendExperience = true,
            recommendEducation = true,
            recommendCertifications = true
        )
    }
}