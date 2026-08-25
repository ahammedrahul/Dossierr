package com.example.dossierr.domain.template.engineering.professions

import com.example.dossierr.domain.model.Category
import com.example.dossierr.domain.model.CategoryPreference
import com.example.dossierr.domain.model.PortfolioSectionType
import com.example.dossierr.domain.model.Profession
import com.example.dossierr.domain.model.WorkItemType

object ElectronicsEngineerTemplate {

    fun getPreference(): CategoryPreference {

        return CategoryPreference(
            category = Category.ENGINEERING,
            profession = Profession.ELECTRONICS_ENGINEER,

            recommendedWorkItemTypes = listOf(
                WorkItemType.ENGINEERING_PROJECT,
                WorkItemType.TECHNICAL_PROJECT,
                WorkItemType.SOFTWARE_PROJECT,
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
                "Embedded Systems",
                "Circuit Design",
                "Microcontrollers",
                "PCB Design",
                "Digital Electronics",
                "Signal Processing",
                "IoT"
            ),

            recommendExperience = true,
            recommendEducation = true,
            recommendCertifications = true
        )
    }
}