package com.example.parkinglot.feature.home.ui

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.MyLocation
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import org.maplibre.android.MapLibre
import org.maplibre.android.annotations.MarkerOptions
import org.maplibre.android.camera.CameraPosition
import org.maplibre.android.camera.CameraUpdateFactory
import org.maplibre.android.geometry.LatLng
import org.maplibre.android.location.LocationComponentActivationOptions
import org.maplibre.android.location.modes.CameraMode
import org.maplibre.android.location.modes.RenderMode
import org.maplibre.android.maps.MapLibreMap
import org.maplibre.android.maps.MapView


@Composable
fun HomeScreen() {
    val context = LocalContext.current
    val apiKey = "Cs8R7rulVprLdlXEsfWl"
    val styleUrl = "https://api.maptiler.com/maps/streets-v2/style.json?key=$apiKey"
    val viewModel: HomeViewModel = viewModel(
        factory = viewModelFactory {
            initializer {
                HomeViewModel(context.applicationContext)
            }
        }
    )
    viewModel.fetchCurrentLocation()
    val userLocation by viewModel.location.collectAsState()
    MapLibre.getInstance(context)
    MapScreen(styleUrl, userLocation)
}

@Composable
fun MapScreen(
    styleUrl: String,
    userLocation: LatLng?
) {
    var mapLibreMap by remember { mutableStateOf<MapLibreMap?>(null) }
    val context = LocalContext.current
    val locations = listOf(
        LatLng(21.028511, 105.804817), // Hà Nội
        LatLng(10.776889, 106.700806), // Hồ Chí Minh
        LatLng(16.047079, 108.206230)  // Đà Nẵng
    )
    // Giữ MapView bằng remember
    val mapView = remember {
        MapView(context).apply {
            onCreate(null)
        }
    }

    // Lifecycle để gọi đúng các hàm của MapView
    val lifecycle = LocalLifecycleOwner.current.lifecycle
    DisposableEffect(lifecycle, mapView) {
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_START -> mapView.onStart()
                Lifecycle.Event.ON_RESUME -> mapView.onResume()
                Lifecycle.Event.ON_PAUSE -> mapView.onPause()
                Lifecycle.Event.ON_STOP -> mapView.onStop()
                Lifecycle.Event.ON_DESTROY -> mapView.onDestroy()
                else -> {}
            }
        }
        lifecycle.addObserver(observer)
        onDispose { lifecycle.removeObserver(observer) }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        // MapLibre
        AndroidView(
            factory = { mapView },
            modifier = Modifier.fillMaxSize(),
            update = { mv ->
                mv.getMapAsync { maplibre ->
                    if (mapLibreMap == null) {
                        mapLibreMap = maplibre
                        maplibre.setStyle(styleUrl) { style ->
                            val locationComponent = maplibre.locationComponent
                            val options = LocationComponentActivationOptions
                                .builder(context, style)
                                .useDefaultLocationEngine(true)
                                .build()

                            locationComponent.activateLocationComponent(options)
                            locationComponent.isLocationComponentEnabled = true

                            // Tùy chọn camera theo vị trí
                            locationComponent.cameraMode = CameraMode.TRACKING
                            locationComponent.renderMode = RenderMode.COMPASS
                            // load style ở đây
                            locations.forEach { latLng ->
                                maplibre.addMarker(
                                    MarkerOptions()
                                        .position(latLng)
                                        .title("Marker tại ${latLng.latitude}, ${latLng.longitude}")
                                )
                            }
                        }
                    }
                }
            }
        )

        // Nút My Location
        FloatingActionButton(
            onClick = {
                mapLibreMap?.let { map ->
                    val location = userLocation
                    location?.let {
                        map.animateCamera(
                            CameraUpdateFactory.newLatLngZoom(it, 10.0)
                        )
                    }
                }
            },
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(16.dp)
        ) {
            Icon(
                imageVector = Icons.Filled.MyLocation,
                contentDescription = "My Location"
            )
        }
    }

    // Animate khi có userLocation mới
    LaunchedEffect(userLocation, mapLibreMap) {
        if (userLocation != null && mapLibreMap != null) {
            mapLibreMap?.animateCamera(
                CameraUpdateFactory.newCameraPosition(
                    CameraPosition.Builder()
                        .target(userLocation)
                        .zoom(15.0)
                        .build()
                ), 2000
            )
        }
    }
}
