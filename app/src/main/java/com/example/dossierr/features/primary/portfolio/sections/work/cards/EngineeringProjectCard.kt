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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.Engineering
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.Link
import androidx.compose.material.icons.outlined.MoreVert
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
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

    @Suppress("UNUSED_PARAMETER")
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

        workItem.workImage?.takeIf {
            it.isNotBlank()
        } ?: workItem.shortDescription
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
                        16.dp
                    )
                )
                .clickable(
                    onClick = onClick
                ),

        shape =
            RoundedCornerShape(
                16.dp
            ),

        colors =
            CardDefaults.cardColors(
                containerColor =
                    MaterialTheme.colorScheme.surface
            ),

        border = BorderStroke(
            width = 1.dp,
            color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f)
        ),

        elevation =
            CardDefaults.cardElevation(
                defaultElevation = 2.dp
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
                            MaterialTheme.colorScheme.surfaceVariant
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

                // Top-Right Menu Button
                Box(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(12.dp)
                ) {
                    var showMenu by remember { mutableStateOf(false) }

                    Surface(
                        shape = CircleShape,
                        color = Color.Black.copy(alpha = 0.5f),
                        modifier = Modifier
                            .size(34.dp)
                            .clickable { showMenu = true }
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Outlined.MoreVert,
                                contentDescription = "More Options",
                                tint = Color.White,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }

                    DropdownMenu(
                        expanded = showMenu,
                        onDismissRequest = { showMenu = false }
                    ) {
                        if (isOwner) {
                            DropdownMenuItem(
                                text = { Text("Edit") },
                                onClick = {
                                    showMenu = false
                                    onUpdateClick()
                                }
                            )
                            DropdownMenuItem(
                                text = { Text("Delete", color = Color.Red) },
                                onClick = {
                                    showMenu = false
                                    onDeleteClick()
                                }
                            )
                        } else {
                            if (!workItem.workLink.isNullOrBlank()) {
                                DropdownMenuItem(
                                    text = { Text("Visit link") },
                                    onClick = {
                                        showMenu = false
                                        onExternalLinkClick()
                                    }
                                )
                            }
                        }
                    }
                }
            }


            // =================================================================
            // Card Body
            // =================================================================

            Column(

                modifier =
                    Modifier
                        .fillMaxWidth()
                        .padding(start = 16.dp, end = 16.dp, top = 14.dp, bottom = 8.dp),

                verticalArrangement =
                    Arrangement.spacedBy(
                        6.dp
                    )

            ) {

                // =============================================================
                // Title
                // =============================================================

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
                        TextOverflow.Ellipsis
                )


                // =================================================================
                // Short Description / Tagline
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
                                    .titleMedium,

                            fontWeight =
                                FontWeight.Bold,

                            color =
                                Color(0xFF0284C7),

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
                                Color(0xFF64748B),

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

                    Spacer(modifier = Modifier.height(2.dp))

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

                                val tagStyle = getTechTagStyle(tech)

                                Surface(

                                    shape =
                                        RoundedCornerShape(
                                            8.dp
                                        ),

                                    color =
                                        tagStyle.backgroundColor,

                                    border =
                                        BorderStroke(
                                            width = 1.dp,
                                            color = tagStyle.borderColor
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
                                            tagStyle.textColor,

                                        modifier =
                                            Modifier.padding(
                                                horizontal = 10.dp,
                                                vertical = 5.dp
                                            )
                                    )
                                }
                            }
                    }
                }


                // =================================================================
                // Footer
                // =================================================================

                HorizontalDivider(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 4.dp, bottom = 2.dp),
                    thickness = 1.dp,
                    color = Color(0xFFF1F5F9)
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    // Left Footer Actions (Link + Bookmark)
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        if (!workItem.workLink.isNullOrBlank()) {
                            Box(
                                modifier = Modifier
                                    .clip(CircleShape)
                                    .clickable(onClick = onExternalLinkClick)
                                    .padding(4.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.Link,
                                    contentDescription = "Visit link",
                                    tint = Color(0xFF64748B),
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }

                        var isBookmarked by remember { mutableStateOf(false) }
                        Box(
                            modifier = Modifier
                                .clip(CircleShape)
                                .clickable { isBookmarked = !isBookmarked }
                                .padding(4.dp)
                        ) {
                            Icon(
                                imageVector = if (isBookmarked) Icons.Filled.Bookmark else Icons.Outlined.BookmarkBorder,
                                contentDescription = "Bookmark",
                                tint = if (isBookmarked) MaterialTheme.colorScheme.primary else Color(0xFF64748B),
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }

                    // Right Footer Action (Like Button)
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .clickable {
                                isLikedState = !isLikedState
                                likesCountState += if (isLikedState) 1 else -1
                                onLikeClick()
                            }
                            .padding(vertical = 2.dp, horizontal = 4.dp)
                    ) {
                        Icon(
                            imageVector = if (isLikedState) Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder,
                            contentDescription = "Like",
                            tint = if (isLikedState) Color(0xFFE53935) else Color(0xFF64748B),
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = likesCountState.toString(),
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.Medium,
                            color = if (isLikedState) Color(0xFFE53935) else Color(0xFF475569)
                        )
                    }
                }
            }
        }
    }
}
