package com.example.parkinglot.layout

import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.parkinglot.components.BottomNavBar
import com.example.parkinglot.core.navigation.NavRoutes
import com.example.parkinglot.feature.home.ui.HomeScreen
import com.example.parkinglot.feature.home.ui.PaymentWebViewScreen
import com.example.parkinglot.feature.ticket.ui.BookingTicketScreen

@Composable
fun MainScreen() {
    val innerNavController = rememberNavController()

    val items = listOf(
        NavRoutes.Home,
        NavRoutes.BookingTicket
    )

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
            composable(NavRoutes.Home.route) { HomeScreen(innerNavController) }
            composable(NavRoutes.BookingTicket.route) { BookingTicketScreen() }
            composable(
                "webview?url={url}",
                arguments = listOf(navArgument("url") { type = NavType.StringType })
            ) { backStackEntry ->
                val url = backStackEntry.arguments?.getString("url")!!
                PaymentWebViewScreen(url, innerNavController)
            }
//            composable(NavRoutes.Settings.route) { SettingsScreen() }
        }
    }
}