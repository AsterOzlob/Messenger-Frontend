package com.fluorine.messengerapp.presentation.auth

interface RegisterContract {
    interface View {
        fun showLoading()
        fun hideLoading()
        fun showError(message: String)
        fun onRegisterSuccess()
        fun navigateToLogin()
    }

    interface Presenter {
        fun register(username: String, email: String, password: String, confirmPassword: String)
        fun onDestroy()
    }
}