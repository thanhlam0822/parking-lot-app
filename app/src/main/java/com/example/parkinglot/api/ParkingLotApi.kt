package com.example.parkinglot.api

import com.example.parkinglot.dto.PageResponse
import com.example.parkinglot.dto.request.price_block.GetPriceInfoRequestDto
import com.example.parkinglot.dto.request.vnpay.CreateDepositDto
import com.example.parkinglot.dto.response.parking_lot.ParkingLotDetailDto
import com.example.parkinglot.dto.response.parking_lot.ParkingLotDto
import com.example.parkinglot.dto.response.parking_lot.booking.BookingTicketDto
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Query

interface ParkingLotApi {

    @GET("parking-lot-service/parking-lot/get-nearest-parking-lots")
    suspend fun getNearestParkingLots(
        @Query("latitude") latitude: Double,
        @Query("longitude") longitude: Double
    ): List<ParkingLotDto>

    @GET("parking-lot-service/parking-lot/get-parking-lot-detail")
    suspend fun getParkingLotDetail(
        @Query("parkingLotId") parkingLotId: Long,
    ): ParkingLotDetailDto

    @GET("parking-lot-service/booking/find-active-booking")
    suspend fun findActiveBooking(
        @Query("page") page: Int,
        @Query("size") size: Int,
        @Query("bookingStatus") bookingStatus: String
    ): PageResponse<BookingTicketDto>

    @POST("parking-lot-service/price-block/get-price-info-when-booking")
    suspend fun getPriceInfoWhenBooking(
        @Body body: GetPriceInfoRequestDto
    ): Response<Map<String, Double>>

    @POST("parking-lot-service/booking/book-parking-lot")
    suspend fun bookParkingLot(@Body request: CreateDepositDto): Response<String>
}