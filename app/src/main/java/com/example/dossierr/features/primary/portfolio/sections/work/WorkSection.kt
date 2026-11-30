package com.example.dossierr.features.primary.portfolio.sections.work

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.ChevronRight
import androidx.compose.material.icons.outlined.FolderSpecial
import androidx.compose.material.icons.outlined.Layers
import androidx.compose.material.icons.outlined.Work
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.foundation.BorderStroke
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.ui.graphics.luminance
import com.example.dossierr.core.ui.components.DeleteConfirmationDialog
import com.example.dossierr.domain.model.Category
import com.example.dossierr.domain.model.Profession
import com.example.dossierr.domain.model.WorkItem
import com.example.dossierr.domain.model.WorkItemType


// =============================================================================
// Design Tokens
// =============================================================================

private val PureWhite =
    Color(0xFFFFFFFF)



private val LightBorder =
    Color(0xFFE2E8F0)

private val DarkAquaPrimary =
    Color(0xFF003554)

private val DarkAquaSecondary =
    Color(0xFF006494)


private val DarkAquaGradient =
    Brush.horizontalGradient(

        colors = listOf(
            Color(0xFF0083B0),
            Color(0xFF0083B0),
            Color(0xFF0083B0)
        )
    )


// =============================================================================
// Work Section
// =============================================================================

