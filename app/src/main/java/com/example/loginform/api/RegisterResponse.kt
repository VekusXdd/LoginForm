package com.example.loginform.api

data class RegisterResponse(
    val message: String? = null,
    val errors: Map<String, List<String>>? = null
)
