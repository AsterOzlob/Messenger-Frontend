package com.fluorine.messengerapp.data.model.requests

data class SendMessageRequest(
    val chatId: String,
    val content: String
)