@Composable
fun WorkSection(

    // =================================================
    // Work Items
    // =================================================

    workItems: List<WorkItem>,


    // =================================================
    // Ownership
    // =================================================

    /**
     * True when the currently authenticated user
     * owns the portfolio.
     *
     * Owner:
     *      -> Update/Delete menu visible
     *
     * Visitor:
     *      -> Update/Delete menu hidden
     */
    isOwner: Boolean,


    // =================================================
    // Profession (for card type selection)
    // =================================================

    profession: Profession? = null,


    // =================================================
    // Add Work
    // =================================================

    onAddWorkClick: () -> Unit,


    // =================================================
    // Work Card Click
    // =================================================

    onWorkItemClick: (WorkItem) -> Unit,


    // =================================================
    // Like
    // =================================================

    onLikeClick: (WorkItem) -> Unit,


    // =================================================
    // Repository
    // =================================================

    onRepositoryClick: (WorkItem) -> Unit,


    // =================================================
    // External Link
    // =================================================

    onExternalLinkClick: (WorkItem) -> Unit,


    // =================================================
    // Update
    // =================================================

    onUpdateWorkClick: (WorkItem) -> Unit,


    // =================================================
    // Delete
    // =================================================

    /**
     * Called only after the user confirms deletion.
     *
     * The actual deletion belongs to the
     * ViewModel / repository layer.
     */
    onDeleteWorkClick: (WorkItem) -> Unit,


    // =================================================
    // Modifier
    // =================================================

    modifier: Modifier = Modifier,


    // =================================================
    // Section Title
    // =================================================

    title: String = "Impact✨"

) {

    // =========================================================================
    // Visible Work Items
    // =========================================================================

    val visibleWorkItems =
        workItems
            .filter { it.isPublic }
            .sortedWith(compareByDescending<WorkItem> { it.isPinned }.thenBy { it.displayOrder })

    val isJournalismLayout =
        profession == Profession.JOURNALIST ||
                profession?.category == Category.MEDIA ||
                visibleWorkItems.any { item ->
                    item.workType in setOf(
                        WorkItemType.JOURNALISM_WORK,
                        WorkItemType.ARTICLE,
                        WorkItemType.BLOG,
                        WorkItemType.STORY
                    )
                }

    var isShowingAllFeaturedWork by remember(visibleWorkItems.size) {
        mutableStateOf(false)
    }
    val workItemsToShow = if (isJournalismLayout && !isShowingAllFeaturedWork) {
        visibleWorkItems.take(3)
    } else {
        visibleWorkItems
    }


    // =========================================================================
    // Delete Dialog State
    // =========================================================================

    /**
     * Only one WorkItem can be selected for deletion
     * at a time.
     *
     * This is shared by ALL cards in this section.
     */
    var workItemPendingDelete by
    remember {

        mutableStateOf<WorkItem?>(
            null
        )
    }


    if (!isOwner && visibleWorkItems.isEmpty()) return

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        // =====================================================
        // Section Header (matches Certificates / Education)
        // =====================================================
        if (!isJournalismLayout) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(
                    imageVector = Icons.Outlined.Work,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary
                )
                Text(
                    text = title,
                    modifier = Modifier
                        .weight(1f)
                        .padding(start = 8.dp),
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )
                if (isOwner && visibleWorkItems.isNotEmpty()) {
                    TextButton(
                        onClick = onAddWorkClick,
                        contentPadding = PaddingValues(horizontal = 4.dp, vertical = 0.dp)
                    ) {
                        Text(
                            text = "Add Project +",
                            color = Color(0xFF00B4D8),
                            fontWeight = FontWeight.SemiBold,
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }
                }
            }
        }

        if (visibleWorkItems.isEmpty()) {
            WorkEmptyState(
                title = title,
                onAddWorkClick = onAddWorkClick
            )
        } else {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                if (isJournalismLayout) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 4.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(48.dp)
                            .clip(RoundedCornerShape(16.dp))
                            .background(MaterialTheme.colorScheme.primaryContainer),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Layers,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onPrimaryContainer,
                            modifier = Modifier.size(28.dp)
                        )
                    }

                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Featured Work",
                            style = MaterialTheme.typography.headlineSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "My key journalism stories and reports",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    if (visibleWorkItems.size > 3) {
                        TextButton(onClick = {
                            isShowingAllFeaturedWork = !isShowingAllFeaturedWork
                        }) {
                            Text(
                                text = if (isShowingAllFeaturedWork) "Show less" else "View all",
                                color = MaterialTheme.colorScheme.primary,
                                fontWeight = FontWeight.SemiBold
                            )
                            Icon(
                                imageVector = Icons.Outlined.ChevronRight,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                }
            }

                AdaptiveWorkItemsLayout(
                    workItems = workItemsToShow,
                    isOwner = isOwner,
                    profession = profession,
                    onWorkItemClick = onWorkItemClick,
                    onLikeClick = onLikeClick,
                    onRepositoryClick = onRepositoryClick,
                    onExternalLinkClick = onExternalLinkClick,
                    onUpdateWorkClick = onUpdateWorkClick,
                    onDeleteWorkClick = { workItem ->
                        if (isOwner) {
                            workItemPendingDelete = workItem
                        }
                    }
                )

                // "Add" button only for journalism layout (non-journalism uses header button)
                if (isOwner && isJournalismLayout) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.End
                    ) {
                        TextButton(onClick = onAddWorkClick) {
                            Icon(
                                imageVector = Icons.Outlined.Add,
                                contentDescription = "Add $title",
                                tint = DarkAquaSecondary,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "Add $title",
                                color = DarkAquaSecondary,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 13.sp
                            )
                        }
                    }
                }
            }
        }
    }


    // =========================================================================
    // ONE DELETE DIALOG
    // =========================================================================

    /**
     * This is the ONLY delete dialog instance.
     *
     * It is reused regardless of whether the
     * selected card is:
     *
     * - SoftwareProjectCard
     * - EngineeringProjectCard
     * - DefaultWorkCard
     * - TeachingWorkCard
     * - Any future Work card
     */
    if (isOwner) {

        workItemPendingDelete?.let { workItem ->

            DeleteConfirmationDialog(

                title =
                    "Delete Work?",

                message =
                    "Are you sure you want to delete \"${workItem.title}\"? This action cannot be undone.",

                confirmText =
                    "Delete",

                cancelText =
                    "Cancel",

                onConfirm = {

                    /*
                     * The user confirmed.
                     *
                     * Now send the WorkItem to the parent.
                     *
                     * Parent will call:
                     *
                     * WorkViewModel.deleteWork(workItem.id)
                     */

                    onDeleteWorkClick(
                        workItem
                    )

                    /*
                     * Close dialog immediately.
                     */

                    workItemPendingDelete =
                        null
                },

                onDismiss = {

                    workItemPendingDelete =
                        null
                }
            )
        }
    }
}


// =============================================================================
// Dynamic Adaptive Layout
// =============================================================================

