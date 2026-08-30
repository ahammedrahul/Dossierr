package com.example.dossierr.features.primary.profile.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Article
import androidx.compose.material.icons.automirrored.outlined.Article
import androidx.compose.material.icons.filled.Article
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.SmartDisplay
import androidx.compose.material.icons.filled.VideoCameraFront
import androidx.compose.material.icons.outlined.Article
import androidx.compose.material.icons.outlined.Image
import androidx.compose.material.icons.outlined.SmartDisplay
import androidx.compose.material.icons.outlined.VideoCameraFront
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import com.example.dossierr.features.primary.profile.ProfileContentType

@Composable
fun ProfileContentTabs(
    selectedContentType: ProfileContentType,
    onContentTypeSelected: (ProfileContentType) -> Unit,
    modifier: Modifier = Modifier
) {

    val contentTypes = listOf(
        ProfileContentType.POSTS,
        ProfileContentType.IMAGES,
        ProfileContentType.VIDEOS,
        ProfileContentType.VLOGS
    )

    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(52.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {

        contentTypes.forEach { contentType ->

            ProfileContentTabItem(
                contentType = contentType,
                selected = selectedContentType == contentType,
                onClick = {
                    onContentTypeSelected(contentType)
                },
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Composable
private fun ProfileContentTabItem(
    contentType: ProfileContentType,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {

    Box(
        modifier = modifier
            .height(52.dp)
            .clickable(
                onClick = onClick
            ),
        contentAlignment = Alignment.Center
    ) {

        Icon(
            imageVector = if (selected) {
                contentType.selectedIcon()
            } else {
                contentType.unselectedIcon()
            },
            contentDescription = contentType.contentDescription(),
            modifier = Modifier.size(24.dp),
            tint = Color.Black
        )
    }
}

private fun ProfileContentType.selectedIcon(): ImageVector {

    return when (this) {

        ProfileContentType.POSTS ->
            Icons.AutoMirrored.Filled.Article

        ProfileContentType.IMAGES ->
            Icons.Filled.Image

        ProfileContentType.VIDEOS ->
            Icons.Filled.SmartDisplay

        ProfileContentType.VLOGS ->
            Icons.Filled.VideoCameraFront
    }
}

private fun ProfileContentType.unselectedIcon(): ImageVector {

    return when (this) {

        ProfileContentType.POSTS ->
            Icons.AutoMirrored.Outlined.Article

        ProfileContentType.IMAGES ->
            Icons.Outlined.Image

        ProfileContentType.VIDEOS ->
            Icons.Outlined.SmartDisplay

        ProfileContentType.VLOGS ->
            Icons.Outlined.VideoCameraFront
    }
}

private fun ProfileContentType.contentDescription(): String {

    return when (this) {

        ProfileContentType.POSTS ->
            "Posts"

        ProfileContentType.IMAGES ->
            "Images"

        ProfileContentType.VIDEOS ->
            "Videos"

        ProfileContentType.VLOGS ->
            "Vlogs"
    }
}