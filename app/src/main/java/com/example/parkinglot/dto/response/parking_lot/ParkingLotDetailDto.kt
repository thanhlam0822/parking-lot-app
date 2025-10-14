package com.example.parkinglot.dto.response.parking_lot

import com.example.parkinglot.dto.response.parking_lot.price_block.PriceBlockDto
import java.math.BigDecimal

data class ParkingLotDetailDto(
    val id: Long?,
    val name: String?,
    val rate: Double?,
    val address: String?,
    val available: Int?,
    val latitude: BigDecimal?,
    val longitude: BigDecimal?,
    val priceDefault: BigDecimal?,
    val reviewCount: Long?,
    val priceBlocks: List<PriceBlockDto>?
)