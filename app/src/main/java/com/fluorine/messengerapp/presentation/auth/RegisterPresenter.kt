package com.fluorine.messengerapp.presentation.auth

import android.content.Context
import com.fluorine.messengerapp.R
import com.fluorine.messengerapp.data.model.requests.RegisterRequest
import com.fluorine.messengerapp.data.repository.AuthRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class RegisterPresenter(
    private val view: RegisterContract.View,
    private val authRepository: AuthRepository,
    private val context: Context
) : RegisterContract.Presenter {

    private val coroutineScope = CoroutineScope(Dispatchers.Main)

    override fun register(username: String, email: String, password: String, confirmPassword: String) {
        if (username.isBlank() || email.isBlank() || password.isBlank() || confirmPassword.isBlank()) {
            view.showError(context.getString(R.string.error_fill_all_fields))
            return
        }

        if (password != confirmPassword) {
            view.showError(context.getString(R.string.error_passwords_not_match))
            return
        }

        if (password.length < 6) {
            view.showError(context.getString(R.string.error_password_too_short))
            return
        }

        if (!isValidEmail(email)) {
            view.showError(context.getString(R.string.error_invalid_email))
            return
        }

        view.showLoading()
        coroutineScope.launch {
            val result = authRepository.register(RegisterRequest(username, email, password))
            withContext(Dispatchers.Main) {
                view.hideLoading()
                when (result) {
                    is com.fluorine.messengerapp.data.repository.Result.Success -> {
                        view.onRegisterSuccess()
                        view.navigateToLogin()
                    }
                    is com.fluorine.messengerapp.data.repository.Result.Error -> {
                        // Обработка специфичных ошибок от сервера
                        val errorMessage = when {
                            result.message.contains("User already exists", ignoreCase = true) ->
                                context.getString(R.string.error_user_exists)
                            result.message.contains("Invalid credentials", ignoreCase = true) ->
                                context.getString(R.string.error_invalid_credentials)
                            else -> result.message
                        }
                        view.showError(errorMessage)
                    }
                }
            }
        }
    }

    private fun isValidEmail(email: String): Boolean {
        return android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()
    }

    override fun onDestroy() {
        // Очистка ресурсов если нужно
    }
}