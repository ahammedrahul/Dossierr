
package com.example.dossierr.features.splash.intro.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

@Composable
fun IntroPagerIndicator(
    pageCount: Int,
    currentPage: Int
) {

    Row(
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {

        repeat(pageCount) { index ->

            val width by animateDpAsState(
                targetValue = if (index == currentPage) {
                    28.dp
                } else {
                    10.dp
                },
                label = "IndicatorWidth"
            )

            val color by animateColorAsState(
                targetValue = if (index == currentPage) {
                    // Active indicator - dark aqua
                    Color(0xFF00695C)
                } else {
                    // Inactive indicator - light aqua gray
                    Color(0xFFB2DFDB)
                },
                label = "IndicatorColor"
            )

            Box(
                modifier = Modifier
                    .width(width)
                    .height(10.dp)
                    .clip(
                        if (index == currentPage) {
                            RoundedCornerShape(50)
                        } else {
                            CircleShape
                        }
                    )
                    .background(color)
            )
        }
    }
}

