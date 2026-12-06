package com.example.dossierr.features.primary.portfolio.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material.icons.outlined.HourglassTop
import androidx.compose.material.icons.outlined.PeopleAlt
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.PersonAdd
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.TextButton
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.dossierr.domain.model.ProfileLinkStatus
import com.example.dossierr.domain.model.PublicUserSummary

@Composable
fun PortfolioLinkCard(
    isOwner: Boolean,
    linkedPeopleCount: Int,
    linkedPeopleAvatars: List<String> = emptyList(),
    recentLinkedUsers: List<PublicUserSummary> = emptyList(),
    linkStatus: ProfileLinkStatus = ProfileLinkStatus.NOT_LINKED,
    requestSent: Boolean = false,
    isSendingRequest: Boolean = false,
    onSendRequest: () -> Unit = {},
    onUnlinkProfile: () -> Unit = {},
    onCardClick: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val isDarkTheme = MaterialTheme.colorScheme.background.luminance() < 0.5f
    val cardFill = if (isDarkTheme) {
        MaterialTheme.colorScheme.surface.copy(alpha = 0.85f)
    } else {
        Color.White
    }

    val primaryAqua = Color(0xFF0083B0)

    if (!isOwner) {
        var showUnlinkConfirmation by remember { mutableStateOf(false) }
        val effectiveStatus = when {
            linkStatus == ProfileLinkStatus.LINKED -> ProfileLinkStatus.LINKED
            linkStatus == ProfileLinkStatus.LINKING || requestSent -> ProfileLinkStatus.LINKING
            else -> ProfileLinkStatus.NOT_LINKED
        }

        val buttonColors = when (effectiveStatus) {
            ProfileLinkStatus.LINKED -> ButtonDefaults.buttonColors(
                containerColor = if (isDarkTheme) Color(0xFF4B5563) else Color(0xFFE5E7EB),
                contentColor = if (isDarkTheme) Color.White else Color(0xFF374151),
                disabledContainerColor = if (isDarkTheme) Color(0xFF4B5563) else Color(0xFFE5E7EB),
                disabledContentColor = if (isDarkTheme) Color.White else Color(0xFF374151)
            )
            ProfileLinkStatus.LINKING -> ButtonDefaults.buttonColors(
                containerColor = primaryAqua.copy(alpha = 0.15f),
                contentColor = primaryAqua,
                disabledContainerColor = primaryAqua.copy(alpha = 0.15f),
                disabledContentColor = primaryAqua
            )
            ProfileLinkStatus.NOT_LINKED -> ButtonDefaults.buttonColors(
                containerColor = primaryAqua,
                contentColor = Color.White,
                disabledContainerColor = primaryAqua.copy(alpha = 0.6f),
                disabledContentColor = Color.White.copy(alpha = 0.7f)
            )
        }

        Button(
            modifier = modifier.fillMaxWidth(),
            onClick = {
                if (effectiveStatus == ProfileLinkStatus.LINKED) {
                    showUnlinkConfirmation = true
                } else if (effectiveStatus == ProfileLinkStatus.NOT_LINKED) {
                    onSendRequest()
                }
            },
            enabled = !isSendingRequest && effectiveStatus != ProfileLinkStatus.LINKING,
            shape = RoundedCornerShape(12.dp),
            colors = buttonColors
        ) {
            if (isSendingRequest) {
                CircularProgressIndicator(
                    modifier = Modifier
                        .size(18.dp)
                        .padding(end = 6.dp),
                    strokeWidth = 2.dp,
                    color = if (isDarkTheme) Color.White else Color(0xFF374151)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "Updating...",
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold
                )
            } else {
                val (icon, text) = when {
                    effectiveStatus == ProfileLinkStatus.LINKED -> Icons.Outlined.Check to "Linked"
                    effectiveStatus == ProfileLinkStatus.LINKING -> Icons.Outlined.HourglassTop to "Linking"
                    else -> Icons.Outlined.PersonAdd to "Send link request"
                }
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    modifier = Modifier
                        .size(20.dp)
                        .padding(end = 6.dp)
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = text,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        if (showUnlinkConfirmation) {
            AlertDialog(
                onDismissRequest = { showUnlinkConfirmation = false },
                title = {
                    Text(
                        text = "Unlink profile?",
                        fontWeight = FontWeight.Bold
                    )
                },
                text = {
                    Text("Are you sure you want to unlink this profile? This will remove the link for both users.")
                },
                confirmButton = {
                    TextButton(
                        enabled = !isSendingRequest,
                        onClick = {
                            showUnlinkConfirmation = false
                            onUnlinkProfile()
                        }
                    ) {
                        Text("Yes, unlink", color = MaterialTheme.colorScheme.error)
                    }
                },
                dismissButton = {
                    TextButton(onClick = { showUnlinkConfirmation = false }) {
                        Text("Cancel")
                    }
                },
                shape = RoundedCornerShape(20.dp),
                containerColor = MaterialTheme.colorScheme.surface
            )
        }
        return
    }

    // Owner Side Content (Clickable)
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clickable(enabled = onCardClick != null) { onCardClick?.invoke() }
            .padding(horizontal = 16.dp, vertical = 2.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .clip(CircleShape)
                        .background(primaryAqua.copy(alpha = 0.12f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Outlined.PeopleAlt,
                        contentDescription = null,
                        tint = primaryAqua,
                        modifier = Modifier.size(20.dp)
                    )
                }
                Spacer(modifier = Modifier.width(10.dp))
                Text(
                    text = "Linked with",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                if (linkedPeopleCount > 0) {
                    val countToDisplay = minOf(linkedPeopleCount, 2)

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy((-8).dp)
                    ) {
                        for (i in 0 until countToDisplay) {
                            val user = recentLinkedUsers.getOrNull(i)
                            val avatarUrl = user?.avatarUrl ?: linkedPeopleAvatars.getOrNull(i)
                            Box(
                                modifier = Modifier
                                    .size(36.dp)
                                    .border(2.dp, cardFill, CircleShape)
                                    .clip(CircleShape)
                                    .background(MaterialTheme.colorScheme.primaryContainer),
                                contentAlignment = Alignment.Center
                            ) {
                                if (!avatarUrl.isNullOrBlank()) {
                                    AsyncImage(
                                        model = avatarUrl,
                                        contentDescription = "Linked User",
                                        contentScale = ContentScale.Crop,
                                        modifier = Modifier.fillMaxSize()
                                    )
                                } else {
                                    val initial = user?.fullName?.ifBlank { user.username }?.take(1)?.uppercase() ?: ""
                                    if (initial.isNotBlank()) {
                                        Text(
                                            text = initial,
                                            fontSize = 14.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.onPrimaryContainer
                                        )
                                    } else {
                                        Icon(
                                            imageVector = Icons.Outlined.Person,
                                            contentDescription = null,
                                            tint = MaterialTheme.colorScheme.onPrimaryContainer,
                                            modifier = Modifier.size(20.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }

                    if (linkedPeopleCount > 2) {
                        val remainingCount = linkedPeopleCount - countToDisplay
                        Text(
                            text = "+$remainingCount more",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF00B4D8)
                        )
                    } else {
                        val names = recentLinkedUsers.take(countToDisplay).map { user ->
                            user.fullName.ifBlank { "@${user.username}" }
                        }.filter { it.isNotBlank() }

                        val namesText = if (names.isNotEmpty()) {
                            names.joinToString(", ")
                        } else {
                            "$linkedPeopleCount"
                        }

                        Text(
                            text = namesText,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF00B4D8),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                } else {
                    Text(
                        text = "0",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
