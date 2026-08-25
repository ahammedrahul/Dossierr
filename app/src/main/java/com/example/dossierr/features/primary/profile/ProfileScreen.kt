package com.example.dossierr.features.primary.profile

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.DynamicFeed
import androidx.compose.material.icons.outlined.PeopleOutline
import androidx.compose.material.icons.outlined.Star
import androidx.compose.material.ripple.rememberRipple
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.dossierr.features.primary.profile.components.ProfileContent
import com.example.dossierr.features.primary.profile.components.ProfileContentTabs
import com.example.dossierr.features.primary.profile.components.ProfileHeader

// =========================================================
// Dark Aqua Theme Colors & Gradients
// =========================================================

private val DarkAquaPrimary = Color(0xFF0083B0)
private val DarkAquaSecondary = Color(0xFF00B4DB)

private val DarkAquaGradient = Brush.horizontalGradient(
    colors = listOf(
        DarkAquaPrimary,
        DarkAquaSecondary
    )
)

@Composable
fun ProfileScreen(
    onSettingsClick: () -> Unit = {},
    onLinkedClick: () -> Unit = {},
    onCreatePostClick: () -> Unit = {},
    viewModel: ProfileViewModel = hiltViewModel()
) {

    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White)
    ) {
        when {

            // =================================================
            // Loading State
            // =================================================

            uiState.isLoading -> {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(
                        color = DarkAquaPrimary,
                        strokeWidth = 2.5.dp
                    )
                }
            }

            // =================================================
            // Error State
            // =================================================

            uiState.errorMessage != null -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(24.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = uiState.errorMessage ?: "Unable to load profile.",
                        style = MaterialTheme.typography.bodyMedium.copy(
                            fontWeight = FontWeight.Medium
                        ),
                        color = MaterialTheme.colorScheme.error,
                        textAlign = TextAlign.Center
                    )
                }
            }

            // =================================================
            // Profile Main Content
            // =================================================

            else -> {
                val hasNoContent = uiState.posts.isEmpty() &&
                        uiState.images.isEmpty() &&
                        uiState.videos.isEmpty() &&
                        uiState.vlogs.isEmpty()

                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(bottom = 32.dp),
                    verticalArrangement = Arrangement.spacedBy(20.dp)
                ) {

                    // =========================================
                    // Profile Header
                    // =========================================

                    item {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 20.dp)
                                .padding(top = 16.dp)
                        ) {
                            ProfileHeader(
                                fullName = uiState.fullName,
                                headline = uiState.headline,
                                profession = uiState.profession,
                                profileImageUrl = uiState.profileImageUrl
                            )
                        }
                    }

                    // =========================================
                    // Linked Metric Card (Connections count)
                    // =========================================

                    item {
                        LinkedMetricCard(
                            linkedCount = uiState.syncedCount,
                            onLinkedClick = onLinkedClick,
                            modifier = Modifier.padding(horizontal = 20.dp)
                        )
                    }

                    // =========================================
                    // Sleek Divider Line
                    // =========================================

                    item {
                        HorizontalDivider(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 20.dp),
                            thickness = 1.dp,
                            color = Color(0xFFF1F5F9)
                        )
                    }

                    // =========================================
                    // Content Category Navigation Tabs
                    // =========================================

                    item {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 20.dp)
                        ) {
                            ProfileContentTabs(
                                selectedContentType = uiState.selectedContentType,
                                onContentTypeSelected = viewModel::onContentTypeSelected
                            )
                        }
                    }

                    // =========================================
                    // Empty Post State or Selected Profile Content
                    // =========================================

                    item {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 20.dp)
                        ) {
                            if (hasNoContent) {
                                ProfileEmptyContent(
                                    onCreatePostClick = onCreatePostClick
                                )
                            } else {
                                ProfileContent(
                                    selectedContentType = uiState.selectedContentType,
                                    posts = uiState.posts,
                                    images = uiState.images,
                                    videos = uiState.videos,
                                    vlogs = uiState.vlogs,
                                    onContentClick = { item ->
                                        /* Navigate to details */
                                    }
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

// =========================================================
// Premium "Linked" Card for User Connections
// =========================================================

@Composable
private fun LinkedMetricCard(
    linkedCount: Int,
    onLinkedClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .border(
                width = 1.dp,
                color = Color(0xFFE2E8F0),
                shape = RoundedCornerShape(16.dp)
            )
            .clickable { onLinkedClick() },
        color = Color(0xFFFAFAFA),
        tonalElevation = 0.dp
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .background(Color(0xFFE0F7FA), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Outlined.PeopleOutline,
                        contentDescription = "Linked",
                        tint = DarkAquaPrimary,
                        modifier = Modifier.size(20.dp)
                    )
                }

                Spacer(modifier = Modifier.width(14.dp))

                Column {
                    Text(
                        text = "Linked",
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF0F172A)
                    )

                    Text(
                        text = "Connections in your network",
                        fontSize = 12.sp,
                        color = Color(0xFF64748B)
                    )
                }
            }

            // Connection Count Badge
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(20.dp))
                    .background(Color(0xFFE0F7FA))
                    .padding(horizontal = 14.dp, vertical = 6.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "$linkedCount",
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    color = DarkAquaPrimary
                )
            }
        }
    }
}

