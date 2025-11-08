package com.fluorine.messengerapp.presentation.auth

import android.content.Context
import com.fluorine.messengerapp.R
import com.fluorine.messengerapp.data.model.requests.LoginRequest
import com.fluorine.messengerapp.data.repository.AuthRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class LoginPresenter(
    private val view: LoginContract.View,
    private val authRepository: AuthRepository,
    private val context: Context
) : LoginContract.Presenter {

    private val coroutineScope = CoroutineScope(Dispatchers.Main)

    override fun login(username: String, password: String) {
        if (username.isBlank() || password.isBlank()) {
            view.showError(context.getString(R.string.error_fill_all_fields))
            return
        }

        view.showLoading()
        coroutineScope.launch {
            val result = authRepository.login(LoginRequest(username, password))
            withContext(Dispatchers.Main) {
                view.hideLoading()
                when (result) {
                    is com.fluorine.messengerapp.data.repository.Result.Success -> {
                        view.onLoginSuccess()
                        view.navigateToMain()
                    }
                    is com.fluorine.messengerapp.data.repository.Result.Error -> {
                        // Обработка специфичных ошибок от сервера
                        val errorMessage = when {
                            result.message.contains("Invalid credentials", ignoreCase = true) ->
                                context.getString(R.string.error_invalid_credentials)
                            result.message.contains("User already exists", ignoreCase = true) ->
                                context.getString(R.string.error_user_exists)
                            else -> result.message
                        }
                        view.showError(errorMessage)
                    }
                }
            }
        }
    }

    override fun onDestroy() {
        // Очистка ресурсов если нужно
    }
}