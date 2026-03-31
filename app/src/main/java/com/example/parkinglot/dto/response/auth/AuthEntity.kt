package com.example.parkinglot.dto.response.auth

import com.example.parkinglot.enums.Role

data class AuthEntity(
    val id: Long,
    val email: String,
    val role: Role
)