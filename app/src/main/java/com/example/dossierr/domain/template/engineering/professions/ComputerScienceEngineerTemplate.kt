package com.example.dossierr.domain.template.engineering.professions

import com.example.dossierr.domain.model.Category
import com.example.dossierr.domain.model.CategoryPreference
import com.example.dossierr.domain.model.PortfolioSectionType
import com.example.dossierr.domain.model.Profession
import com.example.dossierr.domain.model.WorkItemType

object ComputerScienceEngineerTemplate {

    fun getPreference(): CategoryPreference {

        return CategoryPreference(
            category = Category.ENGINEERING,
            profession = Profession.COMPUTER_SCIENCE_ENGINEER,

            recommendedWorkItemTypes = listOf(
                WorkItemType.SOFTWARE_PROJECT,
                WorkItemType.TECHNICAL_PROJECT,
                WorkItemType.PROJECT,
                WorkItemType.RESEARCH
            ),

            defaultWorkItemType =
                WorkItemType.SOFTWARE_PROJECT,

            recommendedSections = listOf(
                PortfolioSectionType.ABOUT,
                PortfolioSectionType.PROJECTS,
                PortfolioSectionType.SKILLS,
                PortfolioSectionType.EXPERIENCE,
                PortfolioSectionType.EDUCATION,
                PortfolioSectionType.CERTIFICATIONS,
                PortfolioSectionType.ACHIEVEMENTS,
                PortfolioSectionType.INTEGRATIONS
            ),

            suggestedSkills = listOf(
                "Data Structures & Algorithms",
                "Programming",
                "Software Development",
                "Database Management",
                "Computer Networks",
                "Operating Systems",
                "Git & Version Control",
                "Problem Solving"
            ),

            recommendExperience = true,
            recommendEducation = true,
            recommendCertifications = true,
            recommendIntegrations = true
        )
    }
}