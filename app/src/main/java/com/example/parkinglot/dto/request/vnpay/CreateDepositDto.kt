package com.example.parkinglot.dto.request.vnpay

data class CreateDepositDto(
    val amount: Long,
    val language: String = "vn",
    val bankCode: String?,
    val parkingLotId: Long?,
    val timeStartOrder: String,
    val duration: Int?,
    val licensePlate: String?
)