@Composable
private fun AdaptiveWorkItemsLayout(

    workItems: List<WorkItem>,

    // =================================================
    // Ownership
    // =================================================

    isOwner: Boolean,

    profession: Profession? = null,

    onWorkItemClick:
        (WorkItem) -> Unit,

    onLikeClick:
        (WorkItem) -> Unit,

    onRepositoryClick:
        (WorkItem) -> Unit,

    onExternalLinkClick:
        (WorkItem) -> Unit,

    onUpdateWorkClick:
        (WorkItem) -> Unit,

    onDeleteWorkClick:
        (WorkItem) -> Unit

) {

    val isJournalismLayout =
        profession == Profession.JOURNALIST ||
                profession?.category == Category.MEDIA ||
                workItems.any { item ->
                    item.workType in setOf(
                        WorkItemType.JOURNALISM_WORK,
                        WorkItemType.ARTICLE,
                        WorkItemType.BLOG,
                        WorkItemType.STORY
                    )
                }

    val count = if (isJournalismLayout) 1 else workItems.size


    when {

        // =====================================================================
        // 1–2 Projects
        // =====================================================================

        count <= 2 -> {

            Column(

                modifier =
                    Modifier.fillMaxWidth(),

                verticalArrangement =
                    Arrangement.spacedBy(
                        14.dp
                    )

            ) {

                workItems.forEach { workItem ->

                    WorkCardRenderer(

                        workItem =
                            workItem,

                        isOwner =
                            isOwner,

                        profession =
                            profession,

                        onWorkItemClick =
                            onWorkItemClick,

                        onLikeClick =
                            onLikeClick,

                        onRepositoryClick =
                            onRepositoryClick,

                        onExternalLinkClick =
                            onExternalLinkClick,

                        onUpdateClick = {

                            onUpdateWorkClick(
                                workItem
                            )
                        },

                        onDeleteClick = {

                            onDeleteWorkClick(
                                workItem
                            )
                        }
                    )
                }
            }
        }


        // =====================================================================
        // 3–4 Projects
        // =====================================================================

        count in 3..4 -> {

            val line1 =
                workItems.filterIndexed { index, _ ->

                    index % 2 == 0
                }


            val line2 =
                workItems.filterIndexed { index, _ ->

                    index % 2 != 0
                }


            Column(

                verticalArrangement =
                    Arrangement.spacedBy(
                        14.dp
                    )

            ) {

                HorizontalCardRow(

                    items =
                        line1,

                    isOwner =
                        isOwner,

                    profession =
                        profession,

                    onWorkItemClick =
                        onWorkItemClick,

                    onLikeClick =
                        onLikeClick,

                    onRepositoryClick =
                        onRepositoryClick,

                    onExternalLinkClick =
                        onExternalLinkClick,

                    onUpdateWorkClick =
                        onUpdateWorkClick,

                    onDeleteWorkClick =
                        onDeleteWorkClick
                )


                if (
                    line2.isNotEmpty()
                ) {

                    HorizontalCardRow(

                        items =
                            line2,

                        isOwner =
                            isOwner,

                        profession =
                            profession,

                        onWorkItemClick =
                            onWorkItemClick,

                        onLikeClick =
                            onLikeClick,

                        onRepositoryClick =
                            onRepositoryClick,

                        onExternalLinkClick =
                            onExternalLinkClick,

                        onUpdateWorkClick =
                            onUpdateWorkClick,

                        onDeleteWorkClick =
                            onDeleteWorkClick
                    )
                }
            }
        }


        // =====================================================================
        // 5+ Projects
        // =====================================================================

        else -> {

            val line1 =
                workItems.take(3)


            val line2 =
                workItems.drop(3)


            Column(

                verticalArrangement =
                    Arrangement.spacedBy(
                        14.dp
                    )

            ) {

                HorizontalCardRow(

                    items =
                        line1,

                    isOwner =
                        isOwner,

                    profession =
                        profession,

                    onWorkItemClick =
                        onWorkItemClick,

                    onLikeClick =
                        onLikeClick,

                    onRepositoryClick =
                        onRepositoryClick,

                    onExternalLinkClick =
                        onExternalLinkClick,

                    onUpdateWorkClick =
                        onUpdateWorkClick,

                    onDeleteWorkClick =
                        onDeleteWorkClick
                )


                HorizontalCardRow(

                    items =
                        line2,

                    isOwner =
                        isOwner,

                    profession =
                        profession,

                    onWorkItemClick =
                        onWorkItemClick,

                    onLikeClick =
                        onLikeClick,

                    onRepositoryClick =
                        onRepositoryClick,

                    onExternalLinkClick =
                        onExternalLinkClick,

                    onUpdateWorkClick =
                        onUpdateWorkClick,

                    onDeleteWorkClick =
                        onDeleteWorkClick
                )
            }
        }
    }
}


