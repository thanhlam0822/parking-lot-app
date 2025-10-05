package com.example.parkinglot.core.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import com.example.parkinglot.feature.login.ui.LoginScreen
import com.example.parkinglot.layout.MainScreen


@Composable
fun AppNavHost(navController: NavHostController) {
    NavHost(navController = navController, startDestination = NavRoutes.Login.route) {
        composable(NavRoutes.Login.route) { LoginScreen(navController) }
        composable(NavRoutes.Main.route) {
            MainScreen()
        }
    }
}