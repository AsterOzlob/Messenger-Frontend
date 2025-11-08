package com.fluorine.messengerapp.data.model.responses

data class MessageResponse(
    val id: String,
    val content: String,
    val senderId: String,
    val senderUsername: String,
    val chatId: String,
    val sentAt: String,
    val readAt: String?
)