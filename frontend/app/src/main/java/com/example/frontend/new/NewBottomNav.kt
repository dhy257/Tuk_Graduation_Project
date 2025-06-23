package com.example.frontend.new

import androidx.compose.foundation.layout.Column
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import androidx.navigation.compose.currentBackStackEntryAsState
import com.example.frontend.Routes

@Composable
fun NewBottomNav(navController: NavController) {
    val items = listOf(
        NavItem("홈", Routes.NewMainScreen, Icons.Default.Home),
        NavItem("냉장고", Routes.NewFridgeScreen, Icons.Default.List),
        NavItem("추가", Routes.NewIngredientScreen, Icons.Default.AddCircle),
        NavItem("추천", Routes.NewRecommendScreen, Icons.Default.Star),
        NavItem("설정", Routes.NewSettingScreen, Icons.Default.Settings)
    )

    Column {
        Divider(color = Color(0xFFE0E0E0), thickness = 1.dp) // 💡 회색 경계선 추가

        NavigationBar(
            containerColor = Color.White // 전체 배경 하얗게
        ) {
            val navBackStackEntry by navController.currentBackStackEntryAsState()
            val currentRoute = navBackStackEntry?.destination?.route

            items.forEach { item ->
                val isSelected = currentRoute == item.route
                NavigationBarItem(
                    selected = isSelected,
                    onClick = {
                        if (!isSelected) {
                            navController.navigate(item.route) {
                                popUpTo(navController.graph.startDestinationId) { saveState = true }
                                launchSingleTop = true
                                restoreState = true
                            }
                        }
                    },
                    icon = {
                        Icon(
                            imageVector = item.icon,
                            contentDescription = item.label,
                            tint = if (isSelected) Color(0xFF63B4F6) else Color.Gray
                        )
                    },
                    label = {
                        Text(
                            text = item.label,
                            color = if (isSelected) Color(0xFF63B4F6) else Color.Gray
                        )
                    },
                    colors = NavigationBarItemDefaults.colors(
                        indicatorColor = Color.Transparent // 배경 강조 제거
                    )
                )
            }
        }
    }
}

data class NavItem(val label: String, val route: String, val icon: ImageVector)