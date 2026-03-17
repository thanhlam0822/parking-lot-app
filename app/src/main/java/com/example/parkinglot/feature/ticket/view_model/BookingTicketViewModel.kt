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

    private val _currentPage = MutableStateFlow(1)
    val currentPage: StateFlow<Int> = _currentPage

    private val _totalPages = MutableStateFlow(1)
    val totalPages: StateFlow<Int> = _totalPages

    private val pageSize = 10
    private var currentStatus: String = "SUCCESS"

    fun setTab(tab: Int) {
        _currentTab.value = tab
        _currentPage.value = 1
        currentStatus = when (tab) {
            1 -> "SUCCESS"
            2 -> "COMPLETED"
            else -> "CANCEL"
        }
        findActiveBooking(page = 1, status = currentStatus)
    }

    fun setPage(page: Int) {
        val clamped = page.coerceAtLeast(1).coerceAtMost(_totalPages.value.coerceAtLeast(1))
        if (clamped == _currentPage.value) return
        _currentPage.value = clamped
        findActiveBooking(page = clamped, status = currentStatus)
    }

    fun findActiveBooking(page: Int, status: String) {
        viewModelScope.launch {
            try {
                val response = ApiClient.parkingLotApi.findActiveBooking(page, pageSize, status)
                _bookingTickets.value = response.content
                _totalPages.value = response.totalPages.coerceAtLeast(1)
            } catch (e: Exception) {
                print(e)
            }
        }
    }

    fun moveToTicketDetail() {
        
    }
}