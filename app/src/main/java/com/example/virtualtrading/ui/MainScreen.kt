package com.example.virtualtrading.ui

import androidx.compose.foundation.layout.padding
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.virtualtrading.ui.navigation.Screen
import com.example.virtualtrading.ui.screens.home.HomeScreen
import com.example.virtualtrading.ui.screens.market.MarketScreen
import com.example.virtualtrading.ui.screens.portfolio.PortfolioScreen
import com.example.virtualtrading.ui.screens.profile.ProfileScreen

@Composable
fun MainScreen() {
    val navController = rememberNavController()
    val items = listOf(
        Screen.Home,
        Screen.Market,
        Screen.Portfolio,
        Screen.Profile
    )

    Scaffold(
        bottomBar = {
            NavigationBar {
                val navBackStackEntry by navController.currentBackStackEntryAsState()
                val currentDestination = navBackStackEntry?.destination
                items.forEach { screen ->
                    NavigationBarItem(
                        icon = { Icon(screen.icon, contentDescription = null) },
                        label = { Text(screen.title) },
                        selected = currentDestination?.hierarchy?.any { it.route == screen.route } == true,
                        onClick = {
                            navController.navigate(screen.route) {
                                // Pop up to the start destination of the graph to
                                // avoid building up a large stack of destinations
                                // on the back stack as users select items
                                popupTo(navController.graph.findStartDestination().id) {
                                    saveState = true
                                }
                                // Avoid multiple copies of the same destination when
                                // reselecting the same item
                                launchSingleTop = true
                                // Restore state when reselecting a previously selected item
                                restoreState = true
                            }
                        }
                    )
                }
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = Screen.Home.route,
            modifier = Modifier.padding(innerPadding)
        ) {
            composable(Screen.Home.route) { 
                HomeScreen(onNavigateToTrade = { symbol ->
                    navController.navigate("trade/$symbol") 
                }) 
            }

            composable(Screen.Market.route) { 
                MarketScreen(onStockClick = { symbol ->
                    navController.navigate("trade/$symbol")
                }) 
            }
            composable("trade/{symbol}") { 
                com.example.virtualtrading.ui.screens.trade.TradeScreen(
                    onNavigateBack = { navController.popBackStack() }
                )
            }
            composable(Screen.Portfolio.route) { PortfolioScreen() }
            composable(Screen.Profile.route) { ProfileScreen() }

        }
    }
}
