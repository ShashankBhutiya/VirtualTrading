package com.example.virtualtrading.ui.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.PieChart
import androidx.compose.material.icons.filled.Person
import androidx.compose.ui.graphics.vector.ImageVector

sealed class Screen(val route: String, val title: String, val icon: ImageVector) {
    object Home : Screen("home", "Home", Icons.Filled.Home)
    object Market : Screen("market", "Market", Icons.Filled.Star)

    object Portfolio : Screen("portfolio", "Portfolio", Icons.Filled.PieChart)
    object Profile : Screen("profile", "Profile", Icons.Filled.Person)
}
