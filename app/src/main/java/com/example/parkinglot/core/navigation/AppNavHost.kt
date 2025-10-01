package com.example.parkinglot.core.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import com.example.parkinglot.feature.home.ui.HomeScreen
import com.example.parkinglot.feature.login.ui.LoginScreen


@Composable
fun AppNavHost(navController: NavHostController) {
    NavHost(navController = navController, startDestination = NavRoutes.Login.route) {
        composable(NavRoutes.Login.route) { LoginScreen(navController) }
        composable(NavRoutes.Home.route) { HomeScreen() }
    }
}