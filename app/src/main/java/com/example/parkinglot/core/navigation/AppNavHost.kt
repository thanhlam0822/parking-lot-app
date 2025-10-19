package com.example.parkinglot.core.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.example.parkinglot.feature.login.ui.LoginScreen
import com.example.parkinglot.layout.MainScreen


@Composable
fun AppNavHost(navController: NavHostController) {
    NavHost(navController = navController, startDestination = NavRoutes.Login.route) {
        composable(NavRoutes.Login.route) { LoginScreen(navController) }
        composable(
            route = NavRoutes.Main.route + "?targetTab={targetTab}",
            arguments = listOf(navArgument("targetTab") {
                nullable = true
                defaultValue = null
            })
        ) { backStackEntry ->
            val targetTab = backStackEntry.arguments?.getString("targetTab")
            MainScreen(targetTab = targetTab)
        }
    }
}