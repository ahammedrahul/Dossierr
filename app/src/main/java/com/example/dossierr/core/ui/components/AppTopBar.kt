package com.example.dossierr.core.ui.components

import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.ui.draw.shadow
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Menu
import androidx.compose.material.icons.outlined.ChatBubbleOutline
import androidx.compose.material.icons.outlined.NotificationsNone
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AppTopBar(
    showProfileMenu: Boolean = false,
    showMessagesAction: Boolean = false,
    onMessagesClick: () -> Unit = {},
    onNotificationsClick: () -> Unit = {},
    onProfileMenuClick: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    // Moves all top-bar content slightly toward the bottom.
    val contentVerticalOffset = 10.dp

    TopAppBar(
        modifier = modifier.fillMaxWidth().shadow(4.dp).height(72.dp),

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
                        contentDescription = "Open profile menu",
                        modifier = Modifier.size(28.dp)
                    )
                }
            } else {
                if (showMessagesAction) {
                    IconButton(
                        onClick = onMessagesClick,
                        modifier = Modifier.offset(y = contentVerticalOffset)
                    ) {
                        Icon(Icons.Outlined.ChatBubbleOutline, contentDescription = "Messages", modifier = Modifier.size(26.dp))
                    }
                }
                IconButton(
                    onClick = onNotificationsClick,
                    modifier = Modifier.offset(
                        y = contentVerticalOffset
                    )
                ) {
                    Icon(
                        imageVector = Icons.Outlined.NotificationsNone,
                        contentDescription = "Notifications",
                        modifier = Modifier.size(28.dp)
                    )
                }
            }
        },

        windowInsets = WindowInsets(
            top = 0.dp,
            bottom = 0.dp
        ),

        colors = TopAppBarDefaults.topAppBarColors(
            containerColor = MaterialTheme.colorScheme.surface,
            titleContentColor = MaterialTheme.colorScheme.onSurface,
            actionIconContentColor = MaterialTheme.colorScheme.onSurface
        )
    )
}