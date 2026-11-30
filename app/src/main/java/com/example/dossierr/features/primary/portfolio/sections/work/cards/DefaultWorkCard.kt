package com.example.dossierr.features.primary.portfolio.sections.work.cards

import android.content.Intent
import android.net.Uri
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.shrinkVertically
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.Code
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.Language
import androidx.compose.material.icons.outlined.OpenInNew
import androidx.compose.material.icons.outlined.Work
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedCard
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.dossierr.domain.model.WorkItem
import com.example.dossierr.features.primary.portfolio.sections.work.components.WorkItemMenu
import androidx.core.net.toUri


@OptIn(ExperimentalLayoutApi::class)
@Composable
fun DefaultWorkCard(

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
    // =================================================
    // Delete
    // =================================================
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
// Update
// =================================================

onUpdateClick: () -> Unit = {},



onDeleteClick: () -> Unit = {},


    // =================================================
    // Optional Links
    // =================================================

    githubUrl: String? = null,

    liveUrl: String? =
        workItem.workLink,

    otherUrl: String? = null,


    // =================================================
    // Modifier
    // =================================================

    modifier: Modifier = Modifier

) {

    // =========================================================================
    // Context
    // =========================================================================

    val context =
        LocalContext.current


    // =========================================================================
    // Work Links Menu State
    //
    // This menu is available to everyone.
    //
    // It contains:
    // - GitHub
    // - Live
    // - Other
    //
    // Update/Delete are handled separately
    // by WorkItemMenu and are owner-only.
    // =========================================================================

    var isLinksMenuExpanded by remember {

        mutableStateOf(false)
    }


    // =========================================================================
    // Like State Management
    // =========================================================================

    var isLikedState by remember(
        workItem.id,
        workItem.isLiked
    ) {

        mutableStateOf(
            workItem.isLiked
        )
    }


    var likesCountState by remember(
        workItem.id,
        workItem.totalLikes
    ) {

        mutableIntStateOf(
            workItem.totalLikes
        )
    }


    // =========================================================================
    // Skills Expansion State
    // =========================================================================

    var isSkillsExpanded by remember {

        mutableStateOf(false)
    }


    // =========================================================================
    // Open URL
    // =========================================================================

    fun openUrlInBrowser(
        url: String?
    ) {

        if (
            !url.isNullOrBlank()
        ) {

            val formattedUrl =

                if (
                    !url.startsWith("http://") &&
                    !url.startsWith("https://")
                ) {

                    "https://$url"

                } else {

                    url
                }


            runCatching {

                val intent = Intent(
                    Intent.ACTION_VIEW,
                    formattedUrl.toUri()
                )

                context.startActivity(
                    intent
                )
            }
        }
    }


    // =========================================================================
    // Project Image
    // =========================================================================

    val projectImage =

        workItem.workImage?.takeIf {
            it.isNotBlank()
        } ?: workItem.shortDescription
            ?.takeIf {

                it.startsWith("http://") ||
                        it.startsWith("https://")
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
                        .height(120.dp)
                        .background(
                            MaterialTheme.colorScheme.surface
                        )

            ) {

                // -----------------------------------------------------------------
                // Image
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
                                .height(120.dp)
                    )

                } else {

                    // -------------------------------------------------------------
                    // Empty Image
                    // -------------------------------------------------------------

                    Box(

                        modifier =
                            Modifier
                                .fillMaxWidth()
                                .height(120.dp),

                        contentAlignment =
                            Alignment.Center

                    ) {

                        Icon(

                            imageVector =
                                Icons.Outlined.Work,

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
                // Work Type Overlay Tag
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
            // Body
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
                // Title + Menus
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
                    // Work Links Menu
                    //
                    // Available to owner AND visitors.
                    //
                    // GitHub / Live / Other
                    // =========================================================

                    Box {

                        IconButton(

                            onClick = {

                                isLinksMenuExpanded =
                                    true
                            },

                            modifier =
                                Modifier.size(
                                    32.dp
                                )

                        ) {

                            Icon(

                                imageVector =
                                    Icons.Outlined.OpenInNew,

                                contentDescription =
                                    "Links",

                                tint =
                                    MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }


                        DropdownMenu(

                            expanded =
                                isLinksMenuExpanded,

                            onDismissRequest = {

                                isLinksMenuExpanded =
                                    false
                            },

                            shape =
                                RoundedCornerShape(
                                    16.dp
                                ),

                            modifier =
                                Modifier
                                    .background(
                                        MaterialTheme.colorScheme.surface
                                    )
                                    .width(
                                        220.dp
                                    )

                        ) {

                            // -------------------------------------------------
                            // GitHub
                            // -------------------------------------------------

                            val effectiveGithubUrl =

                                githubUrl
                                    ?: workItem.workLink
                                        ?.takeIf {

                                            it.contains(
                                                "github",
                                                ignoreCase = true
                                            )
                                        }


                            if (
                                !effectiveGithubUrl
                                    .isNullOrBlank()
                            ) {

                                DropdownMenuItem(

                                    text = {

                                        Text(

                                            text =
                                                "GitHub",

                                            fontWeight =
                                                FontWeight.SemiBold,

                                            color =
                                                MaterialTheme.colorScheme.onSurface
                                        )
                                    },

                                    leadingIcon = {

                                        Icon(

                                            imageVector =
                                                Icons.Outlined.Code,

                                            contentDescription =
                                                "GitHub",

                                            tint =
                                                MaterialTheme.colorScheme.onSurface,

                                            modifier =
                                                Modifier.size(
                                                    22.dp
                                                )
                                        )
                                    },

                                    onClick = {

                                        isLinksMenuExpanded =
                                            false

                                        openUrlInBrowser(
                                            effectiveGithubUrl
                                        )
                                    }
                                )
                            }


                            // -------------------------------------------------
                            // Live
                            // -------------------------------------------------

                            if (
                                !liveUrl.isNullOrBlank()
                            ) {

                                DropdownMenuItem(

                                    text = {

                                        Row(

                                            modifier =
                                                Modifier.fillMaxWidth(),

                                            horizontalArrangement =
                                                Arrangement.SpaceBetween,

                                            verticalAlignment =
                                                Alignment.CenterVertically

                                        ) {

                                            Text(

                                                text =
                                                    "Live",

                                                fontWeight =
                                                    FontWeight.SemiBold,

                                                color =
                                                    MaterialTheme.colorScheme.onSurface
                                            )


                                            Box(

                                                modifier =
                                                    Modifier
                                                        .clip(
                                                            RoundedCornerShape(
                                                                8.dp
                                                            )
                                                        )
                                                        .background(
                                                            Color(
                                                                0xFF2E275A
                                                            )
                                                        )
                                                        .padding(
                                                            6.dp
                                                        )

                                            ) {

                                                Icon(

                                                    imageVector =
                                                        Icons.Outlined
                                                            .AutoAwesome,

                                                    contentDescription =
                                                        null,

                                                    tint =
                                                        Color.White,

                                                    modifier =
                                                        Modifier.size(
                                                            14.dp
                                                        )
                                                )
                                            }
                                        }
                                    },

                                    leadingIcon = {

                                        Icon(

                                            imageVector =
                                                Icons.Outlined.OpenInNew,

                                            contentDescription =
                                                "Live",

                                            tint =
                                                MaterialTheme.colorScheme.primary,

                                            modifier =
                                                Modifier.size(
                                                    22.dp
                                                )
                                        )
                                    },

                                    onClick = {

                                        isLinksMenuExpanded =
                                            false

                                        openUrlInBrowser(
                                            liveUrl
                                        )
                                    }
                                )
                            }


                            // -------------------------------------------------
                            // Other
                            // -------------------------------------------------

                            if (
                                !otherUrl.isNullOrBlank()
                            ) {

                                DropdownMenuItem(

                                    text = {

                                        Text(

                                            text =
                                                "Other",

                                            fontWeight =
                                                FontWeight.SemiBold,

                                            color =
                                                MaterialTheme.colorScheme.onSurface
                                        )
                                    },

                                    leadingIcon = {

                                        Icon(

                                            imageVector =
                                                Icons.Outlined.Language,

                                            contentDescription =
                                                "Other",

                                            tint =
                                                MaterialTheme.colorScheme.primary,

                                            modifier =
                                                Modifier.size(
                                                    22.dp
                                                )
                                        )
                                    },

                                    onClick = {

                                        isLinksMenuExpanded =
                                            false

                                        openUrlInBrowser(
                                            otherUrl
                                        )
                                    }
                                )
                            }
                        }
                    }


                    // =========================================================
                    // Common Update / Delete Menu
                    //
                    // OWNER ONLY
                    //
                    // Visitors will never see this menu.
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
                // Subtitle / Tagline
                // =================================================================

                workItem.shortDescription
                    ?.takeIf {

                        it.isNotBlank() &&
                                !it.startsWith("http://") &&
                                !it.startsWith("https://")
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

                    val maxVisibleDefault =
                        4


                    val hasMoreSkills =
                        workItem
                            .technologies
                            .size >
                                maxVisibleDefault


                    val visibleSkills =

                        if (
                            isSkillsExpanded
                        ) {

                            workItem.technologies

                        } else {

                            workItem
                                .technologies
                                .take(
                                    maxVisibleDefault
                                )
                        }


                    Column(

                        verticalArrangement =
                            Arrangement.spacedBy(
                                6.dp
                            )

                    ) {

                        FlowRow(

                            horizontalArrangement =
                                Arrangement.spacedBy(
                                    8.dp
                                ),

                            verticalArrangement =
                                Arrangement.spacedBy(
                                    8.dp
                                ),

                            maxLines =

                                if (
                                    isSkillsExpanded
                                ) {

                                    Int.MAX_VALUE

                                } else {

                                    2
                                }

                        ) {

                            visibleSkills.forEach { tech ->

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


                            // -----------------------------------------------------
                            // View More / Show Less
                            // -----------------------------------------------------

                            if (
                                hasMoreSkills
                            ) {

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
                                                    0xFFF2F4F7
                                                )
                                            )
                                            .clickable {

                                                isSkillsExpanded =
                                                    !isSkillsExpanded
                                            }
                                            .padding(
                                                horizontal = 12.dp,
                                                vertical = 6.dp
                                            )

                                ) {

                                    Text(

                                        text =

                                            if (
                                                isSkillsExpanded
                                            ) {

                                                "Show less"

                                            } else {

                                                "+${
                                                    workItem
                                                        .technologies
                                                        .size -
                                                            maxVisibleDefault
                                                } more"
                                            },

                                        style =
                                            MaterialTheme
                                                .typography
                                                .labelMedium,

                                        fontWeight =
                                            FontWeight.Bold,

                                        color =
                                            Color(
                                                0xFF006494
                                            ),

                                        fontSize =
                                            12.sp
                                    )
                                }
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


                // =================================================================
                // Like Button
                // =================================================================

                Row(

                    modifier =
                        Modifier.fillMaxWidth(),

                    verticalAlignment =
                        Alignment.CenterVertically,

                    horizontalArrangement =
                        Arrangement.Start

                ) {

                    val targetBgColor =

                        if (
                            isLikedState
                        ) {

                            MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.5f)

                        } else {

                            Color.Transparent
                        }


                    val targetContentColor =

                        if (
                            isLikedState
                        ) {

                            MaterialTheme.colorScheme.error

                        } else {

                            MaterialTheme.colorScheme.onSurfaceVariant
                        }


                    val animatedBgColor by
                    animateColorAsState(

                        targetValue =
                            targetBgColor,

                        animationSpec =
                            tween(
                                durationMillis =
                                    200
                            ),

                        label =
                            "LikeBgAnimation"
                    )


                    val animatedContentColor by
                    animateColorAsState(

                        targetValue =
                            targetContentColor,

                        animationSpec =
                            tween(
                                durationMillis =
                                    200
                            ),

                        label =
                            "LikeContentAnimation"
                    )


                    Row(

                        verticalAlignment =
                            Alignment.CenterVertically,

                        horizontalArrangement =
                            Arrangement.spacedBy(
                                8.dp
                            ),

                        modifier =
                            Modifier
                                .clip(
                                    RoundedCornerShape(
                                        16.dp
                                    )
                                )
                                .background(
                                    animatedBgColor
                                )
                                .clickable(enabled = !isOwner && !isLikedState) {
                                    isLikedState = true
                                    likesCountState += 1
                                    onLikeClick()
                                }
                                .padding(
                                    horizontal = 16.dp,
                                    vertical = 10.dp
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
                                animatedContentColor,

                            modifier =
                                Modifier.size(
                                    20.dp
                                )
                        )


                        Text(

                            text =
                                "$likesCountState",

                            style =
                                MaterialTheme
                                    .typography
                                    .labelLarge,

                            fontWeight =
                                FontWeight.Bold,

                            color =
                                animatedContentColor
                        )
                    }
                }
            }
        }
    }
}