package com.example.dossierr.features.primary.profile.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.GenericShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.LocationOn
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.dossierr.core.ui.components.BuiltInProfileAvatar
import com.example.dossierr.core.ui.components.profileAvatarFor
import com.example.dossierr.domain.model.Profession

private val CurvedCoverShape = GenericShape { size, _ ->
    val w = size.width
    val h = size.height

    moveTo(0f, 0f)
    lineTo(w, 0f)
    lineTo(w, h * 0.75f)

    // Right side curve into center arch
    cubicTo(
        w * 0.78f, h * 0.98f,
        w * 0.65f, h * 0.58f,
        w * 0.50f, h * 0.58f
    )

    // Left side curve out of center arch
    cubicTo(
        w * 0.35f, h * 0.58f,
        w * 0.22f, h * 0.98f,
        0f, h * 0.75f
    )

    close()
}

@Composable
fun ProfileHeader(
    fullName: String,
    username: String,
    headline: String,
    profession: Profession?,
    profileImageUrl: String?,
    location: String? = null,
    bio: String? = null,
    coverImageUrl: String? = null,
    onAvatarClick: () -> Unit,
    onSettingsClick: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        // -----------------------------------------------------------------
        // Cover Image & Centered Avatar Stack with Wave Banner
        // -----------------------------------------------------------------
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(205.dp)
        ) {
            // Curved Wave Cover Banner
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(180.dp)
                    .clip(CurvedCoverShape)
                    .background(
                        Brush.linearGradient(
                            colors = listOf(
                                Color(0xFF99E6EC),
                                Color(0xFF38C6D0),
                                Color(0xFF0E8FA3)
                            ),
                            start = androidx.compose.ui.geometry.Offset.Zero,
                            end = androidx.compose.ui.geometry.Offset.Infinite
                        )
                    )
            ) {
                if (!coverImageUrl.isNullOrBlank()) {
                    AsyncImage(
                        model = coverImageUrl,
                        contentDescription = "Cover Image",
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Crop
                    )
                }

                // Top-Right Hamburger Menu Button on Banner
                Surface(
                    shape = CircleShape,
                    color = Color.White.copy(alpha = 0.85f),
                    shadowElevation = 2.dp,
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(top = 10.dp, end = 12.dp)
                        .size(38.dp)
                        .clickable { onSettingsClick() }
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Default.Menu,
                            contentDescription = "Menu",
                            tint = Color(0xFF1E293B),
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }

            // Centered Profile Avatar
            Box(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .size(120.dp),
                contentAlignment = Alignment.Center
            ) {
                Box(
                    modifier = Modifier
                        .size(120.dp)
                        .border(3.dp, Color(0xFF00B4D8), CircleShape)
                        .background(Color.White, CircleShape)
                        .padding(4.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .clip(CircleShape)
                            .clickable(onClick = onAvatarClick),
                        contentAlignment = Alignment.Center
                    ) {
                        val builtInAvatar = profileAvatarFor(profileImageUrl)
                        if (builtInAvatar != null) {
                            BuiltInProfileAvatar(option = builtInAvatar, size = 108.dp)
                        } else if (profileImageUrl.isNullOrBlank()) {
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .background(Color(0xFFE2D8C9)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.Person,
                                    contentDescription = "Profile photo",
                                    modifier = Modifier.size(52.dp),
                                    tint = Color(0xFF64748B)
                                )
                            }
                        } else {
                            AsyncImage(
                                model = profileImageUrl,
                                contentDescription = "Profile photo",
                                modifier = Modifier.fillMaxSize(),
                                contentScale = ContentScale.Crop
                            )
                        }
                    }
                }

                // Bottom-Left Pencil Edit Badge
                Surface(
                    shape = CircleShape,
                    color = Color.White,
                    shadowElevation = 4.dp,
                    border = BorderStroke(1.dp, Color(0xFFE2E8F0)),
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .size(32.dp)
                        .clickable(onClick = onAvatarClick)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Outlined.Edit,
                            contentDescription = "Edit Profile Avatar",
                            tint = Color(0xFF0083B0),
                            modifier = Modifier.size(15.dp)
                        )
                    }
                }
            }
        }

        // -----------------------------------------------------------------
        // Identity Section (Name + Verified Badge)
        // -----------------------------------------------------------------
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            // Full Name + Verified Checkmark Badge
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {
                Text(
                    text = fullName,
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface,
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.width(6.dp))

                Icon(
                    imageVector = Icons.Default.Verified,
                    contentDescription = "Verified",
                    tint = Color(0xFF00B4D8),
                    modifier = Modifier.size(20.dp)
                )
            }
        }
    }
}
