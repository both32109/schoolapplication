package com.example.schoolapplication.models.login

data class LoginRequest(
    val role: String,
    val email: String,
    val password: String
)
