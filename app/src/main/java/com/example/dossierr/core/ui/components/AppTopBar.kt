
package com.example.dossierr.core.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Menu
import androidx.compose.material.icons.outlined.NotificationsNone
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AppTopBar(
    showProfileMenu: Boolean = false,
    onSearchClick: () -> Unit = {},
    onNotificationsClick: () -> Unit = {},
    onProfileMenuClick: () -> Unit = {},
    modifier: Modifier = Modifier
) {

    val aquaDarkGradient = Brush.horizontalGradient(
        colors = listOf(
            Color(0xFF00E5FF),
            Color(0xFF002D3A)
        )
    )

    // Moves all top-bar content slightly toward the bottom.
    val contentVerticalOffset = 5.dp

    Column(
        modifier = modifier.fillMaxWidth()
    ) {

        TopAppBar(
            modifier = Modifier.fillMaxWidth(),

            title = {
                Text(
                    text = "Dossierr",
                    modifier = Modifier.offset(
                        y = contentVerticalOffset
                    ),
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    fontStyle = FontStyle.Italic
                )
            },

            actions = {

                if (showProfileMenu) {

                    IconButton(
                        onClick = onProfileMenuClick,
                        modifier = Modifier.offset(
                            y = contentVerticalOffset
                        )
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Menu,
                            contentDescription = "Open profile menu"
                        )
                    }

                } else {

                    IconButton(
                        onClick = onSearchClick,
                        modifier = Modifier.offset(
                            y = contentVerticalOffset
                        )
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Search,
                            contentDescription = "Search"
                        )
                    }

                    IconButton(
                        onClick = onNotificationsClick,
                        modifier = Modifier.offset(
                            y = contentVerticalOffset
                        )
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.NotificationsNone,
                            contentDescription = "Notifications"
                        )
                    }
                }
            },

            windowInsets = WindowInsets(
                top = 0.dp,
                bottom = 0.dp
            ),

            colors = TopAppBarDefaults.topAppBarColors(
                containerColor = Color.White,
                titleContentColor = Color.Black,
                actionIconContentColor = Color.Black
            )
        )

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(2.dp)
                .background(
                    brush = aquaDarkGradient
                )
        )
    }
}

