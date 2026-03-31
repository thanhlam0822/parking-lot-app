package com.example.parkinglot.api

import com.example.parkinglot.dto.request.auth.SaveAuthRequestDto
import com.example.parkinglot.dto.response.auth.AuthEntity
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Query

interface AuthApi {
    @GET("auth-service/auth/login")
    suspend fun login(
        @Query("email") email: String,
        @Query("password") password: String
    ): String

    @POST("auth-service/auth/register")
    suspend fun registerUser(@Body requestDto: SaveAuthRequestDto): Response<AuthEntity>
}

