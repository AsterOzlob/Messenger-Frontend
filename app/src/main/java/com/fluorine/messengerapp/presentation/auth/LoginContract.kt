package com.fluorine.messengerapp.presentation.auth

interface LoginContract {
    interface View {
        fun showLoading()
        fun hideLoading()
        fun showError(message: String)
        fun onLoginSuccess()
        fun navigateToMain()
    }

    interface Presenter {
        fun login(username: String, password: String)
        fun onDestroy()
    }
}