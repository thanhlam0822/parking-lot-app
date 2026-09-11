package com.example.parkinglot.api

import com.example.parkinglot.dto.request.auth.LoginRequest
import com.example.parkinglot.dto.request.auth.SaveAuthRequestDto
import com.example.parkinglot.dto.response.ApiResponse
import com.example.parkinglot.dto.response.auth.AuthEntity
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Query

interface AuthApi {
    @POST("auth-service/auth/login")
    suspend fun login(
        @Body request: LoginRequest
    ): ApiResponse<String>

    @POST("auth-service/auth/register")
    suspend fun registerUser(@Body requestDto: SaveAuthRequestDto): Response<AuthEntity>
}

