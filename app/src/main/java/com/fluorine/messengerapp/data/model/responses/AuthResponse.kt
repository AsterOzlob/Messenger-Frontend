package com.fluorine.messengerapp.data.model.responses

data class AuthResponse(
    val token: String,
    val userId: String,
    val username: String,
    val email: String
)