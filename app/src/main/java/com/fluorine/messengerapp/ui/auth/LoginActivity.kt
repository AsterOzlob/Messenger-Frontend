package com.fluorine.messengerapp.ui.auth

import android.content.Intent
import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.widget.Toast
import com.fluorine.messengerapp.R
import com.fluorine.messengerapp.data.network.RetrofitClient
import com.fluorine.messengerapp.data.repository.AuthRepository
import com.fluorine.messengerapp.data.local.SessionManager
import com.fluorine.messengerapp.databinding.ActivityLoginBinding
import com.fluorine.messengerapp.presentation.auth.LoginContract
import com.fluorine.messengerapp.presentation.auth.LoginPresenter
import com.fluorine.messengerapp.ui.main.MainActivity

class LoginActivity : AppCompatActivity(), LoginContract.View {

    private lateinit var binding: ActivityLoginBinding
    private lateinit var presenter: LoginPresenter
    private lateinit var authRepository: AuthRepository

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityLoginBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val sessionManager = SessionManager(this)
        authRepository = AuthRepository(RetrofitClient.apiService, sessionManager)
        // Передаем context как третий параметр
        presenter = LoginPresenter(this, authRepository, this)

        setupUI()
    }

    private fun setupUI() {
        // Устанавливаем заголовки
        binding.tvTitle.text = getString(R.string.login)
        binding.etUsername.hint = getString(R.string.username)
        binding.etPassword.hint = getString(R.string.password)
        binding.btnLogin.text = getString(R.string.login_button)
        binding.tvRegister.text = getString(R.string.no_account)

        binding.btnLogin.setOnClickListener {
            val username = binding.etUsername.text.toString()
            val password = binding.etPassword.text.toString()
            presenter.login(username, password)
        }

        binding.tvRegister.setOnClickListener {
            startActivity(Intent(this, RegisterActivity::class.java))
        }
    }

    override fun showLoading() {
        binding.progressBar.visibility = android.view.View.VISIBLE
        binding.btnLogin.isEnabled = false
    }

    override fun hideLoading() {
        binding.progressBar.visibility = android.view.View.GONE
        binding.btnLogin.isEnabled = true
    }

    override fun showError(message: String) {
        Toast.makeText(this, message, Toast.LENGTH_LONG).show()
    }

    override fun onLoginSuccess() {
        Toast.makeText(this, getString(R.string.login_successful), Toast.LENGTH_SHORT).show()
    }

    override fun navigateToMain() {
        startActivity(Intent(this, MainActivity::class.java))
        finish()
    }

    override fun onDestroy() {
        super.onDestroy()
        presenter.onDestroy()
    }
}