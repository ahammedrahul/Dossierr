
package com.example.dossierr.features.splash.intro.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.material3.MaterialTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

private val DarkAquaGradient = Brush.horizontalGradient(
    colors = listOf(
        Color(0xFF0083B0),
        Color(0xFF0083B0),
        Color(0xFF0083B0)
    )
)

@Composable
fun IntroBottomControls(
    modifier: Modifier = Modifier,
    isLastPage: Boolean,
    onSkip: () -> Unit,
    onNext: () -> Unit,
    onGetStarted: () -> Unit,
    nextEnabled: Boolean = true
) {

    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {

        if (!isLastPage) {

            TextButton(
                onClick = onSkip
            ) {
                Text(
                    text = "Skip",
                    color = MaterialTheme.colorScheme.primary
                )
            }

            GradientButton(
                text = "Next",
                onClick = onNext,
                enabled = nextEnabled
            )

        } else {

            GradientButton(
                text = "Get Started",
                onClick = onGetStarted,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

@Composable
private fun GradientButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true
) {

    val gradient = if (enabled) {
        DarkAquaGradient
    } else {
        Brush.horizontalGradient(
            colors = listOf(
                Color(0xFFB0BEC5),
                Color(0xFF90A4AE)
            )
        )
    }

    Box(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .background(gradient)
            .clickable(
                enabled = enabled,
                onClick = onClick
            )
            .padding(
                horizontal = 28.dp,
                vertical = 14.dp
            ),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text,
            color = Color.White,
            fontWeight = FontWeight.SemiBold
        )
    }
}

