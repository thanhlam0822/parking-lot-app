package com.example.parkinglot.feature.register.view_model

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.parkinglot.api.ApiClient
import com.example.parkinglot.dto.request.auth.SaveAuthRequestDto
import com.google.common.reflect.TypeToken
import com.google.gson.Gson
import kotlinx.coroutines.launch

class RegisterViewModel : ViewModel() {
    var registerState by mutableStateOf<RegisterState>(RegisterState.Idle)
        private set

    fun register(dto: SaveAuthRequestDto) {
        registerState = RegisterState.Loading
        viewModelScope.launch {
            try {
                val response = ApiClient.authApi.registerUser(dto)

                if (response.isSuccessful) {
                    registerState = RegisterState.Success
                } else {
                    val errorJson = response.errorBody()?.string()

                    val errorMessage = try {
                        val mapType = object : TypeToken<Map<String, String>>() {}.type
                        val errorMap: Map<String, String> = Gson().fromJson(errorJson, mapType)
                        errorMap["message"] ?: "Đăng ký thất bại"
                    } catch (e: Exception) {
                        "Lỗi hệ thống (${response.code()})"
                    }

                    registerState = RegisterState.Error(errorMessage)
                }
            } catch (e: Exception) {
                registerState = RegisterState.Error("Mất kết nối server")
            }
        }
    }

    fun resetState() {
        registerState = RegisterState.Idle
    }
}

sealed class RegisterState {
    object Idle : RegisterState()
    object Loading : RegisterState()
    object Success : RegisterState()
    data class Error(val message: String) : RegisterState()
}