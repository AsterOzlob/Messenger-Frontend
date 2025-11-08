package com.fluorine.messengerapp.data.local

import android.content.Context
import android.content.SharedPreferences
import com.fluorine.messengerapp.data.model.responses.AuthResponse

class SessionManager(context: Context) {
    private val prefs: SharedPreferences = context.getSharedPreferences("messenger_prefs", Context.MODE_PRIVATE)

    companion object {
        private const val USER_TOKEN = "user_token"
        private const val USER_ID = "user_id"
        private const val USERNAME = "username"
        private const val EMAIL = "email"
        private const val IS_LOGGED_IN = "is_logged_in"
    }

    fun saveAuthToken(authResponse: AuthResponse) {
        val editor = prefs.edit()
        editor.putString(USER_TOKEN, authResponse.token)
        editor.putString(USER_ID, authResponse.userId)
        editor.putString(USERNAME, authResponse.username)
        editor.putString(EMAIL, authResponse.email)
        editor.putBoolean(IS_LOGGED_IN, true)
        editor.apply()
    }

    fun getAuthToken(): String? {
        return prefs.getString(USER_TOKEN, null)
    }

    fun getUserId(): String? {
        return prefs.getString(USER_ID, null)
    }

    fun getUsername(): String? {
        return prefs.getString(USERNAME, null)
    }

    fun isLoggedIn(): Boolean {
        return prefs.getBoolean(IS_LOGGED_IN, false) && getAuthToken() != null
    }

    fun logout() {
        val editor = prefs.edit()
        editor.clear()
        editor.apply()
    }
}