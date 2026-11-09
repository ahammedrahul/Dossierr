package com.example.dossierr.domain.template.creative

import com.example.dossierr.domain.model.Category
import com.example.dossierr.domain.model.CategoryPreference
import com.example.dossierr.domain.model.PortfolioSectionType
import com.example.dossierr.domain.model.Profession
import com.example.dossierr.domain.model.WorkItemType

object CreativeTemplate {
    fun getPreference(profession: Profession): CategoryPreference {
        require(profession.category == Category.DESIGN) {
            "Creative template requires a design profession."
        }

        val skills = when (profession) {
            Profession.UI_UX_DESIGNER -> listOf("User Research", "Wireframing", "Prototyping", "Interaction Design")
            Profession.GRAPHIC_DESIGNER -> listOf("Brand Identity", "Typography", "Visual Design", "Adobe Creative Suite")
            Profession.PRODUCT_DESIGNER -> listOf("Product Strategy", "User Research", "Prototyping", "Design Systems")
            Profession.FASHION_DESIGNER -> listOf("Fashion Illustration", "Textile Design", "Pattern Making", "Styling")
            else -> listOf("Creative Direction", "Visual Storytelling", "Design", "Prototyping")
        }

        return CategoryPreference(
            category = Category.DESIGN,
            profession = profession,
            recommendedWorkItemTypes = listOf(
                WorkItemType.DESIGN_PROJECT,
                WorkItemType.CREATIVE_WORK,
                WorkItemType.CASE_STUDY
            ),
            defaultWorkItemType = WorkItemType.DESIGN_PROJECT,
            recommendedSections = listOf(
                PortfolioSectionType.ABOUT,
                PortfolioSectionType.CREATIVE_WORK,
                PortfolioSectionType.GALLERY,
                PortfolioSectionType.CLIENT_WORK,
                PortfolioSectionType.SKILLS,
                PortfolioSectionType.EXPERIENCE
            ),
            suggestedSkills = skills,
            recommendExperience = true,
            recommendEducation = false,
            recommendCertifications = false,
            recommendIntegrations = true
        )
    }
}
