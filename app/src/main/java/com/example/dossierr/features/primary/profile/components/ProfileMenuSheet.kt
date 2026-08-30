package com.example.dossierr.features.primary.profile.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.ChevronRight
import androidx.compose.material.icons.outlined.Logout
import androidx.compose.material.icons.outlined.PersonOutline
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.ListItem
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.clickable
import androidx.compose.foundation.shape.RoundedCornerShape

import androidx.compose.material.icons.automirrored.outlined.Logout
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileMenuSheet(
    onDismiss: () -> Unit,
    onProfileDetailsClick: () -> Unit,
    onLogoutClick: () -> Unit
) {

    val sheetState =
        rememberModalBottomSheetState(
            skipPartiallyExpanded = true
        )

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = Color.White
    ) {

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(
                    bottom = 24.dp
                ),
            verticalArrangement =
                Arrangement.spacedBy(4.dp)
        ) {

            // =================================================
            // Title
            // =================================================

            Text(
                text = "Profile",
                modifier = Modifier.padding(
                    horizontal = 24.dp,
                    vertical = 16.dp
                ),
                color = Color.Black,
                fontWeight = FontWeight.Bold,
                style = MaterialTheme.typography.headlineSmall
            )

            Spacer(
                modifier = Modifier.height(4.dp)
            )

            // =================================================
            // Profile Details
            // =================================================

            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .clickable(onClick = onProfileDetailsClick),
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(
                    containerColor = Color.White
                ),
                elevation = CardDefaults.cardElevation(
                    defaultElevation = 3.dp
                )
            ) {

                ListItem(

                    headlineContent = {

                        Text(
                            text = "Profile details",
                            color = Color.Black,
                            fontWeight = FontWeight.Bold
                        )
                    },

                    supportingContent = {

                        Text(
                            text = "View your account information",
                            color = Color.Gray
                        )
                    },

                    leadingContent = {

                        Icon(
                            imageVector = Icons.Outlined.PersonOutline,
                            contentDescription = null,
                            tint = Color.Unspecified,
                            modifier = Modifier.drawWithCache {

                                onDrawWithContent {

                                    drawContent()

                                    drawRect(
                                        brush = AquaGradient,
                                        blendMode = BlendMode.SrcAtop
                                    )
                                }
                            }
                        )
                    },

                    trailingContent = {

                        Icon(
                            imageVector = Icons.Outlined.ChevronRight,
                            contentDescription = null,
                            tint = Color(0xFF0097A7)
                        )
                    },

                    colors = ListItemDefaults.colors(
                        containerColor = Color.White
                    )
                )
            }





            // =================================================
            // Logout
            // =================================================


            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .clickable {
                        onLogoutClick()
                    },
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(
                    containerColor = Color.White
                ),
                elevation = CardDefaults.cardElevation(
                    defaultElevation = 3.dp
                )
            ) {

                ListItem(

                    headlineContent = {

                        Text(
                            text = "Log out",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFFD32F2F)
                        )
                    },

                    supportingContent = {

                        Text(
                            text = "Sign out of your Dossierr account",
                            color = Color.Gray
                        )
                    },

                    leadingContent = {

                        Icon(
                            imageVector = Icons.AutoMirrored.Outlined.Logout,
                            contentDescription = null,
                            tint = Color(0xFFD32F2F)
                        )
                    },

                    colors = ListItemDefaults.colors(
                        containerColor = Color.White
                    )
                )
            }
        }
    }
}

// =====================================================
// Menu Click Modifier
// =====================================================

private fun Modifier.profileMenuClickable(
    onClick: () -> Unit
): Modifier {

    return this.clickable(
        onClick = onClick
    )
}

private val AquaGradient = Brush.linearGradient(
    colors = listOf(
        Color(0xFF00E5FF),
        Color(0xFF00B8D4),
        Color(0xFF0097A7)
    )
)