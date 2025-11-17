package com.example.parkinglot.feature.ticket.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.example.parkinglot.feature.ticket.view_model.BookingTicketViewModel

@Composable
fun BookingTicketScreen(navController: NavController) {
    val viewModel: BookingTicketViewModel = viewModel()
    val currentTab by viewModel.currentTab.collectAsState()
    val bookingTickets by viewModel.bookingTickets.collectAsState()

    LaunchedEffect(Unit) {
        viewModel.setTab(1)
    }

    Column(modifier = Modifier
        .fillMaxSize()
        .padding(8.dp)) {
        TabRow(selectedTabIndex = currentTab - 1) {
            listOf("Active", "Hoàn thành", "Đã huỷ").forEachIndexed { index, title ->
                Tab(
                    selected = currentTab == index + 1,
                    onClick = { viewModel.setTab(index + 1) },
                    text = { Text(title) }
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        LazyColumn(
            verticalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.fillMaxSize()
        ) {
            items(bookingTickets) { booking ->
                BookingTicketCard(booking, navController)
            }
        }
    }
}
