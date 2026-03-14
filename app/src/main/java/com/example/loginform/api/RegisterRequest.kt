package com.example.loginform.api

data class RegisterRequest(
    val email: String,
    val password: String,
    val confirmPassword: String
)
