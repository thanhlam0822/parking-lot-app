package com.example.parkinglot.dto.request.auth

data class LoginRequest(
    val email: String,
    val password: String
)