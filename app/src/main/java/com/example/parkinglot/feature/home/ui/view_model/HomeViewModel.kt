package com.example.parkinglot.feature.home.ui.view_model

import android.Manifest
import android.annotation.SuppressLint
import android.content.Context
import android.content.pm.PackageManager
import android.location.Location
import android.util.Log
import androidx.core.content.ContextCompat
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.parkinglot.api.ApiClient
import com.example.parkinglot.dto.parking_lot.ParkingLotDetailDto
import com.example.parkinglot.dto.parking_lot.ParkingLotDto
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import org.maplibre.android.geometry.LatLng
import java.util.Locale

class HomeViewModel(
    private val context: Context
) : ViewModel() {

    private val fusedLocationClient = LocationServices.getFusedLocationProviderClient(context)

    private val _location = MutableStateFlow<LatLng?>(null)
    val location: StateFlow<LatLng?> = _location.asStateFlow()
    private val _parkingLots = MutableStateFlow<List<ParkingLotDto>>(emptyList())
    val parkingLots: StateFlow<List<ParkingLotDto>> = _parkingLots

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading

    private val _errorMessage = MutableStateFlow<String?>(null)
    val errorMessage: StateFlow<String?> = _errorMessage

    private val _parkingLotDetail = MutableStateFlow<ParkingLotDetailDto?>(null)
    val parkingLotDetail: StateFlow<ParkingLotDetailDto?> = _parkingLotDetail

    private val _detailDialogLoading = MutableStateFlow(false)
    val detailDialogLoading: StateFlow<Boolean> = _detailDialogLoading
    fun fetchCurrentLocation() {
        if (ContextCompat.checkSelfPermission(
                context, Manifest.permission.ACCESS_FINE_LOCATION
            ) == PackageManager.PERMISSION_GRANTED
        ) {
            fusedLocationClient
                .getCurrentLocation(Priority.PRIORITY_HIGH_ACCURACY, null)
                .addOnSuccessListener { loc ->
                    _location.value = loc?.let { LatLng(it.latitude, it.longitude) }
                }
        }
    }

    fun getNearestParkingLots(latitude: Double, longitude: Double) {
        viewModelScope.launch {
            _isLoading.value = true
            _errorMessage.value = null
            try {
                val response = ApiClient.parkingLotApi.getNearestParkingLots(latitude, longitude)
                _parkingLots.value = response
            } catch (e: Exception) {
                _errorMessage.value = e.message ?: "Unknown error"
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun getParkingLotDetail(parkingLotId: Long) {
        viewModelScope.launch {
            _detailDialogLoading.value = true
            try {
                val response = ApiClient.parkingLotApi.getParkingLotDetail(parkingLotId)
                _parkingLotDetail.value = response
                Log.d("hehe", _parkingLotDetail.value.toString())
            } catch (e: Exception) {
                e.printStackTrace()
            } finally {
                _detailDialogLoading.value = false
            }
        }
    }

    @SuppressLint("MissingPermission")
    fun refreshUserDistance(targetLat: Double, targetLon: Double, onResult: (Double) -> Unit) {
        fusedLocationClient.getCurrentLocation(Priority.PRIORITY_HIGH_ACCURACY, null)
            .addOnSuccessListener { loc ->
                loc?.let {
                    val distance = distanceInKiloMeters(
                        it.latitude,
                        it.longitude,
                        targetLat,
                        targetLon
                    )
                    onResult(distance)
                } ?: onResult(-1.0)
            }
    }

    fun distanceInKiloMeters(
        lat1: Double, lon1: Double,
        lat2: Double, lon2: Double
    ): Double {
        val loc1 = Location("").apply {
            latitude = lat1
            longitude = lon1
        }
        val loc2 = Location("").apply {
            latitude = lat2
            longitude = lon2
        }
        val distanceMeters = loc1.distanceTo(loc2)
        return String.format(Locale.US, "%.1f", distanceMeters / 1000f).toDouble()
    }
}