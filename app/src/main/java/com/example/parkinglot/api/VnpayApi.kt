package com.example.parkinglot.api

import com.example.parkinglot.dto.request.vnpay.CreateDepositDto
import com.example.parkinglot.dto.response.vnpay.VnPayResponse
import com.example.parkinglot.dto.response.vnpay.booking_payment_transaction.BookingPaymentTransactionDto
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Query

interface VnpayApi {
    @POST("vnpay-service/vnpay/start-deposit")
    suspend fun startDeposit(
        @Body body: CreateDepositDto
    ): Response<VnPayResponse>

    @GET("vnpay-service/vnpay/get-payment-result")
    suspend fun getPaymentResult(
        @Query("txnRef") txnRef: String
    ): Response<BookingPaymentTransactionDto>
}
