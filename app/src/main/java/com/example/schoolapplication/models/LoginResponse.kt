package com.example.schoolapplication.models

data class LoginResponse(
    val id: String,
    val name: String,
    val email: String,
    val role: String,
    val profilePicture: String? // 👈 REQUIRED
)



