package com.example.parkinglot.api

import com.example.parkinglot.dto.request.vnpay.CreateDepositDto
import com.example.parkinglot.dto.response.vnpay.VnPayResponse
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.POST

interface VnpayApi {
    @POST("vnpay-service/vnpay/start-deposit")
    suspend fun startDeposit(
        @Body body: CreateDepositDto
    ): Response<VnPayResponse>
}
