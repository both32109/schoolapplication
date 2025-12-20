package com.example.schoolapplication.models

data class LoginRequest(
    val role: String,
    val email: String,
    val password: String
)
