package com.example.parkinglot.dto.request.price_block

data class GetPriceInfoRequestDto(
    val parkingLotId: Long,
    val bookingStart: String,
    val duration: Int
)
