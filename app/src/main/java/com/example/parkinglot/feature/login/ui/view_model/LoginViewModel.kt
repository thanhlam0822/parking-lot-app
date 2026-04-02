package com.example.parkinglot.feature.login.ui.view_model

import android.util.Log
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.parkinglot.api.ApiClient
import com.example.parkinglot.dto.request.user.RegisterDeviceRequestDto
import com.google.firebase.messaging.FirebaseMessaging
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await

sealed class LoginState {
    object Idle : LoginState()
    object Loading : LoginState()
    data class Success(val token: String) : LoginState()
    data class Error(val message: String) : LoginState()
}

data class LoginRequest(
    val email: String,
    val password: String
)

data class LoginResponse(
    val token: String
)

class LoginViewModel : ViewModel() {

    var loginState by mutableStateOf<LoginState>(LoginState.Idle)
        private set

    fun login(email: String, password: String) {
        if (email.isBlank() || password.isBlank()) {
            loginState = LoginState.Error("Vui lòng nhập đầy đủ thông tin")
            return
        }

        viewModelScope.launch {
            loginState = LoginState.Loading
            try {
                val token = ApiClient.authApi.login(email, password)
                ApiClient.setToken(token)
                loginState = LoginState.Success(token)
                registerDevice()
            } catch (e: Exception) {
                loginState = LoginState.Error("Lỗi đăng nhập: ${e.localizedMessage}")
            }
        }
    }

    suspend fun getFCMToken(): String? {
        return try {
            val token = FirebaseMessaging.getInstance().token.await()
            Log.d("FCM_TOKEN", "Current token: $token")
            token
        } catch (e: Exception) {
            Log.e("FCM_TOKEN", "Error getting FCM token", e)
            null
        }
    }

    fun registerDevice() {
        viewModelScope.launch {
            try {
                val deviceToken = getFCMToken()
                val request = RegisterDeviceRequestDto(deviceToken)
                ApiClient.userApi.registerDevice(request)
            } catch (e: Exception) {
                Log.e("FCM_TOKEN", "Error save FCM token", e)
            }
        }
    }

}