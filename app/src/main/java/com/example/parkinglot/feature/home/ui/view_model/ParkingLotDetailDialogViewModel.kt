package com.example.parkinglot.feature.home.ui.view_model

import android.annotation.SuppressLint
import android.app.Application
import android.location.Location
import androidx.lifecycle.AndroidViewModel
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import java.math.BigDecimal
import java.text.NumberFormat
import java.time.LocalTime
import java.time.format.DateTimeFormatter
import java.util.Locale

class ParkingLotDetailDialogViewModel(application: Application) : AndroidViewModel(application) {

    private val fusedLocationClient =
        LocationServices.getFusedLocationProviderClient(application)
    private val timeFormatter = DateTimeFormatter.ofPattern("H'h'", Locale.getDefault())
    fun formatCurrency(value: BigDecimal?): String {
        if (value == null) return "0"
        val formatter = NumberFormat.getNumberInstance(Locale("vi", "VN"))
        return formatter.format(value)
    }

    fun onNavigateClick() {

    }

    fun onBookClick() {

    }

    fun formatTimeRange(start: LocalTime?, end: LocalTime?): String {
        if (start == null || end == null) return ""
        val startFormatted = start.format(timeFormatter)
        val endFormatted = end.format(timeFormatter)
        return "$startFormatted - $endFormatted"
    }

    @SuppressLint("MissingPermission")
    fun refreshUserDistance(targetLat: Double?, targetLon: Double?, onResult: (Double) -> Unit) {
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
        lat2: Double?, lon2: Double?
    ): Double {
        val loc1 = Location("").apply {
            latitude = lat1
            longitude = lon1
        }
        val loc2 = Location("").apply {
            if (lat2 != null) {
                latitude = lat2
            }
            if (lon2 != null) {
                longitude = lon2
            }
        }
        val distanceMeters = loc1.distanceTo(loc2)
        return String.format(Locale.US, "%.1f", distanceMeters / 1000f).toDouble()
    }
}