// =========================================================
// Dark Aqua Empty Content State
// =========================================================

@Composable
private fun ProfileEmptyContent(
    onCreatePostClick: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 28.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        // Hero Graphic with Clickable Add Icon
        Box(
            modifier = Modifier.size(140.dp),
            contentAlignment = Alignment.Center
        ) {
            // Soft Light Aqua Backing Circle
            Box(
                modifier = Modifier
                    .size(120.dp)
                    .background(Color(0xFFEBF8FA), CircleShape)
            )

            // Star Sparkle Left Accent
            Icon(
                imageVector = Icons.Outlined.Star,
                contentDescription = null,
                tint = DarkAquaSecondary,
                modifier = Modifier
                    .size(16.dp)
                    .align(Alignment.TopStart)
                    .padding(start = 8.dp, top = 16.dp)
            )

            // AutoAwesome Right Accent
            Icon(
                imageVector = Icons.Outlined.AutoAwesome,
                contentDescription = null,
                tint = DarkAquaSecondary,
                modifier = Modifier
                    .size(16.dp)
                    .align(Alignment.CenterEnd)
            )

            // Front Illustration Card
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = Color.White,
                shadowElevation = 6.dp,
                border = BorderStroke(1.dp, Color(0xFFE2E8F0)),
                modifier = Modifier.size(80.dp)
            ) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier.fillMaxSize()
                ) {
                    Icon(
                        imageVector = Icons.Outlined.DynamicFeed,
                        contentDescription = null,
                        tint = DarkAquaPrimary,
                        modifier = Modifier.size(36.dp)
                    )
                }
            }



                    Box(
                        modifier = Modifier
                            .size(38.dp)
                            .align(Alignment.BottomEnd)
                            .padding(end = 6.dp, bottom = 6.dp)
                            .clip(CircleShape)
                            .background(DarkAquaGradient)
                            .border(2.5.dp, Color.White, CircleShape)
                            .clickable(
                                interactionSource = remember { MutableInteractionSource() },
                                indication = ripple(bounded = true, radius = 20.dp, color = Color.White)
                            ) { onCreatePostClick() },
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Add,
                            contentDescription = "Create Post",
                            tint = Color.White,
                            modifier = Modifier.size(20.dp)
                        )
                    }
        }

        Spacer(modifier = Modifier.height(20.dp))

        // Headline Text
        Text(
            text = "No posts shared yet",
            style = MaterialTheme.typography.titleMedium.copy(
                fontWeight = FontWeight.Bold,
                letterSpacing = (-0.3).sp
            ),
            color = Color(0xFF0F172A),
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(6.dp))

        // Body Text
        Text(
            text = "Tap the plus icon above to post your first update.",
            style = MaterialTheme.typography.bodyMedium,
            color = Color(0xFF64748B),
            textAlign = TextAlign.Center,
            lineHeight = 20.sp,
            modifier = Modifier.padding(horizontal = 24.dp)
        )
    }
}