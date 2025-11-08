package com.fluorine.messengerapp.ui.auth

import android.content.Intent
import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.widget.Toast
import com.fluorine.messengerapp.R
import com.fluorine.messengerapp.data.network.RetrofitClient
import com.fluorine.messengerapp.data.repository.AuthRepository
import com.fluorine.messengerapp.data.local.SessionManager
import com.fluorine.messengerapp.databinding.ActivityRegisterBinding
import com.fluorine.messengerapp.presentation.auth.RegisterContract
import com.fluorine.messengerapp.presentation.auth.RegisterPresenter

class RegisterActivity : AppCompatActivity(), RegisterContract.View {

    private lateinit var binding: ActivityRegisterBinding
    private lateinit var presenter: RegisterPresenter
    private lateinit var authRepository: AuthRepository

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityRegisterBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val sessionManager = SessionManager(this)
        authRepository = AuthRepository(RetrofitClient.apiService, sessionManager)
        // Передаем context как третий параметр
        presenter = RegisterPresenter(this, authRepository, this)

        setupUI()
    }

    private fun setupUI() {
        // Устанавливаем русские тексты
        binding.toolbar.title = getString(R.string.register)
        binding.etUsername.hint = getString(R.string.username)
        binding.etEmail.hint = getString(R.string.email)
        binding.etPassword.hint = getString(R.string.password)
        binding.etConfirmPassword.hint = getString(R.string.confirm_password)
        binding.btnRegister.text = getString(R.string.register_button)
        binding.tvLogin.text = getString(R.string.have_account)

        binding.btnRegister.setOnClickListener {
            val username = binding.etUsername.text.toString()
            val email = binding.etEmail.text.toString()
            val password = binding.etPassword.text.toString()
            val confirmPassword = binding.etConfirmPassword.text.toString()

            presenter.register(username, email, password, confirmPassword)
        }

        binding.tvLogin.setOnClickListener {
            navigateToLogin()
        }

        // Настройка toolbar
        setSupportActionBar(binding.toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        supportActionBar?.setDisplayShowHomeEnabled(true)
        binding.toolbar.setNavigationOnClickListener {
            onBackPressed()
        }
    }

    override fun showLoading() {
        binding.progressBar.visibility = android.view.View.VISIBLE
        binding.btnRegister.isEnabled = false
    }

    override fun hideLoading() {
        binding.progressBar.visibility = android.view.View.GONE
        binding.btnRegister.isEnabled = true
    }

    override fun showError(message: String) {
        Toast.makeText(this, message, Toast.LENGTH_LONG).show()
    }

    override fun onRegisterSuccess() {
        Toast.makeText(this, getString(R.string.registration_successful), Toast.LENGTH_SHORT).show()
    }

    override fun navigateToLogin() {
        val intent = Intent(this, LoginActivity::class.java)
        intent.flags = Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_NEW_TASK
        startActivity(intent)
        finish()
    }

    override fun onDestroy() {
        super.onDestroy()
        presenter.onDestroy()
    }
}