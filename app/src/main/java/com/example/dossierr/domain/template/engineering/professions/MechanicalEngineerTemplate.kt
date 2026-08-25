package com.example.dossierr.domain.template.engineering.professions

import com.example.dossierr.domain.model.Category
import com.example.dossierr.domain.model.CategoryPreference
import com.example.dossierr.domain.model.PortfolioSectionType
import com.example.dossierr.domain.model.Profession
import com.example.dossierr.domain.model.WorkItemType

object MechanicalEngineerTemplate {

    fun getPreference(): CategoryPreference {

        return CategoryPreference(
            category = Category.ENGINEERING,
            profession = Profession.MECHANICAL_ENGINEER,

            recommendedWorkItemTypes = listOf(
                WorkItemType.ENGINEERING_PROJECT,
                WorkItemType.DESIGN_PROJECT,
                WorkItemType.TECHNICAL_PROJECT,
                WorkItemType.EXPERIMENT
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
                "Mechanical Design",
                "CAD",
                "SolidWorks",
                "Manufacturing",
                "Thermodynamics",
                "Machine Design",
                "Product Development"
            ),

            recommendExperience = true,
            recommendEducation = true,
            recommendCertifications = true
        )
    }
}