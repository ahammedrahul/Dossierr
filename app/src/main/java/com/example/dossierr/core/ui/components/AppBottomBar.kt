package com.example.dossierr.core.ui.components

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Work
import androidx.compose.material.icons.outlined.AccountCircle
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.WorkOutline
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.dossierr.app.navigation.Routes

// =====================================================
// Bottom Bar Item
// =====================================================

private data class BottomBarItem(
    val route: String?,
    val title: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
)

// =====================================================
// Bottom Navigation Items
// =====================================================

private val bottomBarItems = listOf(
    BottomBarItem(
        route = Routes.HOME,
        title = "Home",
        selectedIcon = Icons.Filled.Home,
        unselectedIcon = Icons.Outlined.Home
    ),
    BottomBarItem(
        route = null,
        title = "Search",
        selectedIcon = Icons.Filled.Search,
        unselectedIcon = Icons.Outlined.Search
    ),
    BottomBarItem(
        route = Routes.PORTFOLIO,
        title = "Portfolio",
        selectedIcon = Icons.Filled.Work,
        unselectedIcon = Icons.Outlined.WorkOutline
    ),
    BottomBarItem(
        route = Routes.PROFILE,
        title = "Profile",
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
    onSearchClick: () -> Unit = {},
    profileAvatarUrl: String? = null,
    modifier: Modifier = Modifier
) {
    val activeColor = MaterialTheme.colorScheme.primary
    val inactiveColor = MaterialTheme.colorScheme.onSurfaceVariant
    val indicatorColor = MaterialTheme.colorScheme.secondaryContainer

    NavigationBar(
        modifier = modifier.fillMaxWidth().shadow(4.dp),
        containerColor = MaterialTheme.colorScheme.surface,
        tonalElevation = 0.dp
    ) {
        bottomBarItems.forEach { item ->
            val isSelected = item.route != null && currentRoute == item.route

            NavigationBarItem(
                selected = isSelected,
                onClick = {
                    if (item.route == null) {
                        onSearchClick()
                    } else if (!isSelected) {
                        onNavigate(item.route)
                    }
                },
                icon = {
                    val avatar = if (item.route == Routes.PROFILE) profileAvatarFor(profileAvatarUrl) else null
                    if (avatar != null) {
                        BuiltInProfileAvatar(option = avatar, size = 24.dp)
                    } else {
                        Icon(
                            imageVector = if (isSelected) item.selectedIcon else item.unselectedIcon,
                            contentDescription = item.title,
                            modifier = Modifier.size(24.dp)
                        )
                    }
                },
                label = {
                    Text(
                        text = item.title,
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
                    )
                },
                alwaysShowLabel = false,
                colors = NavigationBarItemDefaults.colors(
                    selectedIconColor = activeColor,
                    selectedTextColor = activeColor,
                    indicatorColor = indicatorColor,
                    unselectedIconColor = inactiveColor,
                    unselectedTextColor = inactiveColor
                )
            )
        }
    }
}