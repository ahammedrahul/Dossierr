package com.example.dossierr.features.primary.portfolio.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.EmojiEvents
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

/**
 * Displays only the user's current portfolio strength level.
 *
 * The detailed score and score distribution should NOT
 * be shown directly on the Portfolio screen.
 *
 * Clicking this icon will later open the
 * Portfolio Strength Details screen.
 */
@Composable
fun PortfolioScoreCard(
    score: Int,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {

    val normalizedScore = score.coerceIn(
        minimumValue = 0,
        maximumValue = 100
    )

    val level = getPortfolioLevel(
        score = normalizedScore
    )

    Box(
        modifier = modifier
            .size(48.dp)
            .clip(CircleShape)
            .background(level.backgroundColor)
            .clickable(
                onClick = onClick
            ),
        contentAlignment = Alignment.Center
    ) {

        Icon(
            imageVector = Icons.Outlined.EmojiEvents,
            contentDescription = "View portfolio strength details",
            modifier = Modifier.size(25.dp),
            tint = level.iconColor
        )
    }
}

// =====================================================
// Portfolio Level UI
// =====================================================

private data class PortfolioLevelUi(
    val backgroundColor: Color,
    val iconColor: Color
)

/**
 * Temporary UI mapping.
 *
 * IMPORTANT:
 *
 * The score itself must eventually come from the
 * dedicated portfolio scoring system.
 *
 * This function only decides which icon appearance
 * corresponds to the calculated score.
 */
private fun getPortfolioLevel(
    score: Int
): PortfolioLevelUi {

    return when {

        score >= 80 -> {

            // Gold

            PortfolioLevelUi(
                backgroundColor = Color(0xFFFFF4CC),
                iconColor = Color(0xFFB8860B)
            )
        }

        score >= 50 -> {

            // Silver

            PortfolioLevelUi(
                backgroundColor = Color(0xFFF0F1F2),
                iconColor = Color(0xFF707070)
            )
        }

        else -> {

            // Bronze

            PortfolioLevelUi(
                backgroundColor = Color(0xFFF5E5DC),
                iconColor = Color(0xFF9A5A35)
            )
        }
    }
}