package com.example.dossierr.features.primary.profile.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.Article
import androidx.compose.material.icons.outlined.Article
import androidx.compose.material.icons.outlined.Collections
import androidx.compose.material.icons.outlined.SmartDisplay
import androidx.compose.material.icons.outlined.VideoCameraFront
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.dossierr.features.primary.profile.ProfileContentItem
import com.example.dossierr.features.primary.profile.ProfileContentType

@Composable
fun ProfileContent(
    selectedContentType: ProfileContentType,
    posts: List<ProfileContentItem>,
    images: List<ProfileContentItem>,
    videos: List<ProfileContentItem>,
    vlogs: List<ProfileContentItem>,
    modifier: Modifier = Modifier,
    onContentClick: (ProfileContentItem) -> Unit = {}
) {

    val selectedContent = when (selectedContentType) {

        ProfileContentType.POSTS -> posts

        ProfileContentType.IMAGES -> images

        ProfileContentType.VIDEOS -> videos

        ProfileContentType.VLOGS -> vlogs
    }

    if (selectedContent.isEmpty()) {

        EmptyProfileContent(
            contentType = selectedContentType,
            modifier = modifier
        )

    } else {

        Column(
            modifier = modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {

            selectedContent.forEach { item ->

                ProfileContentItemCard(
                    item = item,
                    contentType = selectedContentType,
                    onClick = {
                        onContentClick(item)
                    }
                )
            }
        }
    }
}

@Composable
private fun ProfileContentItemCard(
    item: ProfileContentItem,
    contentType: ProfileContentType,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {

    Card(
        modifier = modifier.fillMaxWidth(),
        onClick = onClick,
        shape = RoundedCornerShape(20.dp),

        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),

        elevation = CardDefaults.cardElevation(
            defaultElevation = 2.dp,
            pressedElevation = 1.dp
        )
    ) {

        Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {

            // =========================
            // Content Type + Date
            // =========================

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {

                ContentTypeIcon(
                    contentType = contentType
                )

                Spacer(
                    modifier = Modifier.size(12.dp)
                )

                Text(
                    text = contentType.displayName(),
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.primary
                )

                Spacer(
                    modifier = Modifier.weight(1f)
                )

                if (item.createdAt.isNotBlank()) {

                    Text(
                        text = item.createdAt,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            // =========================
            // Title
            // =========================

            if (item.title.isNotBlank()) {

                Text(
                    text = item.title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }

            // =========================
            // Description
            // =========================

            if (item.description.isNotBlank()) {

                Text(
                    text = item.description,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 3,
                    overflow = TextOverflow.Ellipsis
                )
            }

            /*
             * Later:
             *
             * Posts  -> text / attached media
             * Images -> image preview grid
             * Videos -> thumbnail + play button
             * Vlogs  -> large thumbnail + duration
             *
             * We will add those when real media data
             * is connected.
             */
        }
    }
}

@Composable
private fun ContentTypeIcon(
    contentType: ProfileContentType
) {

    Box(
        modifier = Modifier
            .size(38.dp)
            .background(
                color = MaterialTheme.colorScheme.primaryContainer,
                shape = CircleShape
            ),
        contentAlignment = Alignment.Center
    ) {

        Icon(
            imageVector = contentType.icon(),
            contentDescription = null,
            modifier = Modifier.size(20.dp),
            tint = MaterialTheme.colorScheme.onPrimaryContainer
        )
    }
}

@Composable
private fun EmptyProfileContent(
    contentType: ProfileContentType,
    modifier: Modifier = Modifier
) {

    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(
                horizontal = 24.dp,
                vertical = 64.dp
            ),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {

        // Large empty-state icon

        Box(
            modifier = Modifier
                .size(72.dp)
                .background(
                    color = MaterialTheme.colorScheme.surfaceVariant,
                    shape = CircleShape
                ),
            contentAlignment = Alignment.Center
        ) {

            Icon(
                imageVector = contentType.icon(),
                contentDescription = null,
                modifier = Modifier.size(32.dp),
                tint = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        Text(
            text = contentType.emptyTitle(),
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.SemiBold
        )

        Text(
            text = contentType.emptyDescription(),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

private fun ProfileContentType.icon(): ImageVector {

    return when (this) {

        ProfileContentType.POSTS ->
            Icons.AutoMirrored.Outlined.Article

        ProfileContentType.IMAGES ->
            Icons.Outlined.Collections

        ProfileContentType.VIDEOS ->
            Icons.Outlined.SmartDisplay

        ProfileContentType.VLOGS ->
            Icons.Outlined.VideoCameraFront
    }
}

private fun ProfileContentType.displayName(): String {

    return when (this) {

        ProfileContentType.POSTS ->
            "Post"

        ProfileContentType.IMAGES ->
            "Image"

        ProfileContentType.VIDEOS ->
            "Video"

        ProfileContentType.VLOGS ->
            "Vlog"
    }
}

private fun ProfileContentType.emptyTitle(): String {

    return when (this) {

        ProfileContentType.POSTS ->
            "No posts yet"

        ProfileContentType.IMAGES ->
            "No images yet"

        ProfileContentType.VIDEOS ->
            "No videos yet"

        ProfileContentType.VLOGS ->
            "No vlogs yet"
    }
}

private fun ProfileContentType.emptyDescription(): String {

    return when (this) {

        ProfileContentType.POSTS ->
            "Your published posts will appear here."

        ProfileContentType.IMAGES ->
            "Your shared images will appear here."

        ProfileContentType.VIDEOS ->
            "Your uploaded videos will appear here."

        ProfileContentType.VLOGS ->
            "Your published vlogs will appear here."
    }
}