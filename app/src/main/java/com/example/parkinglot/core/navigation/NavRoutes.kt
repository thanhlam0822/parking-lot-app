package com.example.parkinglot.core.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ConfirmationNumber
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.ui.graphics.vector.ImageVector

sealed class NavRoutes(val route: String, val label: String, val icon: ImageVector?) {
    object Login : NavRoutes("login", "Login", Icons.Default.Person)
    object Home : NavRoutes("home", "Home", Icons.Default.Home)
    object Main : NavRoutes("main", "Main", Icons.Default.Home)
    object BookingTicket :
        NavRoutes("booking_ticket", "Booking Ticket", Icons.Default.ConfirmationNumber)

    object TicketDetail :
        NavRoutes("ticket_detail", "Ticket Detail", null);
}