package com.example.parkinglot.api

import com.example.parkinglot.dto.RouteRequest
import com.example.parkinglot.dto.RouteResponse
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.POST

interface ValhallaApi {
    @POST("route")
    suspend fun getRoute(
        @Body body: RouteRequest
    ): Response<RouteResponse>
}