package com.example.dossierr.core.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Work
import androidx.compose.material.icons.outlined.AccountCircle
import androidx.compose.material.icons.outlined.Explore
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.WorkOutline
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import com.example.dossierr.app.navigation.Routes

// =====================================================
// Bottom Bar Item
// =====================================================

private data class BottomBarItem(
    val route: String,
    val contentDescription: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
)

// =====================================================
// Bottom Navigation Items
// =====================================================

private val bottomBarItems = listOf(

    BottomBarItem(
        route = Routes.HOME,
        contentDescription = "Home",
        selectedIcon = Icons.Filled.Home,
        unselectedIcon = Icons.Outlined.Home
    ),

    BottomBarItem(
        route = Routes.DISCOVER,
        contentDescription = "Discover",
        selectedIcon = Icons.Filled.Explore,
        unselectedIcon = Icons.Outlined.Explore
    ),

    BottomBarItem(
        route = Routes.PORTFOLIO,
        contentDescription = "Portfolio",
        selectedIcon = Icons.Filled.Work,
        unselectedIcon = Icons.Outlined.WorkOutline
    ),

    BottomBarItem(
        route = Routes.PROFILE,
        contentDescription = "Profile",
        selectedIcon = Icons.Filled.AccountCircle,
        unselectedIcon = Icons.Outlined.AccountCircle
    )
)

// =====================================================
// App Bottom Bar
// =====================================================

@Composable
fun AppBottomBar(
    currentRoute: String?,
    onNavigate: (String) -> Unit,
    modifier: Modifier = Modifier
) {

    val aquaDarkGradient = Brush.horizontalGradient(
        colors = listOf(
            Color(0xFF00E5FF),
            Color(0xFF002D3A)
        )
    )

    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(Color.White)
    ) {

        // =================================================
        // Top Gradient Line
        // =================================================

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(2.dp)
                .background(aquaDarkGradient)
        )

        // =================================================
        // Navigation Bar
        // =================================================

        NavigationBar(
            modifier = Modifier
                .fillMaxWidth()
                .height(58.dp),
            containerColor = Color.White,
            tonalElevation = 0.dp
        ) {

            bottomBarItems.forEach { item ->

                val isSelected =
                    currentRoute == item.route

                NavigationBarItem(

                    selected = isSelected,

                    onClick = {

                        if (!isSelected) {
                            onNavigate(item.route)
                        }
                    },

                    icon = {

                        // =================================
                        // Selected Icon
                        // =================================

                        if (isSelected) {

                            Box(
                                modifier = Modifier
                                    .size(
                                        width = 52.dp,
                                        height = 36.dp
                                    )
                                    .clip(
                                        RoundedCornerShape(14.dp)
                                    )
                                    .background(
                                        brush = Brush.horizontalGradient(
                                            colors = listOf(
                                                Color(0xFF00E5FF)
                                                    .copy(alpha = 0.18f),

                                                Color(0xFF002D3A)
                                                    .copy(alpha = 0.10f)
                                            )
                                        )
                                    ),
                                contentAlignment = Alignment.Center
                            ) {

                                Icon(
                                    imageVector = item.selectedIcon,
                                    contentDescription =
                                        item.contentDescription,
                                    modifier = Modifier.size(26.dp),
                                    tint = Color(0xFF002D3A)
                                )
                            }

                        } else {

                            // =================================
                            // Unselected Icon
                            // =================================

                            Box(
                                modifier = Modifier
                                    .size(
                                        width = 52.dp,
                                        height = 36.dp
                                    ),
                                contentAlignment = Alignment.Center
                            ) {

                                Icon(
                                    imageVector = item.unselectedIcon,
                                    contentDescription =
                                        item.contentDescription,
                                    modifier = Modifier.size(26.dp),
                                    tint = Color.Black.copy(
                                        alpha = 0.55f
                                    )
                                )
                            }
                        }
                    },

                    // No icon name / label
                    label = null,

                    colors = NavigationBarItemDefaults.colors(

                        // We handle icon colors manually.
                        selectedIconColor = Color.Transparent,

                        // Only custom shade is shown.
                        indicatorColor = Color.Transparent,

                        unselectedIconColor = Color.Transparent
                    )
                )
            }
        }
    }
}