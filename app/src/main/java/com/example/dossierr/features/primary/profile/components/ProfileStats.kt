package com.example.dossierr.features.primary.profile.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight

@Composable
fun ProfileStats(
    syncedCount: Int,
    followersCount: Int,
    followingCount: Int,
    onSyncedClick: () -> Unit = {},
    onFollowersClick: () -> Unit = {},
    onFollowingClick: () -> Unit = {},
    modifier: Modifier = Modifier
) {

    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceEvenly,
        verticalAlignment = Alignment.CenterVertically
    ) {

        ProfileStatItem(
            count = syncedCount,
            label = "Synced",
            onClick = onSyncedClick,
            modifier = Modifier.weight(1f)
        )

        ProfileStatItem(
            count = followersCount,
            label = "Followers",
            onClick = onFollowersClick,
            modifier = Modifier.weight(1f)
        )

        ProfileStatItem(
            count = followingCount,
            label = "Following",
            onClick = onFollowingClick,
            modifier = Modifier.weight(1f)
        )
    }
}

@Composable
private fun ProfileStatItem(
    count: Int,
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {

    Column(
        modifier = modifier.clickable(
            onClick = onClick
        ),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {

        Text(
            text = formatCount(count),
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold
        )

        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

private fun formatCount(
    count: Int
): String {

    return when {

        count >= 1_000_000 -> {

            String.format(
                "%.1fM",
                count / 1_000_000f
            ).replace(
                ".0M",
                "M"
            )
        }

        count >= 1_000 -> {

            String.format(
                "%.1fK",
                count / 1_000f
            ).replace(
                ".0K",
                "K"
            )
        }

        else -> {

            count.toString()
        }
    }
}