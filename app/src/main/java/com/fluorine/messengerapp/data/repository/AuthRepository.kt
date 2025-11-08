package com.fluorine.messengerapp.data.repository

import com.fluorine.messengerapp.data.local.SessionManager
import com.fluorine.messengerapp.data.model.requests.LoginRequest
import com.fluorine.messengerapp.data.model.requests.RegisterRequest
import com.fluorine.messengerapp.data.model.responses.AuthResponse
import com.fluorine.messengerapp.data.network.ApiService
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class AuthRepository(
    private val apiService: ApiService,
    private val sessionManager: SessionManager
) {

    suspend fun register(request: RegisterRequest): Result<AuthResponse> {
        return withContext(Dispatchers.IO) {
            try {
                val response = apiService.register(request)
                if (response.isSuccessful) {
                    response.body()?.let { authResponse ->
                        sessionManager.saveAuthToken(authResponse)
                        Result.Success(authResponse)
                    } ?: Result.Error("Response body is null")
                } else {
                    Result.Error("Registration failed: ${response.message()}")
                }
            } catch (e: Exception) {
                Result.Error(e.message ?: "Unknown error occurred")
            }
        }
    }

    suspend fun login(request: LoginRequest): Result<AuthResponse> {
        return withContext(Dispatchers.IO) {
            try {
                val response = apiService.login(request)
                if (response.isSuccessful) {
                    response.body()?.let { authResponse ->
                        sessionManager.saveAuthToken(authResponse)
                        Result.Success(authResponse)
                    } ?: Result.Error("Response body is null")
                } else {
                    Result.Error("Login failed: ${response.message()}")
                }
            } catch (e: Exception) {
                Result.Error(e.message ?: "Unknown error occurred")
            }
        }
    }

    fun logout() {
        sessionManager.logout()
    }

    fun isUserLoggedIn(): Boolean {
        return sessionManager.isLoggedIn()
    }
}

sealed class Result<out T> {
    data class Success<out T>(val data: T) : Result<T>()
    data class Error(val message: String) : Result<Nothing>()
}