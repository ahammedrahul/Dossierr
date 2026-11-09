package com.example.dossierr.domain.template.media

import com.example.dossierr.domain.model.Category
import com.example.dossierr.domain.model.CategoryPreference
import com.example.dossierr.domain.model.PortfolioSectionType
import com.example.dossierr.domain.model.Profession
import com.example.dossierr.domain.model.WorkItemType

object MediaTemplate {
    fun getPreference(profession: Profession): CategoryPreference {
        require(profession.category == Category.MEDIA) {
            "Media template requires a media profession."
        }

        val workTypes: List<WorkItemType>
        val sections: List<PortfolioSectionType>
        val skills: List<String>

        when (profession) {
            Profession.PHOTOGRAPHER -> {
                workTypes = listOf(WorkItemType.PHOTOGRAPHY, WorkItemType.GALLERY, WorkItemType.CREATIVE_WORK)
                sections = listOf(
                    PortfolioSectionType.ABOUT,
                    PortfolioSectionType.GALLERY,
                    PortfolioSectionType.CREATIVE_WORK,
                    PortfolioSectionType.CLIENT_WORK,
                    PortfolioSectionType.SKILLS,
                    PortfolioSectionType.EXPERIENCE
                )
                skills = listOf("Portrait Photography", "Photo Editing", "Lighting", "Visual Storytelling")
            }

            Profession.VIDEOGRAPHER -> {
                workTypes = listOf(WorkItemType.VIDEO_PROJECT, WorkItemType.GALLERY, WorkItemType.CREATIVE_WORK)
                sections = listOf(
                    PortfolioSectionType.ABOUT,
                    PortfolioSectionType.GALLERY,
                    PortfolioSectionType.CREATIVE_WORK,
                    PortfolioSectionType.CLIENT_WORK,
                    PortfolioSectionType.SKILLS,
                    PortfolioSectionType.EXPERIENCE
                )
                skills = listOf("Video Production", "Editing", "Cinematography", "Storytelling")
            }

            Profession.CONTENT_CREATOR -> {
                workTypes = listOf(WorkItemType.CREATIVE_WORK, WorkItemType.CAMPAIGN, WorkItemType.VIDEO_PROJECT)
                sections = listOf(
                    PortfolioSectionType.ABOUT,
                    PortfolioSectionType.CREATIVE_WORK,
                    PortfolioSectionType.CAMPAIGNS,
                    PortfolioSectionType.GALLERY,
                    PortfolioSectionType.SKILLS,
                    PortfolioSectionType.CLIENT_WORK
                )
                skills = listOf("Content Strategy", "Social Media", "Video Editing", "Brand Storytelling")
            }

            Profession.JOURNALIST -> {
                workTypes = listOf(WorkItemType.JOURNALISM_WORK, WorkItemType.ARTICLE, WorkItemType.PUBLICATION)
                sections = listOf(
                    PortfolioSectionType.ABOUT,
                    PortfolioSectionType.PUBLICATIONS,
                    PortfolioSectionType.CREATIVE_WORK,
                    PortfolioSectionType.AWARDS,
                    PortfolioSectionType.EXPERIENCE,
                    PortfolioSectionType.EDUCATION
                )
                skills = listOf("Reporting", "Interviewing", "Fact Checking", "News Writing")
            }

            Profession.WRITER -> {
                workTypes = listOf(WorkItemType.ARTICLE, WorkItemType.BLOG, WorkItemType.STORY, WorkItemType.PUBLICATION)
                sections = listOf(
                    PortfolioSectionType.ABOUT,
                    PortfolioSectionType.PUBLICATIONS,
                    PortfolioSectionType.CREATIVE_WORK,
                    PortfolioSectionType.AWARDS,
                    PortfolioSectionType.SKILLS,
                    PortfolioSectionType.EXPERIENCE
                )
                skills = listOf("Editing", "Research", "Copywriting", "Storytelling")
            }

            else -> error("Unsupported media profession: $profession")
        }

        return CategoryPreference(
            category = Category.MEDIA,
            profession = profession,
            recommendedWorkItemTypes = workTypes,
            defaultWorkItemType = workTypes.first(),
            recommendedSections = sections,
            suggestedSkills = skills,
            recommendExperience = profession != Profession.CONTENT_CREATOR,
            recommendEducation = profession == Profession.JOURNALIST || profession == Profession.WRITER,
            recommendCertifications = false,
            recommendIntegrations = true
        )
    }
}
