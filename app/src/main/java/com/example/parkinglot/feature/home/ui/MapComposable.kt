package com.example.parkinglot.feature.home.ui

import android.graphics.BitmapFactory
import android.util.Log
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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.graphics.scale
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.example.parkinglot.R
import com.example.parkinglot.dto.response.parking_lot.ParkingLotDto
import org.maplibre.android.MapLibre
import org.maplibre.android.annotations.IconFactory
import org.maplibre.android.annotations.MarkerOptions
import org.maplibre.android.annotations.PolylineOptions
import org.maplibre.android.camera.CameraPosition
import org.maplibre.android.camera.CameraUpdateFactory
import org.maplibre.android.geometry.LatLng
import org.maplibre.android.location.LocationComponentActivationOptions
import org.maplibre.android.location.modes.CameraMode
import org.maplibre.android.location.modes.RenderMode
import org.maplibre.android.maps.MapLibreMap
import org.maplibre.android.maps.MapView
import org.maplibre.android.style.layers.LineLayer
import org.maplibre.android.style.layers.PropertyFactory
import org.maplibre.android.style.sources.GeoJsonSource
import org.maplibre.geojson.Feature
import org.maplibre.geojson.FeatureCollection
import org.maplibre.geojson.LineString
import org.maplibre.geojson.Point

@Composable
fun MapComposable(
    styleUrl: String,
    userLocation: LatLng?,
    parkingLots: List<ParkingLotDto>,
    onMarkerClick: (ParkingLotDto) -> Unit,
    route: List<LatLng>
) {
    val context = LocalContext.current
    MapLibre.getInstance(context)

    var mapLibreMap by remember { mutableStateOf<MapLibreMap?>(null) }

    val mapView = remember {
        MapView(context).apply { onCreate(null) }
    }
    val bitmap = BitmapFactory.decodeResource(context.resources, R.drawable.ic_parking_marker)
    val resized = bitmap.scale(100, 100, false)
    val icon = IconFactory.getInstance(context).fromBitmap(resized)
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
        AndroidView(
            factory = { mapView },
            modifier = Modifier.fillMaxSize(),
            update = { mv ->
                mv.getMapAsync { map ->
                    if (mapLibreMap == null) {
                        mapLibreMap = map
                        map.setStyle(styleUrl) { style ->
                            val locationComponent = map.locationComponent
                            val options = LocationComponentActivationOptions
                                .builder(context, style)
                                .useDefaultLocationEngine(true)
                                .build()
                            locationComponent.activateLocationComponent(options)
                            locationComponent.isLocationComponentEnabled = true
                            locationComponent.cameraMode = CameraMode.TRACKING
                            locationComponent.renderMode = RenderMode.COMPASS
                            if (style.getSource("route-source") == null) {
                                val routeSource = GeoJsonSource(
                                    "route-source",
                                    FeatureCollection.fromFeatures(arrayOf())
                                )
                                style.addSource(routeSource)

                                val lineLayer = LineLayer("route-layer", "route-source").apply {
                                    setProperties(
                                        PropertyFactory.lineColor("#007AFF"),
                                        PropertyFactory.lineWidth(5f)
                                    )
                                }

                                style.addLayer(lineLayer)
                            }
                        }
                    }
                }
            }
        )
        FloatingActionButton(
            onClick = {
                mapLibreMap.let { map ->
                    val location = userLocation
                    location?.let {
                        map?.animateCamera(
                            CameraUpdateFactory.newLatLngZoom(location, 12.0)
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

    LaunchedEffect(parkingLots, mapLibreMap) {
        mapLibreMap?.let { map ->
            map.clear()
            parkingLots.forEach { item ->
                val pos = LatLng(item.latitude, item.longitude)
                map.addMarker(
                    MarkerOptions()
                        .position(pos)
                        .title(item.id.toString())
                        .snippet("Số chỗ trống: ${item.capacity}")
                        .icon(icon)
                )
            }
            map.setOnMarkerClickListener { marker ->
                val clicked = parkingLots.find { it.id.toString() == marker.title }
                if (clicked != null) {
                    onMarkerClick(clicked)
                }
                true
            }
        }
    }

    LaunchedEffect(userLocation, mapLibreMap) {
        if (userLocation != null && mapLibreMap != null) {
            mapLibreMap?.animateCamera(
                CameraUpdateFactory.newCameraPosition(
                    CameraPosition.Builder()
                        .target(userLocation)
                        .zoom(12.0)
                        .build()
                ), 2000
            )
        }
    }

    LaunchedEffect(route, mapLibreMap) {
        if (route.isNotEmpty() && mapLibreMap != null) {
            mapLibreMap?.getStyle()?.getSourceAs<GeoJsonSource>("route-source")?.setGeoJson(
                FeatureCollection.fromFeature(
                    Feature.fromGeometry(
                        LineString.fromLngLats(
                            route.map { Point.fromLngLat(it.longitude, it.latitude) }
                        )
                    )
                )
            )
            mapLibreMap?.animateCamera(
                CameraUpdateFactory.newCameraPosition(
                    CameraPosition.Builder()
                        .target(userLocation)
                        .zoom(16.0)
                        .build()
                ), 2000
            )
        }
    }
}