// =============================================================================
// Horizontal Card Row
// =============================================================================

@Composable
private fun HorizontalCardRow(

    items: List<WorkItem>,

    isOwner: Boolean,

    profession: Profession? = null,

    onWorkItemClick:
        (WorkItem) -> Unit,

    onLikeClick:
        (WorkItem) -> Unit,

    onRepositoryClick:
        (WorkItem) -> Unit,

    onExternalLinkClick:
        (WorkItem) -> Unit,

    onUpdateWorkClick:
        (WorkItem) -> Unit,

    onDeleteWorkClick:
        (WorkItem) -> Unit

) {

    Row(

        modifier =
            Modifier
                .fillMaxWidth()
                .horizontalScroll(
                    rememberScrollState()
                ),

        horizontalArrangement =
            Arrangement.spacedBy(
                14.dp
            )

    ) {

        items.forEach { workItem ->

            WorkCardRenderer(

                workItem =
                    workItem,

                isOwner =
                    isOwner,

                profession =
                    profession,

                onWorkItemClick =
                    onWorkItemClick,

                onLikeClick =
                    onLikeClick,

                onRepositoryClick =
                    onRepositoryClick,

                onExternalLinkClick =
                    onExternalLinkClick,

                onUpdateClick = {

                    onUpdateWorkClick(
                        workItem
                    )
                },

                onDeleteClick = {

                    onDeleteWorkClick(
                        workItem
                    )
                },

                modifier =
                    Modifier.width(
                        300.dp
                    )
            )
        }
    }
}


// =============================================================================
// Empty Work State
// =============================================================================

@Composable
private fun WorkEmptyState(
    title: String,
    onAddWorkClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val isDarkTheme = MaterialTheme.colorScheme.background.luminance() < 0.5f

    Card(
        modifier = modifier
            .fillMaxWidth()
            .clickable(onClick = onAddWorkClick),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (isDarkTheme) MaterialTheme.colorScheme.surface.copy(alpha = 0.85f) else Color.White
        ),
        border = BorderStroke(
            1.dp,
            if (isDarkTheme) Color.White.copy(alpha = 0.14f) else Color(0xFFE2E8F0)
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(28.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Box(
                modifier = Modifier
                    .size(64.dp)
                    .clip(CircleShape)
                    .background(Color(0xFFE0F4FA)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Outlined.FolderSpecial,
                    contentDescription = null,
                    tint = Color(0xFF0083B0),
                    modifier = Modifier.size(30.dp)
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = "No $title added yet",
                style = MaterialTheme.typography.titleMedium.copy(
                    fontWeight = FontWeight.Bold,
                    fontSize = 17.sp
                ),
                color = MaterialTheme.colorScheme.onSurface,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(6.dp))

            Text(
                text = "Showcase your best $title to highlight your technical skills and real-world achievements.",
                style = MaterialTheme.typography.bodySmall.copy(
                    fontSize = 13.sp,
                    lineHeight = 19.sp
                ),
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(horizontal = 8.dp)
            )

            Spacer(modifier = Modifier.height(20.dp))

            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(10.dp))
                    .background(
                        Brush.horizontalGradient(
                            listOf(Color(0xFF0083B0), Color(0xFF00B4DB))
                        )
                    )
                    .clickable(onClick = onAddWorkClick)
                    .padding(horizontal = 24.dp, vertical = 12.dp),
                contentAlignment = Alignment.Center
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Add,
                        contentDescription = "Add $title",
                        tint = Color.White,
                        modifier = Modifier.size(18.dp)
                    )

                    Spacer(modifier = Modifier.width(8.dp))

                    Text(
                        text = "Add $title",
                        style = MaterialTheme.typography.labelLarge.copy(
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp
                        ),
                        color = Color.White
                    )
                }
            }
        }
    }
}