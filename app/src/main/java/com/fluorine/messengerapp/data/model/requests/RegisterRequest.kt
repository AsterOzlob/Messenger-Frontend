package com.fluorine.messengerapp.data.model.requests

data class RegisterRequest(
    val username: String,
    val email: String,
    val password: String
)