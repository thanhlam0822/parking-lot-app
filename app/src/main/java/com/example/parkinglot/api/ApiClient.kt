package com.example.parkinglot.api

import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit

object ApiClient {
    private val loggingInterceptor = HttpLoggingInterceptor().apply {
        level = HttpLoggingInterceptor.Level.BODY
    }
    private const val BASE_URL = "http://192.168.0.107:8088/"
    //    private const val BASE_URL = "https://d78d601e450d.ngrok-free.app/"
    private const val VALHALLA_BASE_URL = "http://10.0.2.2:8002/"
    private val okHttpClient = OkHttpClient.Builder()
        .addInterceptor(loggingInterceptor)
        .connectTimeout(10, TimeUnit.SECONDS)
        .readTimeout(20, TimeUnit.SECONDS)
        .writeTimeout(20, TimeUnit.SECONDS)
        .build()

    private val retrofit: Retrofit by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .client(okHttpClient)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
    }

    private val valhallaRetrofit: Retrofit by lazy {
        Retrofit.Builder()
            .baseUrl(VALHALLA_BASE_URL)
            .client(okHttpClient)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
    }

    val parkingLotApi: ParkingLotApi by lazy { retrofit.create(ParkingLotApi::class.java) }
    val vnpayApi: VnpayApi by lazy { retrofit.create(VnpayApi::class.java) }
    val valhallaApi: ValhallaApi by lazy { valhallaRetrofit.create(ValhallaApi::class.java) }
}
