package com.example.parkinglot.api

import com.example.parkinglot.dto.request.user.RegisterDeviceRequestDto
import retrofit2.http.Body
import retrofit2.http.POST

interface UserApi {
    @POST("user-service/user-device/register-device")
    suspend fun registerDevice(@Body requestDto: RegisterDeviceRequestDto)
}