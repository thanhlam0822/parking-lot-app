package com.example.parkinglot.feature.home.ui.view_model

import android.annotation.SuppressLint
import android.app.Application
import android.location.Location
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.parkinglot.api.ApiClient
import com.example.parkinglot.dto.RouteRequest
import com.example.parkinglot.dto.request.price_block.GetPriceInfoRequestDto
import com.example.parkinglot.dto.request.vnpay.CreateDepositDto
import com.google.android.gms.location.LocationCallback
import com.google.android.gms.location.LocationRequest
import com.google.android.gms.location.LocationResult
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import org.maplibre.android.geometry.LatLng
import java.time.Instant
import java.time.LocalDateTime
import java.time.LocalTime
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.pow
import kotlin.math.sin
import kotlin.math.sqrt

class ParkingLotDetailDialogViewModel(application: Application) : AndroidViewModel(application) {
    private val fusedLocationClient =
        LocationServices.getFusedLocationProviderClient(application)

    private val timeFormatter = DateTimeFormatter.ofPattern("H'h'", Locale.getDefault())

    private val _licensePlate = MutableStateFlow("")
    val licensePlate: StateFlow<String> = _licensePlate

    private val _selectedDate = MutableStateFlow<Long?>(null)
    val selectedDate: StateFlow<Long?> = _selectedDate

    private val _selectedTime = MutableStateFlow<LocalTime?>(null)
    val selectedTime: StateFlow<LocalTime?> = _selectedTime

    private val _duration = MutableStateFlow<Int?>(null)
    val duration: StateFlow<Int?> = _duration

    private val _isShowBookingForm = MutableStateFlow(false)
    val isShowBookingForm: StateFlow<Boolean> = _isShowBookingForm

    private val _priceInfo = MutableStateFlow<Map<String, Double>?>(null)
    val priceInfo: StateFlow<Map<String, Double>?> = _priceInfo

    private val _isConfirm = MutableStateFlow(false)
    val isConfirm: StateFlow<Boolean> = _isConfirm

    private val _openUrlEvent = MutableSharedFlow<String>()
    val openUrlEvent = _openUrlEvent.asSharedFlow()

    private val _isLicensePlateValid = MutableStateFlow(true)
    val isLicensePlateValid: StateFlow<Boolean> = _isLicensePlateValid
    private val _isDateValid = MutableStateFlow(true)
    val isDateValid: StateFlow<Boolean> = _isDateValid

    private val _isTimeValid = MutableStateFlow(true)
    val isTimeValid: StateFlow<Boolean> = _isTimeValid

    private val _isDurationValid = MutableStateFlow(true)
    val isDurationValid: StateFlow<Boolean> = _isDurationValid
    private val _route = MutableStateFlow<List<LatLng>>(emptyList())
    val route: StateFlow<List<LatLng>> = _route
    private val RE_ROUTE_DISTANCE_METERS = 30.0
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

    fun onLicensePlateChange(value: String) {
        _licensePlate.value = value
        _isLicensePlateValid.value = isValidLicensePlate(value)
    }

    fun onDateChange(value: Long?) {
        if (_selectedDate.value != value) {
            _selectedDate.value = value
            _isDateValid.value = isDateValid(value)
            invalidateConfirmation()
        }
    }

    fun onTimeChange(value: LocalTime?) {
        if (_selectedTime.value != value) {
            _selectedTime.value = value
            _isTimeValid.value = isTimeValid(value)
            invalidateConfirmation()
        }
    }

    fun onDurationChange(value: Int?) {
        if (_duration.value != value) {
            _duration.value = value
            _isDurationValid.value = isDurationValid(value)
            invalidateConfirmation()
        }
    }

    fun onConfirm(parkingLotId: Long) {
        viewModelScope.launch {
            val isValid = isBookingFormValid()
            if (isValid) {
                if (!_isConfirm.value) {
                    getPriceInfoWhenBooking(parkingLotId)
                } else {
                    startDeposit(parkingLotId)
                    hideBookingForm()
                }
            }
        }
    }

    suspend fun getPriceInfoWhenBooking(parkingLotId: Long) {
        try {
            val request = GetPriceInfoRequestDto(
                parkingLotId = parkingLotId,
                bookingStart = combineDateAndTimeToIsoString(
                    _selectedDate.value,
                    _selectedTime.value
                ),
                duration = _duration.value!!
            )
            val response = ApiClient.parkingLotApi.getPriceInfoWhenBooking(request)
            if (response.isSuccessful) {
                _priceInfo.value = response.body()
                _isConfirm.value = true
            }
        } catch (e: Exception) {
            e.printStackTrace()
        } finally {

        }
    }

    suspend fun startDeposit(parkingLotId: Long) {
        try {
            val request = CreateDepositDto(
                duration = _duration.value,
                parkingLotId = parkingLotId,
                licensePlate = _licensePlate.value,
                bankCode = null,
                timeStartOrder = combineDateAndTimeToIsoString(
                    _selectedDate.value,
                    _selectedTime.value
                ),
            )
            val response = ApiClient.parkingLotApi.bookParkingLot(request)
            if (response.isSuccessful) {
                val url = response.body()
                if (!url.isNullOrBlank()) {
                    _openUrlEvent.emit(url)
                }
            }
        } catch (e: Exception) {
            e.printStackTrace()
        } finally {

        }
    }

