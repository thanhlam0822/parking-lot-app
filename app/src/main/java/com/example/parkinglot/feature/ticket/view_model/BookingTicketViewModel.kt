package com.example.parkinglot.feature.ticket.view_model

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.parkinglot.api.ApiClient
import com.example.parkinglot.dto.response.parking_lot.booking.BookingTicketDto
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class BookingTicketViewModel : ViewModel() {
    private val _currentTab = MutableStateFlow(1)
    val currentTab: StateFlow<Int> = _currentTab
    private val _bookingTickets = MutableStateFlow<List<BookingTicketDto>>(emptyList())
    val bookingTickets: StateFlow<List<BookingTicketDto>> = _bookingTickets

    fun setTab(tab: Int) {
        _currentTab.value = tab
        findActiveBooking(
            when (tab) {
                1 -> "SUCCESS"
                2 -> "COMPLETED"
                else -> "CANCELLED"
            }
        )
    }

    fun findActiveBooking(status: String) {
        viewModelScope.launch {
            try {
                val response = ApiClient.parkingLotApi.findActiveBooking(1, 10, status)
                _bookingTickets.value = response.content
            } catch (e: Exception) {
                print(e)
            }
        }
    }

    fun moveToTicketDetail() {
        
    }
}