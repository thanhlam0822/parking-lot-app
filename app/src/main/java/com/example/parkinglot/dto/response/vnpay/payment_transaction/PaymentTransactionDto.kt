package com.example.parkinglot.dto.response.vnpay.payment_transaction

import java.math.BigDecimal

data class BookingPaymentTransactionDto(
    val amount: BigDecimal?,
    val status: PaymentStatus?,
    val txnRef: String?,
)

enum class PaymentStatus {
    PENDING,
    SUCCESS,
    FAILED
}