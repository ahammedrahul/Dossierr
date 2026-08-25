package com.example.dossierr.domain.template.engineering.professions

import com.example.dossierr.domain.model.Category
import com.example.dossierr.domain.model.CategoryPreference
import com.example.dossierr.domain.model.PortfolioSectionType
import com.example.dossierr.domain.model.Profession
import com.example.dossierr.domain.model.WorkItemType

object ChemicalEngineerTemplate {

    fun getPreference(): CategoryPreference {

        return CategoryPreference(
            category = Category.ENGINEERING,
            profession = Profession.CHEMICAL_ENGINEER,

            recommendedWorkItemTypes = listOf(
                WorkItemType.ENGINEERING_PROJECT,
                WorkItemType.RESEARCH,
                WorkItemType.EXPERIMENT,
                WorkItemType.TECHNICAL_PROJECT
            ),

            defaultWorkItemType =
                WorkItemType.ENGINEERING_PROJECT,

            recommendedSections = listOf(
                PortfolioSectionType.ABOUT,
                PortfolioSectionType.PROJECTS,
                PortfolioSectionType.RESEARCH,
                PortfolioSectionType.SKILLS,
                PortfolioSectionType.EXPERIENCE,
                PortfolioSectionType.EDUCATION,
                PortfolioSectionType.CERTIFICATIONS,
                PortfolioSectionType.ACHIEVEMENTS
            ),

            suggestedSkills = listOf(
                "Process Engineering",
                "Process Design",
                "Chemical Processes",
                "Thermodynamics",
                "Process Simulation",
                "Safety Management",
                "Research"
            ),

            recommendExperience = true,
            recommendEducation = true,
            recommendCertifications = true
        )
    }
}