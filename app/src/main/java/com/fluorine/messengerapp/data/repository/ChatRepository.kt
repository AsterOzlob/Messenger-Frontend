package com.fluorine.messengerapp.data.repository

import com.fluorine.messengerapp.data.local.SessionManager
import com.fluorine.messengerapp.data.model.requests.SendMessageRequest
import com.fluorine.messengerapp.data.model.responses.ChatResponse
import com.fluorine.messengerapp.data.model.responses.MessageResponse
import com.fluorine.messengerapp.data.network.ApiService
import com.fluorine.messengerapp.data.network.CreateChatRequest
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class ChatRepository(
    private val apiService: ApiService,
    private val sessionManager: SessionManager
) {

    suspend fun createChat(request: CreateChatRequest): Result<ChatResponse> {
        return withContext(Dispatchers.IO) {
            try {
                val token = sessionManager.getAuthToken()
                if (token == null) {
                    return@withContext Result.Error("User not authenticated")
                }

                val response = apiService.createChat("Bearer $token", request)
                if (response.isSuccessful) {
                    Result.Success(response.body()!!)
                } else {
                    Result.Error("Failed to create chat: ${response.message()}")
                }
            } catch (e: Exception) {
                Result.Error(e.message ?: "Unknown error occurred")
            }
        }
    }

    suspend fun getUserChats(): Result<List<ChatResponse>> {
        return withContext(Dispatchers.IO) {
            try {
                val token = sessionManager.getAuthToken()
                if (token == null) {
                    return@withContext Result.Error("User not authenticated")
                }

                val response = apiService.getUserChats("Bearer $token")
                if (response.isSuccessful) {
                    Result.Success(response.body() ?: emptyList())
                } else {
                    Result.Error("Failed to fetch chats: ${response.message()}")
                }
            } catch (e: Exception) {
                Result.Error(e.message ?: "Unknown error occurred")
            }
        }
    }

    suspend fun sendMessage(request: SendMessageRequest): Result<MessageResponse> {
        return withContext(Dispatchers.IO) {
            try {
                val token = sessionManager.getAuthToken()
                if (token == null) {
                    return@withContext Result.Error("User not authenticated")
                }

                val response = apiService.sendMessage("Bearer $token", request)
                if (response.isSuccessful) {
                    Result.Success(response.body()!!)
                } else {
                    Result.Error("Failed to send message: ${response.message()}")
                }
            } catch (e: Exception) {
                Result.Error(e.message ?: "Unknown error occurred")
            }
        }
    }

    suspend fun getChatMessages(chatId: String): Result<List<MessageResponse>> {
        return withContext(Dispatchers.IO) {
            try {
                val token = sessionManager.getAuthToken()
                if (token == null) {
                    return@withContext Result.Error("User not authenticated")
                }

                val response = apiService.getChatMessages("Bearer $token", chatId)
                if (response.isSuccessful) {
                    Result.Success(response.body() ?: emptyList())
                } else {
                    Result.Error("Failed to load messages: ${response.message()}")
                }
            } catch (e: Exception) {
                Result.Error(e.message ?: "Unknown error occurred")
            }
        }
    }
}