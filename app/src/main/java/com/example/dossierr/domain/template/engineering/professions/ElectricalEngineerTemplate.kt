package com.example.dossierr.domain.template.engineering.professions

import com.example.dossierr.domain.model.Category
import com.example.dossierr.domain.model.CategoryPreference
import com.example.dossierr.domain.model.PortfolioSectionType
import com.example.dossierr.domain.model.Profession
import com.example.dossierr.domain.model.WorkItemType

object ElectricalEngineerTemplate {

    fun getPreference(): CategoryPreference {

        return CategoryPreference(
            category = Category.ENGINEERING,
            profession = Profession.ELECTRICAL_ENGINEER,

            recommendedWorkItemTypes = listOf(
                WorkItemType.ENGINEERING_PROJECT,
                WorkItemType.TECHNICAL_PROJECT,
                WorkItemType.EXPERIMENT,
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
                "Circuit Design",
                "Power Systems",
                "Electrical Machines",
                "Control Systems",
                "Power Electronics",
                "MATLAB",
                "Technical Analysis"
            ),

            recommendExperience = true,
            recommendEducation = true,
            recommendCertifications = true
        )
    }
}