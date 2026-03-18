package com.example.parkinglot.deeplink

import android.content.Intent
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.parkinglot.api.ApiClient
import com.example.parkinglot.core.navigation.NavRoutes
import com.example.parkinglot.dto.response.vnpay.payment_transaction.BookingPaymentTransactionDto
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class DeepLinkViewModel : ViewModel() {
    private val _paymentResult = MutableStateFlow<BookingPaymentTransactionDto?>(null)
    val paymentResult = _paymentResult.asStateFlow()
    private val _navigationEvent = MutableSharedFlow<String>(extraBufferCapacity = 1)
    val navigationEvent = _navigationEvent.asSharedFlow()

    fun handle(intent: Intent) {
        intent.data?.let { uri ->
            val txnRef = uri.getQueryParameter("txnRef")
            if (!txnRef.isNullOrEmpty()) {
                viewModelScope.launch {
                    getPaymentResult(txnRef)
                }
            }
        }
    }

    private suspend fun getPaymentResult(txnRef: String) {
        try {
            val response = ApiClient.vnpayApi.getPaymentResult(txnRef)
            if (response.isSuccessful) {
                _paymentResult.value = response.body()
            } else {
                _paymentResult.value = null
            }
        } catch (e: Exception) {
            e.printStackTrace()
            _paymentResult.value = null
        }
    }

    fun navigateToTicketDetail() {
        dismissPaymentResult()
        _navigationEvent.tryEmit(NavRoutes.Main.route + "?targetTab=${NavRoutes.BookingTicket.route}")
    }

    fun dismissPaymentResult() {
        _paymentResult.value = null
    }
}