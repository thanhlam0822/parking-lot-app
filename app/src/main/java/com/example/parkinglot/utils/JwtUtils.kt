package com.example.parkinglot.utils

import android.util.Base64
import org.json.JSONObject

object JwtUtils {

    fun isTokenExpired(token: String, currentTimeMillis: Long = System.currentTimeMillis()): Boolean {
        return try {
            val parts = token.split(".")
            if (parts.size < 2) return true

            val payloadJson = String(Base64.decode(parts[1], Base64.URL_SAFE or Base64.NO_WRAP))
            val payload = JSONObject(payloadJson)

            if (!payload.has("exp")) return true

            val expSeconds = payload.getLong("exp")
            val expMillis = expSeconds * 1000

            currentTimeMillis >= expMillis
        } catch (_: Exception) {
            true
        }
    }
}

