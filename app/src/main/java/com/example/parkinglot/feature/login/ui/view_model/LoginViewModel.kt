package com.example.parkinglot.feature.login.ui.view_model

import android.util.Base64
import android.util.Log
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.parkinglot.api.ApiClient
import com.example.parkinglot.dto.request.auth.LoginRequest
import com.example.parkinglot.dto.request.user.RegisterDeviceRequestDto
import com.example.parkinglot.dto.response.ApiResponse
import com.google.firebase.messaging.FirebaseMessaging
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import org.json.JSONObject
import java.nio.charset.StandardCharsets

sealed class LoginState {
    object Idle : LoginState()
    object Loading : LoginState()
    data class Success(val token: String) : LoginState()
    data class Error(val message: String) : LoginState()
}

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
                val response = ApiClient.authApi.login(LoginRequest(email.trim(), password))
                val rawToken = response.data

                if (rawToken.isNullOrBlank()) {
                    loginState = LoginState.Error("Không nhận được token xác thực")
                    return@launch
                }

                val role = getRoleFromJwt(rawToken)
                if (role == "ADMIN" || role == "OWNER") {
                    loginState = LoginState.Error(
                        "Tài khoản quản trị không thể đăng nhập trên App. Vui lòng dùng tài khoản Khách hàng (USER)."
                    )
                    return@launch
                }

                ApiClient.setToken(rawToken)
                loginState = LoginState.Success(rawToken)
                registerDevice()

            } catch (e: retrofit2.HttpException) {
                val errorBody = e.response()?.errorBody()?.string()
                val errorMessage =
                    parseErrorMessage(errorBody) ?: "Đăng nhập thất bại, vui lòng thử lại!"
                loginState = LoginState.Error(errorMessage)

            } catch (_: java.io.IOException) {
                loginState =
                    LoginState.Error("Không thể kết nối đến máy chủ. Vui lòng kiểm tra mạng!")

            } catch (e: Exception) {
                loginState = LoginState.Error(e.localizedMessage ?: "Đã xảy ra lỗi không xác định")
            }
        }
    }

    private fun parseErrorMessage(errorJson: String?): String? {
        if (errorJson.isNullOrBlank()) return null
        return try {
            val type = object : com.google.gson.reflect.TypeToken<ApiResponse<Unit>>() {}.type
            val apiResponse: ApiResponse<Unit> = com.google.gson.Gson().fromJson(errorJson, type)
            apiResponse.message
        } catch (_: Exception) {
            null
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

    fun getRoleFromJwt(token: String): String? {
        return try {
            val parts = token.split(".")
            if (parts.size < 2) return null
            val payloadEncoded = parts[1]
            val bytes = Base64.decode(payloadEncoded, Base64.URL_SAFE)
            val payloadString = String(bytes, StandardCharsets.UTF_8)
            val jsonObject = JSONObject(payloadString)
            jsonObject.optString("role", "")
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }
}