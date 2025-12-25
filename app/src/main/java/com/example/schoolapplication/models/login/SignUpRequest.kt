package com.example.schoolapplication.models.login

data class SignupRequest(
    val role: String,
    val name: String,
    val email: String,
    val password: String
)
