package com.example.parkinglot.dto.response.parking_lot

import java.math.BigDecimal
import java.util.Date

data class ParkingLotDto(
    val id: Long?,
    val ownerId: Long?,
    val name: String?,
    val address: String?,
    val latitude: Double,
    val longitude: Double,
    val capacity: Int?,
    val available: Int?,
    val priceDefault: BigDecimal?,
    val status: String?,
    val createdAt: Date?,
    val updatedAt: Date?
)
