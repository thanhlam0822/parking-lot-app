package com.example.parkinglot.dto.parking_lot.booking

import java.time.LocalDateTime

data class BookingTicketDto(
    val timeStartOrder: String,
    val name: String,
    val code: String,
    val status: String,
    val timeEndOrder: String,
    val address: String
)