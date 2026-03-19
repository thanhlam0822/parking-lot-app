package com.example.parkinglot.layout

import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Modifier
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.parkinglot.components.BottomNavBar
import com.example.parkinglot.core.navigation.NavRoutes
import com.example.parkinglot.feature.account.ui.AccountScreen
import com.example.parkinglot.feature.home.ui.HomeScreen
import com.example.parkinglot.feature.home.ui.ParkingDirectionWebView
import com.example.parkinglot.feature.ticket.ui.BookingTicketScreen

@Composable
fun MainScreen(targetTab: String?) {
    val innerNavController = rememberNavController()

    val items = listOf(
        NavRoutes.Home,
        NavRoutes.BookingTicket,
        NavRoutes.Account
    )

    LaunchedEffect(targetTab) {
        if (!targetTab.isNullOrEmpty()) {
            innerNavController.navigate(targetTab) {
                popUpTo(innerNavController.graph.startDestinationId) {
                    saveState = true
                }
                launchSingleTop = true
                restoreState = true
            }
        }
    }

    Scaffold(
        bottomBar = {
            BottomNavBar(navController = innerNavController, items = items)
        }
    ) { innerPadding ->
        NavHost(
            navController = innerNavController,
            startDestination = NavRoutes.Home.route,
            modifier = Modifier.padding(innerPadding)
        ) {
            composable(NavRoutes.Home.route) { HomeScreen() }
            composable(NavRoutes.BookingTicket.route) { BookingTicketScreen(innerNavController) }
            composable(NavRoutes.Account.route) { AccountScreen() }
            composable(
                route = "webview?url={url}",
                arguments = listOf(navArgument("url") { type = NavType.StringType })
            ) { backStackEntry ->
                val url = backStackEntry.arguments?.getString("url") ?: ""
                ParkingDirectionWebView(url)
            }
//            composable(NavRoutes.Settings.route) { SettingsScreen() }
        }
    }
}