package com.example.parkinglot.dto.request.auth

import com.example.parkinglot.enums.Gender
import com.example.parkinglot.enums.Role
import kotlinx.serialization.Serializable

@Serializable
data class SaveAuthRequestDto(
    val email: String,
    val password: String,
    val role: Role = Role.USER,
    val name: String,
    val phoneNumber: String,
    val birthday: String,
    val gender: Gender,
    val address: String,
    val avatarUrl: String? = null
)