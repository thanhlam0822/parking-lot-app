package com.example.parkinglot.dto.parking_lot.price_block

import java.math.BigDecimal
import java.time.LocalTime

data class PriceBlockDto(
    val startTime: LocalTime?,
    val endTime: LocalTime?,
    val priceUnit: BigDecimal?
)