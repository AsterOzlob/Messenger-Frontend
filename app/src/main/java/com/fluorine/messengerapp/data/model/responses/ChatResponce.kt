package com.fluorine.messengerapp.data.model.responses

data class ChatResponse(
    val id: String,
    val name: String,
    val isGroupChat: Boolean,
    val createdAt: String,
    val participants: List<ChatParticipant>,
    val lastMessage: MessageResponse?
)

data class ChatParticipant(
    val userId: String,
    val username: String,
    val joinedAt: String
)