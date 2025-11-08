package com.fluorine.messengerapp.data.network

import com.fluorine.messengerapp.data.model.requests.*
import com.fluorine.messengerapp.data.model.responses.*
import retrofit2.Response
import retrofit2.http.*

interface ApiService {

    // Аутентификация
    @POST("api/auth/register")
    suspend fun register(@Body request: RegisterRequest): Response<AuthResponse>

    @POST("api/auth/login")
    suspend fun login(@Body request: LoginRequest): Response<AuthResponse>

    // Чаты
    @GET("api/chats")
    suspend fun getUserChats(@Header("Authorization") token: String): Response<List<ChatResponse>>

    @POST("api/chats")
    suspend fun createChat(
        @Header("Authorization") token: String,
        @Body request: CreateChatRequest
    ): Response<ChatResponse>

    // Сообщения
    @GET("api/messages/chat/{chatId}")
    suspend fun getChatMessages(
        @Header("Authorization") token: String,
        @Path("chatId") chatId: String
    ): Response<List<MessageResponse>>

    @POST("api/messages")
    suspend fun sendMessage(
        @Header("Authorization") token: String,
        @Body request: SendMessageRequest
    ): Response<MessageResponse>

    // Пользователи
    @GET("api/users")
    suspend fun getUsers(@Header("Authorization") token: String): Response<List<UserInfoResponse>>
}

data class CreateChatRequest(
    val chatName: String? = null,
    val isGroupChat: Boolean = false,
    val participantIds: List<String> = emptyList()
)

data class UserInfoResponse(
    val id: String,
    val username: String,
    val email: String,
    val createdAt: String
)