    fun combineDateAndTimeToIsoString(
        selectedDateMillis: Long?,
        selectedTime: LocalTime?,
        zoneId: ZoneId = ZoneId.systemDefault()
    ): String {
        if (selectedDateMillis == null || selectedTime == null) return ""
        val localDate = Instant.ofEpochMilli(selectedDateMillis)
            .atZone(zoneId)
            .toLocalDate()
        val localDateTime = LocalDateTime.of(localDate, selectedTime)
        return localDateTime.format(DateTimeFormatter.ISO_LOCAL_DATE_TIME)
    }

    fun showBookingForm() {
        _isShowBookingForm.value = true
    }

    fun hideBookingForm() {
        _isShowBookingForm.value = false
        resetBookingForm()
    }

    fun isBookingFormValid(): Boolean {
        _isLicensePlateValid.value = isValidLicensePlate(_licensePlate.value)
        _isDateValid.value = isDateValid(_selectedDate.value)
        _isTimeValid.value = isTimeValid(_selectedTime.value)
        _isDurationValid.value = isDurationValid(_duration.value)
        return _isLicensePlateValid.value && _isDateValid.value && _isTimeValid.value && _isDurationValid.value
    }

    fun isValidLicensePlate(plate: String): Boolean {
        val regex = Regex(
            pattern = "^[0-9]{2}[A-Z][0-9]{4,6}$",
            option = RegexOption.IGNORE_CASE
        )
        return regex.matches(plate.trim().uppercase())
    }

    fun isDateValid(value: Long?): Boolean {
        return value != null
    }

    fun isTimeValid(value: LocalTime?): Boolean {
        return value != null
    }

    fun isDurationValid(value: Int?): Boolean {
        return value != null && value > 0
    }

    fun loadRoute(start: LatLng, end: LatLng) {
        viewModelScope.launch {
            try {
                val response = ApiClient.valhallaApi.getRoute(
                    RouteRequest(
                        locations = listOf(
                            com.example.parkinglot.dto.Location(start.latitude, start.longitude),
                            com.example.parkinglot.dto.Location(end.latitude, end.longitude)
                        )
                    )
                )
                val shape = response.body()?.trip?.legs?.firstOrNull()?.shape ?: ""
                val decoded = decodeValhallaShape(shape)
                _route.value = decoded
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    fun decodeValhallaShape(encoded: String): List<LatLng> {
        val coordinates = mutableListOf<LatLng>()
        var index = 0
        var lat = 0
        var lng = 0
        while (index < encoded.length) {
            var b: Int
            var shift = 0
            var result = 0
            do {
                b = encoded[index++].code - 63
                result = result or (b and 0x1f shl shift)
                shift += 5
            } while (b >= 0x20)
            val dlat = if (result and 1 != 0) (result shr 1).inv() else result shr 1
            lat += dlat

            shift = 0
            result = 0
            do {
                b = encoded[index++].code - 63
                result = result or (b and 0x1f shl shift)
                shift += 5
            } while (b >= 0x20)
            val dlng = if (result and 1 != 0) (result shr 1).inv() else result shr 1
            lng += dlng

            coordinates.add(LatLng(lat / 1E6, lng / 1E6))
        }
        return coordinates
    }

    @SuppressLint("MissingPermission")
    fun getLocationUpdates(intervalMs: Long = 2000L): Flow<LatLng> = callbackFlow {
        val request = LocationRequest.Builder(Priority.PRIORITY_HIGH_ACCURACY, intervalMs).build()

        val callback = object : LocationCallback() {
            override fun onLocationResult(result: LocationResult) {
                for (loc in result.locations) {
                    trySend(LatLng(loc.latitude, loc.longitude))
                }
            }
        }

        fusedLocationClient.requestLocationUpdates(request, callback, null)

        awaitClose { fusedLocationClient.removeLocationUpdates(callback) }
    }

    fun startNavigation(start: LatLng, end: LatLng) {
        viewModelScope.launch {
//            loadRoute(start, end)

            getLocationUpdates().collectLatest { location ->
//                _userLocation.value = location

                if (isOffRoute(location, _route.value)) {
                    loadRoute(location, end)
                }
            }
        }
    }

    private fun isOffRoute(current: LatLng, route: List<LatLng>): Boolean {
        if (route.isEmpty()) return false
        val minDist = route.minOf { distanceBetween(current, it) }
        return minDist > RE_ROUTE_DISTANCE_METERS
    }

    private fun distanceBetween(a: LatLng, b: LatLng): Double {
        val R = 6371000.0 // Earth radius
        val dLat = Math.toRadians(b.latitude - a.latitude)
        val dLon = Math.toRadians(b.longitude - a.longitude)
        val lat1 = Math.toRadians(a.latitude)
        val lat2 = Math.toRadians(b.latitude)
        val aVal = sin(dLat / 2).pow(2.0) + sin(dLon / 2).pow(2.0) * cos(lat1) * cos(lat2)
        val c = 2 * atan2(sqrt(aVal), sqrt(1 - aVal))
        return R * c
    }

    fun resetBookingForm() {
        _licensePlate.value = ""
        _selectedDate.value = null
        _selectedTime.value = null
        _duration.value = null
        _isLicensePlateValid.value = true
        _isDateValid.value = true
        _isTimeValid.value = true
        _isDurationValid.value = true
        _isConfirm.value = false
        _priceInfo.value = null
        invalidateConfirmation()
    }

    private fun invalidateConfirmation() {
        _isConfirm.value = false
        _priceInfo.value = null
    }
}