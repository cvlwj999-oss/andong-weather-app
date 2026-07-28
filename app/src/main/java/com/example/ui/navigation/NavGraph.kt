package com.example.ui.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import com.example.ui.screens.*

@Composable
fun AppNavGraph(navController: NavHostController) {
    NavHost(navController = navController, startDestination = "main") {
        composable("main") { MainScreen(navController) }
        composable("locations") { LocationManageScreen(navController) }
        composable("add_location") { LocationAddScreen(navController) }
        composable("history") { NotificationHistoryScreen(navController) }
        composable("settings") { SettingsScreen(navController) }
        composable("hourly/{locationId}") { backStackEntry ->
            val locId = backStackEntry.arguments?.getString("locationId")?.toLongOrNull() ?: 0L
            HourlyForecastScreen(navController, locId)
        }
    }
}
