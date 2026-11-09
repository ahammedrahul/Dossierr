package com.example.dossierr.features.primary.portfolio.sections.work.cards

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.outlined.Engineering
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.dossierr.domain.model.WorkItem
import com.example.dossierr.features.primary.portfolio.sections.work.components.WorkItemMenu


@OptIn(ExperimentalLayoutApi::class)
@Composable
fun EngineeringProjectCard(

    // =================================================
    // Work Item
    // =================================================

    workItem: WorkItem,


    // =================================================
    // Ownership
    // =================================================

    /**
     * True when the current user owns
     * the portfolio.
     *
     * Owner:
     *      -> Update/Delete menu visible
     *
     * Visitor:
     *      -> Update/Delete menu hidden
     */
    isOwner: Boolean,


    // =================================================
    // Card Click
    // =================================================

    onClick: () -> Unit,


    // =================================================
    // Like
    // =================================================

    onLikeClick: () -> Unit,


    // =================================================
    // Repository
    // =================================================

    onRepositoryClick: () -> Unit,


    // =================================================
    // External Link
    // =================================================

    onExternalLinkClick: () -> Unit,


    // =================================================
    // Update
    // =================================================

    onUpdateClick: () -> Unit = {},


    // =================================================
    // Delete
    // =================================================

    onDeleteClick: () -> Unit = {},


    // =================================================
    // Modifier
    // =================================================

    modifier: Modifier = Modifier

) {

    // =========================================================================
    // Extract Image URL
    // =========================================================================

    val projectImage =

        workItem.shortDescription
            ?.takeIf {

                it.startsWith("http://") ||
                        it.startsWith("https://")
            }


    var isLikedState by remember(workItem.id, workItem.isLiked) {
        mutableStateOf(workItem.isLiked)
    }
    var likesCountState by remember(workItem.id, workItem.totalLikes) {
        mutableIntStateOf(workItem.totalLikes)
    }

    // =========================================================================
    // Main Card
    // =========================================================================

    Card(

        modifier =
            modifier
                .fillMaxWidth()
                .clip(
                    RoundedCornerShape(
                        20.dp
                    )
                )
                .clickable(
                    onClick = onClick
                ),

        shape =
            RoundedCornerShape(
                20.dp
            ),

        colors =
            CardDefaults.cardColors(
                containerColor =
                    MaterialTheme.colorScheme.surfaceVariant
            ),

        elevation =
            CardDefaults.cardElevation(
                defaultElevation = 0.dp
            )

    ) {

        Column(

            modifier =
                Modifier.fillMaxWidth()

        ) {

            // =================================================================
            // Header Image
            // =================================================================

            Box(

                modifier =
                    Modifier
                        .fillMaxWidth()
                        .height(180.dp)
                        .background(
                            MaterialTheme.colorScheme.surface
                        )

            ) {

                // -----------------------------------------------------------------
                // Project Image
                // -----------------------------------------------------------------

                if (
                    !projectImage.isNullOrBlank()
                ) {

                    AsyncImage(

                        model =
                            projectImage,

                        contentDescription =
                            workItem.title,

                        contentScale =
                            ContentScale.Crop,

                        modifier =
                            Modifier
                                .fillMaxWidth()
                                .height(180.dp)
                    )

                } else {

                    // -------------------------------------------------------------
                    // Empty Image
                    // -------------------------------------------------------------

                    Box(

                        modifier =
                            Modifier
                                .fillMaxWidth()
                                .height(180.dp),

                        contentAlignment =
                            Alignment.Center

                    ) {

                        Icon(

                            imageVector =
                                Icons.Outlined.Engineering,

                            contentDescription =
                                null,

                            tint =
                                MaterialTheme.colorScheme.onSurfaceVariant,

                            modifier =
                                Modifier.size(
                                    48.dp
                                )
                        )
                    }
                }


                // -----------------------------------------------------------------
                // Work Type Badge
                // -----------------------------------------------------------------

                Box(

                    modifier =
                        Modifier
                            .padding(
                                top = 12.dp,
                                start = 12.dp
                            )
                            .clip(
                                RoundedCornerShape(
                                    12.dp
                                )
                            )
                            .background(
                                MaterialTheme.colorScheme.primary
                            )
                            .padding(
                                horizontal = 14.dp,
                                vertical = 6.dp
                            )

                ) {

                    Text(

                        text =
                            workItem
                                .workType
                                .displayName,

                        style =
                            MaterialTheme
                                .typography
                                .labelMedium,

                        fontWeight =
                            FontWeight.Bold,

                        color =
                            MaterialTheme.colorScheme.onPrimary
                    )
                }
            }


            // =================================================================
            // Card Body
            // =================================================================

            Column(

                modifier =
                    Modifier
                        .fillMaxWidth()
                        .padding(20.dp),

                verticalArrangement =
                    Arrangement.spacedBy(
                        12.dp
                    )

            ) {

                // =============================================================
                // Title + Common Work Menu
                // =============================================================

                Row(

                    modifier =
                        Modifier.fillMaxWidth(),

                    horizontalArrangement =
                        Arrangement.SpaceBetween,

                    verticalAlignment =
                        Alignment.CenterVertically

                ) {

                    // ---------------------------------------------------------
                    // Title
                    // ---------------------------------------------------------

                    Text(

                        text =
                            workItem.title,

                        style =
                            MaterialTheme
                                .typography
                                .titleLarge,

                        fontWeight =
                            FontWeight.Bold,

                        color =
                            MaterialTheme.colorScheme.onSurface,

                        maxLines = 1,

                        overflow =
                            TextOverflow.Ellipsis,

                        modifier =
                            Modifier.weight(1f)
                    )


                    // =========================================================
                    // Shared Update/Delete Menu
                    //
                    // OWNER ONLY
                    //
                    // Visitors do not see this menu.
                    // =========================================================

                    if (isOwner) {

                        WorkItemMenu(

                            onUpdateClick = {

                                onUpdateClick()
                            },

                            onDeleteClick = {

                                onDeleteClick()
                            }
                        )
                    }
                }


                // =================================================================
                // Short Description
                // =================================================================

                workItem.shortDescription
                    ?.takeIf {

                        it.isNotBlank()
                    }
                    ?.let { tagline ->

                        Text(

                            text =
                                tagline,

                            style =
                                MaterialTheme
                                    .typography
                                    .titleSmall,

                            fontWeight =
                                FontWeight.SemiBold,

                            color =
                                MaterialTheme.colorScheme.primary,

                            maxLines = 1,

                            overflow =
                                TextOverflow.Ellipsis
                        )
                    }


                // =================================================================
                // Detailed Description
                // =================================================================

                workItem.detailedDescription
                    ?.takeIf {

                        it.isNotBlank()
                    }
                    ?.let { detail ->

                        Text(

                            text =
                                detail,

                            style =
                                MaterialTheme
                                    .typography
                                    .bodyMedium,

                            color =
                                MaterialTheme.colorScheme.onSurfaceVariant,

                            maxLines = 2,

                            overflow =
                                TextOverflow.Ellipsis
                        )
                    }


                // =================================================================
                // Technologies
                // =================================================================

                if (
                    workItem.technologies.isNotEmpty()
                ) {

                    FlowRow(

                        horizontalArrangement =
                            Arrangement.spacedBy(
                                8.dp
                            ),

                        verticalArrangement =
                            Arrangement.spacedBy(
                                8.dp
                            )

                    ) {

                        workItem
                            .technologies
                            .take(4)
                            .forEach { tech ->

                                Box(

                                    modifier =
                                        Modifier
                                            .clip(
                                                RoundedCornerShape(
                                                    10.dp
                                                )
                                            )
                                            .background(
                                                MaterialTheme.colorScheme.primaryContainer
                                            )
                                            .padding(
                                                horizontal = 12.dp,
                                                vertical = 6.dp
                                            )

                                ) {

                                    Text(

                                        text =
                                            tech,

                                        style =
                                            MaterialTheme
                                                .typography
                                                .labelMedium,

                                        fontWeight =
                                            FontWeight.SemiBold,

                                        color =
                                            MaterialTheme.colorScheme.onPrimaryContainer
                                    )
                                }
                            }
                    }
                }


                // =================================================================
                // Footer
                // =================================================================

                Spacer(

                    modifier =
                        Modifier.height(
                            4.dp
                        )
                )


                Row(

                    modifier =
                        Modifier.fillMaxWidth(),

                    verticalAlignment =
                        Alignment.CenterVertically,

                    horizontalArrangement =
                        Arrangement.SpaceBetween

                ) {

                    // =============================================================
                    // Like
                    // =============================================================

                    Row(

                        verticalAlignment =
                            Alignment.CenterVertically,

                        horizontalArrangement =
                            Arrangement.spacedBy(
                                6.dp
                            ),

                        modifier =
                            Modifier
                                .clip(
                                    RoundedCornerShape(
                                        12.dp
                                    )
                                )
                                .background(
                                    if (isLikedState) MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.5f) else Color.Transparent
                                )
                                .clickable(enabled = !isOwner && !isLikedState) {
                                    isLikedState = true
                                    likesCountState += 1
                                    onLikeClick()
                                }
                                .padding(
                                    vertical = 8.dp,
                                    horizontal = 12.dp
                                )

                    ) {

                        Icon(

                            imageVector =

                                if (
                                    isLikedState
                                ) {

                                    Icons.Filled.Favorite

                                } else {

                                    Icons.Outlined
                                        .FavoriteBorder
                                },

                            contentDescription =

                                if (
                                    isLikedState
                                ) {

                                    "Unlike"

                                } else {

                                    "Like"
                                },

                            tint =

                                if (
                                    isLikedState
                                ) {

                                    MaterialTheme.colorScheme.error

                                } else {

                                    MaterialTheme.colorScheme.onSurfaceVariant
                                },

                            modifier =
                                Modifier.size(
                                    22.dp
                                )
                        )


                        Text(

                            text =
                                likesCountState
                                    .toString(),

                            style =
                                MaterialTheme
                                    .typography
                                    .titleMedium,

                            fontWeight =
                                FontWeight.Bold,

                            color =
                                if (isLikedState) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }


                    // =============================================================
                    // Explore
                    // =============================================================

                    Button(

                        onClick =
                            onExternalLinkClick,

                        colors =
                            ButtonDefaults
                                .buttonColors(

                                    containerColor =
                                        MaterialTheme.colorScheme.primary,

                                    contentColor =
                                        MaterialTheme.colorScheme.onPrimary
                                ),

                        shape =
                            RoundedCornerShape(
                                20.dp
                            ),

                        modifier =
                            Modifier.height(
                                40.dp
                            )

                    ) {

                        Text(

                            text =
                                workItem
                                    .workLinkTitle
                                    ?: "Explore",

                            style =
                                MaterialTheme
                                    .typography
                                    .labelLarge,

                            fontWeight =
                                FontWeight.Bold
                        )
                    }
                }
            }
        }
    }
}