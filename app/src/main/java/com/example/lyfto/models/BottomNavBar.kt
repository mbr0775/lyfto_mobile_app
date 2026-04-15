// File: app/src/main/java/com/example/lyfto/navigation/BottomNavBar.kt

package com.example.lyfto.navigation

import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.outlined.AccountCircle
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.StarBorder
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import androidx.navigation.compose.currentBackStackEntryAsState

// ── Bottom Nav Items ───────────────────────────────────────────────────────────

sealed class BottomNavItem(
    val route: String,
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
) {
    object Home : BottomNavItem(
        route = Routes.HOME,
        label = "Home",
        selectedIcon = Icons.Filled.Home,
        unselectedIcon = Icons.Outlined.Home
    )

    object Diet : BottomNavItem(
        route = Routes.DIET,
        label = "Diet",
        selectedIcon = Icons.Filled.Star,
        unselectedIcon = Icons.Outlined.StarBorder
    )

    object Addiction : BottomNavItem(
        route = Routes.ADDICTION,
        label = "Track",
        selectedIcon = Icons.Filled.Favorite,
        unselectedIcon = Icons.Outlined.FavoriteBorder
    )

    object Health : BottomNavItem(
        route = Routes.HEALTH,
        label = "Health",
        selectedIcon = Icons.Filled.AccountCircle,
        unselectedIcon = Icons.Outlined.AccountCircle
    )

    object Profile : BottomNavItem(
        route = Routes.PROFILE,
        label = "Profile",
        selectedIcon = Icons.Filled.AccountCircle,
        unselectedIcon = Icons.Outlined.AccountCircle
    )
}

val bottomNavItems = listOf(
    BottomNavItem.Home,
    BottomNavItem.Diet,
    BottomNavItem.Addiction,
    BottomNavItem.Health,
    BottomNavItem.Profile
)

// ── BottomNavBar UI Component ──────────────────────────────────────────────────
@Composable
fun BottomNavBar(navController: NavController) {
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route

    NavigationBar(
        containerColor = Color(0xFF1A1A2E),
        tonalElevation = 0.dp
    ) {
        bottomNavItems.forEach { item ->
            val isSelected = currentRoute == item.route

            NavigationBarItem(
                selected = isSelected,
                onClick = {
                    // Don't re-navigate if already on this tab
                    if (currentRoute == item.route) return@NavigationBarItem

                    navController.navigate(item.route) {
                        // KEY FIX: pop back to the graph's start destination (Home)
                        // inclusive = false → Home stays in the stack and is reachable
                        // saveState = true  → preserves each tab's own scroll/state
                        popUpTo(navController.graph.startDestinationId) {
                            saveState = true
                            inclusive = false   // ← was missing; keeps Home in the stack
                        }
                        launchSingleTop = true  // avoid duplicate destinations
                        restoreState    = true  // restore each tab's saved state
                    }
                },
                icon = {
                    Icon(
                        imageVector    = if (isSelected) item.selectedIcon else item.unselectedIcon,
                        contentDescription = item.label,
                        modifier       = Modifier.size(24.dp)
                    )
                },
                label = {
                    Text(
                        text     = item.label,
                        fontSize = 11.sp
                    )
                },
                colors = NavigationBarItemDefaults.colors(
                    selectedIconColor   = Color(0xFF7C3AED),
                    selectedTextColor   = Color(0xFF7C3AED),
                    unselectedIconColor = Color(0xFF6B7280),
                    unselectedTextColor = Color(0xFF6B7280),
                    indicatorColor      = Color(0xFF7C3AED).copy(alpha = 0.15f)
                )
            )
        }
    }
}