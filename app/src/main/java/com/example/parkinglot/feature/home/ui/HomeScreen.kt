package com.example.parkinglot.feature.home.ui

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.viewinterop.AndroidView
import org.maplibre.android.MapLibre
import org.maplibre.android.maps.MapView


@Composable
fun HomeScreen() {
    val context = LocalContext.current
    MapLibre.getInstance(context)
    val apiKey = "Cs8R7rulVprLdlXEsfWl"  // hoặc lấy từ BuildConfig.MAPTILER_API_KEY
    val styleUrl = "https://api.maptiler.com/maps/streets-v2/style.json?key=$apiKey"

    MapScreen(styleUrl)
}

@Composable
fun MapScreen(styleUrl: String) {
    var mapView: MapView? by remember { mutableStateOf(null) }

    DisposableEffect(Unit) {
        onDispose {
            mapView?.onDestroy() // Clean up MapView resources
        }
    }

    AndroidView(
        factory = { context ->
            MapView(context).apply {
                onCreate(null) // Important for MapView's lifecycle
                getMapAsync { maplibreMap ->
                    maplibreMap.setStyle(styleUrl) {
                        // Map is ready, you can add markers, layers, etc.
                    }
                }
            }
        },
        update = { view ->
            mapView = view
        }
    )
}