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
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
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


    // =========================================================================
    // Main Card
    // =========================================================================

    OutlinedCard(

        modifier =
            modifier
                .fillMaxWidth()
                .clip(
                    RoundedCornerShape(
                        24.dp
                    )
                )
                .clickable(
                    onClick = onClick
                ),

        shape =
            RoundedCornerShape(
                24.dp
            ),

        colors =
            CardDefaults.outlinedCardColors(

                containerColor =
                    Color.White
            ),

        border =
            BorderStroke(
                1.dp,
                Color(0xFFE8E8E8)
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
                            Color(0xFFF2F4F7)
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
                                Color(0xFF98A2B3),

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
                                Color(0xFF0096C7)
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
                            Color.White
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
                            Color(0xFF101828),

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
                                Color(0xFF0096C7),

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
                                Color(0xFF475467),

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
                                                Color(
                                                    0xFFE0F7FA
                                                )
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
                                            Color(
                                                0xFF007A93
                                            )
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
                                .clickable(
                                    onClick =
                                        onLikeClick
                                )
                                .padding(
                                    vertical = 6.dp,
                                    horizontal = 4.dp
                                )

                    ) {

                        Icon(

                            imageVector =

                                if (
                                    workItem.isLiked
                                ) {

                                    Icons.Filled.Favorite

                                } else {

                                    Icons.Outlined
                                        .FavoriteBorder
                                },

                            contentDescription =

                                if (
                                    workItem.isLiked
                                ) {

                                    "Unlike"

                                } else {

                                    "Like"
                                },

                            tint =

                                if (
                                    workItem.isLiked
                                ) {

                                    Color(
                                        0xFFE53935
                                    )

                                } else {

                                    Color(
                                        0xFF667085
                                    )
                                },

                            modifier =
                                Modifier.size(
                                    22.dp
                                )
                        )


                        Text(

                            text =
                                workItem
                                    .totalLikes
                                    .toString(),

                            style =
                                MaterialTheme
                                    .typography
                                    .titleMedium,

                            fontWeight =
                                FontWeight.Bold,

                            color =
                                Color(0xFF344054)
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
                                        Color(
                                            0xFF0096C7
                                        ),

                                    contentColor =
                                        Color.White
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