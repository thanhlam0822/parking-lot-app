package com.example.parkinglot.api

import com.example.parkinglot.dto.response.parking_lot.ParkingLotDto
import retrofit2.http.GET
import retrofit2.http.Query

interface AuthApi {
    @GET("auth-service/auth/login")
    suspend fun login(
        @Query("email") email: String,
        @Query("password") password: String
    ): String
}