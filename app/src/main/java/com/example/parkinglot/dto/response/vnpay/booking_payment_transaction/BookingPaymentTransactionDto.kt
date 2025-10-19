package com.example.parkinglot.dto.response.vnpay.booking_payment_transaction

import java.math.BigDecimal

data class BookingPaymentTransactionDto(
    val id: Long?,
    val userId: Long?,
    val parkingLotId: Long?,
    val timeStartOrder: String?,
    val duration: Int?,
    val price: BigDecimal?,
    val paymentStatus: PaymentStatus?,
    val txnRef: String?,
    val licensePlate: String?
)

enum class PaymentStatus {
    PENDING,
    SUCCESS,
    FAILED
}