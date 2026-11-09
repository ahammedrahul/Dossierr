package com.example.dossierr.core.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.sp

data class ProfileAvatarOption(
    val id: String,
    val emoji: String,
    val backgroundColor: Color
) {
    val storedValue: String get() = "dossierr-avatar://$id"
}

val profileAvatarOptions = listOf(
    ProfileAvatarOption("sprout", "🌱", Color(0xFFDDF3E4)),
    ProfileAvatarOption("rocket", "🚀", Color(0xFFDDEBFF)),
    ProfileAvatarOption("artist", "🎨", Color(0xFFFFE4D6)),
    ProfileAvatarOption("fox", "🦊", Color(0xFFFFE7C2)),
    ProfileAvatarOption("panda", "🐼", Color(0xFFE8E8F0)),
    ProfileAvatarOption("flower", "🌸", Color(0xFFFFE1EC)),
    ProfileAvatarOption("lion", "🦁", Color(0xFFFFF0C2))
)

fun profileAvatarFor(value: String?): ProfileAvatarOption? =
    profileAvatarOptions.firstOrNull { it.storedValue == value }

@Composable
fun BuiltInProfileAvatar(
    option: ProfileAvatarOption,
    size: Dp,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .size(size)
            .clip(CircleShape)
            .background(option.backgroundColor),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = option.emoji,
            fontSize = (size.value * 0.52f).sp,
            style = MaterialTheme.typography.bodyLarge
        )
    }
}
