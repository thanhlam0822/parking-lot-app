package com.example.parkinglot.feature.home.ui

import android.content.Intent
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.core.net.toUri
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.parkinglot.dto.response.parking_lot.ParkingLotDto
import com.example.parkinglot.feature.home.ui.view_model.HomeViewModel
import com.example.parkinglot.feature.home.ui.view_model.ParkingLotDetailDialogViewModel
import org.maplibre.android.geometry.LatLng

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
    val detailDialogViewModel: ParkingLotDetailDialogViewModel = viewModel()
    var selectedParkingLot by remember { mutableStateOf<ParkingLotDto?>(null) }
    val userLocation by viewModel.location.collectAsState()
    val parkingLots by viewModel.parkingLots.collectAsState()
    val parkingLotDetail by viewModel.parkingLotDetail.collectAsState()
    val detailDialogLoading by viewModel.detailDialogLoading.collectAsState()
    val route by detailDialogViewModel.route.collectAsState()
    LaunchedEffect(Unit) {
        viewModel.fetchCurrentLocation()
    }

    LaunchedEffect(userLocation) {
        userLocation?.let {
            viewModel.getNearestParkingLots(it.latitude, it.longitude)
            detailDialogViewModel
                .startNavigation(
                    LatLng(it.latitude, it.longitude),
                    LatLng(21.044917, 105.848032)
                )
        }
    }

    MapComposable(
        styleUrl = styleUrl,
        userLocation = userLocation,
        parkingLots = parkingLots,
        onMarkerClick = { parkingLot ->
            selectedParkingLot = parkingLot
            viewModel.getParkingLotDetail(parkingLot.id!!)
        },
        route
    )

    if (selectedParkingLot != null) {
        ParkingLotDetailDialog(
            detail = parkingLotDetail,
            detailDialogLoading = detailDialogLoading,
            onDismiss = { selectedParkingLot = null },
            viewModel = detailDialogViewModel,
            userLocation = userLocation,
            closeDialog = { selectedParkingLot = null }
        )
    }

    LaunchedEffect(Unit) {
        detailDialogViewModel.openUrlEvent.collect { url ->
            try {
                selectedParkingLot = null
                val intent = Intent(Intent.ACTION_VIEW, url.toUri())
                intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                context.startActivity(intent)
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }
}

