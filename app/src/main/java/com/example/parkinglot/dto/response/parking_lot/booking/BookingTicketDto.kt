package com.example.parkinglot.dto.response.parking_lot.booking

data class BookingTicketDto(
    val timeStartOrder: String,
    val name: String,
    val code: String,
    val txnRef: String,
    val status: String,
    val timeEndOrder: String,
    val address: String,
    val parkingLotId: Long
)