package com.example.dossierr.features.primary.portfolio.sections.work

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.example.dossierr.domain.model.Category
import com.example.dossierr.domain.model.Profession
import com.example.dossierr.domain.model.WorkItem
import com.example.dossierr.domain.model.WorkItemType
import com.example.dossierr.features.primary.portfolio.sections.work.cards.DefaultWorkCard
import com.example.dossierr.features.primary.portfolio.sections.work.cards.EngineeringProjectCard
import com.example.dossierr.features.primary.portfolio.sections.work.cards.JournalismWorkCard
import com.example.dossierr.features.primary.portfolio.sections.work.cards.SoftwareProjectCard

/**
 * Selects the correct card design based on
 * the type of professional work and the user's profession.
 */
@Composable
fun WorkCardRenderer(
    workItem: WorkItem,
    isOwner: Boolean,
    profession: Profession? = null,
    onWorkItemClick: (WorkItem) -> Unit,
    onLikeClick: (WorkItem) -> Unit,
    onRepositoryClick: (WorkItem) -> Unit,
    onExternalLinkClick: (WorkItem) -> Unit,
    onUpdateClick: (WorkItem) -> Unit,
    onDeleteClick: (WorkItem) -> Unit,
    modifier: Modifier = Modifier
) {
    val isJournalism = workItem.workType == WorkItemType.JOURNALISM_WORK ||
            workItem.workType == WorkItemType.ARTICLE ||
            profession == Profession.JOURNALIST ||
            profession?.category == Category.MEDIA

    val isSoftware = workItem.workType == WorkItemType.SOFTWARE_PROJECT ||
            (profession?.category == Category.TECHNOLOGY && workItem.workType != WorkItemType.ENGINEERING_PROJECT) ||
            profession == Profession.SOFTWARE_ENGINEER ||
            profession == Profession.ANDROID_DEVELOPER ||
            profession == Profession.IOS_DEVELOPER ||
            profession == Profession.WEB_DEVELOPER

    val isEngineering = workItem.workType == WorkItemType.ENGINEERING_PROJECT ||
            profession?.category == Category.ENGINEERING ||
            profession == Profession.COMPUTER_SCIENCE_ENGINEER ||
            profession == Profession.CIVIL_ENGINEER ||
            profession == Profession.MECHANICAL_ENGINEER ||
            profession == Profession.ELECTRICAL_ENGINEER ||
            profession == Profession.ELECTRONICS_ENGINEER ||
            profession == Profession.CHEMICAL_ENGINEER

    when {
        isJournalism -> {
            JournalismWorkCard(
                workItem = workItem,
                isOwner = isOwner,
                onClick = { onWorkItemClick(workItem) },
                onLikeClick = { onLikeClick(workItem) },
                onExternalLinkClick = { onExternalLinkClick(workItem) },
                onUpdateClick = { onUpdateClick(workItem) },
                onDeleteClick = { onDeleteClick(workItem) },
                modifier = modifier
            )
        }
        isSoftware -> {
            SoftwareProjectCard(
                workItem = workItem,
                isOwner = isOwner,
                onClick = { onWorkItemClick(workItem) },
                onLikeClick = { onLikeClick(workItem) },
                onRepositoryClick = { onRepositoryClick(workItem) },
                onExternalLinkClick = { onExternalLinkClick(workItem) },
                onUpdateClick = { onUpdateClick(workItem) },
                onDeleteClick = { onDeleteClick(workItem) },
                modifier = modifier
            )
        }
        isEngineering -> {
            EngineeringProjectCard(
                workItem = workItem,
                isOwner = isOwner,
                onClick = { onWorkItemClick(workItem) },
                onLikeClick = { onLikeClick(workItem) },
                onRepositoryClick = { onRepositoryClick(workItem) },
                onExternalLinkClick = { onExternalLinkClick(workItem) },
                onUpdateClick = { onUpdateClick(workItem) },
                onDeleteClick = { onDeleteClick(workItem) },
                modifier = modifier
            )
        }
        else -> {
            DefaultWorkCard(
                workItem = workItem,
                isOwner = isOwner,
                onClick = { onWorkItemClick(workItem) },
                onLikeClick = { onLikeClick(workItem) },
                onUpdateClick = { onUpdateClick(workItem) },
                onDeleteClick = { onDeleteClick(workItem) },
                modifier = modifier
            )
        }
    }
}
