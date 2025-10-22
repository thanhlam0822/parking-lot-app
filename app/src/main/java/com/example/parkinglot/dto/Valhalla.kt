package com.example.parkinglot.dto


data class RouteRequest(
    val locations: List<Location>,
    val costing: String = "auto",
    val directions_options: Map<String, String> = mapOf("units" to "kilometers")
)

data class Location(val lat: Double, val lon: Double)
data class RouteResponse(val trip: Trip)
data class Trip(val legs: List<Leg>)
data class Leg(val shape: String)