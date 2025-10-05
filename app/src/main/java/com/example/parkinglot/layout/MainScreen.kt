package com.example.parkinglot.layout

import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.parkinglot.components.BottomNavBar
import com.example.parkinglot.core.navigation.NavRoutes
import com.example.parkinglot.feature.home.ui.HomeScreen
import com.example.parkinglot.feature.ticket.ui.BookingTicketScreen
import com.example.parkinglot.ui.theme.ParkingLotTheme


@Composable
@Preview(showBackground = true)
fun MainScreenPreview() {
    ParkingLotTheme {
        MainScreen()
    }
}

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
            composable(NavRoutes.Home.route) { HomeScreen() }
            composable(NavRoutes.BookingTicket.route) { BookingTicketScreen() }
//            composable(NavRoutes.Settings.route) { SettingsScreen() }
        }
    }
}