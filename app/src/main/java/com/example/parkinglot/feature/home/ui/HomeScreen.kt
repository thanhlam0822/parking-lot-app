package com.example.parkinglot.feature.home.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.parkinglot.dto.parking_lot.ParkingLotDto
import com.example.parkinglot.feature.home.ui.view_model.HomeViewModel

@Composable
fun HomeScreen() {
    val context = LocalContext.current
    val apiKey = "Cs8R7rulVprLdlXEsfWl"
    val styleUrl = "https://api.maptiler.com/maps/streets-v2/style.json?key=$apiKey"

    val viewModel: HomeViewModel = viewModel(
        factory = viewModelFactory {
            initializer { HomeViewModel(context.applicationContext) }
        }
    )
    var selectedParkingLot by remember { mutableStateOf<ParkingLotDto?>(null) }
    val userLocation by viewModel.location.collectAsState()
    val parkingLots by viewModel.parkingLots.collectAsState()

    LaunchedEffect(Unit) {
        viewModel.fetchCurrentLocation()
        viewModel.getNearestParkingLots(21.0278, 105.8342)
    }

    MapComposable(
        styleUrl = styleUrl,
        userLocation = userLocation,
        parkingLots = parkingLots,
        onMarkerClick = { parkingLot -> selectedParkingLot = parkingLot }
    )

    if (selectedParkingLot != null) {
        ParkingLotDetailDialog(
            lot = selectedParkingLot!!,
            onDismiss = { selectedParkingLot = null },
            onBookClick = { selectedParkingLot = null },
            onNavigateClick = { selectedParkingLot = null }
        )
    }
}

