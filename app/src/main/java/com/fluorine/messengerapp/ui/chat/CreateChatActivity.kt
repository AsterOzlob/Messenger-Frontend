package com.fluorine.messengerapp.ui.chat

import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.fluorine.messengerapp.data.local.SessionManager
import com.fluorine.messengerapp.data.network.CreateChatRequest
import com.fluorine.messengerapp.data.network.RetrofitClient
import com.fluorine.messengerapp.data.repository.ChatRepository
import com.fluorine.messengerapp.databinding.ActivityCreateChatBinding
import kotlinx.coroutines.launch

class CreateChatActivity : AppCompatActivity() {

    private lateinit var binding: ActivityCreateChatBinding
    private lateinit var sessionManager: SessionManager
    private lateinit var chatRepository: ChatRepository
    private lateinit var usersAdapter: UsersAdapter
    private val selectedUsers = mutableSetOf<String>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityCreateChatBinding.inflate(layoutInflater)
        setContentView(binding.root)

        sessionManager = SessionManager(this)
        chatRepository = ChatRepository(RetrofitClient.apiService, sessionManager)

        setupUI()
        setupRecyclerView()
        loadUsers()
    }

    private fun setupUI() {
        binding.toolbar.setNavigationOnClickListener {
            finish()
        }

        binding.btnCreateChat.setOnClickListener {
            createChat()
        }

        binding.switchGroupChat.setOnCheckedChangeListener { _, isChecked ->
            binding.etChatName.visibility = if (isChecked) android.view.View.VISIBLE else android.view.View.GONE
        }
    }

    private fun setupRecyclerView() {
        usersAdapter = UsersAdapter(emptyList()) { userId, isSelected ->
            if (isSelected) {
                selectedUsers.add(userId)
            } else {
                selectedUsers.remove(userId)
            }
            updateCreateButtonState()
        }

        binding.rvUsers.apply {
            layoutManager = LinearLayoutManager(this@CreateChatActivity)
            adapter = usersAdapter
        }
    }

    private fun loadUsers() {
        binding.progressBar.visibility = android.view.View.VISIBLE

        lifecycleScope.launch {
            val token = sessionManager.getAuthToken()
            if (token == null) {
                Toast.makeText(this@CreateChatActivity, "Не авторизован", Toast.LENGTH_SHORT).show()
                finish()
                return@launch
            }

            try {
                val response = RetrofitClient.apiService.getUsers("Bearer $token")
                if (response.isSuccessful) {
                    binding.progressBar.visibility = android.view.View.GONE
                    val users = response.body() ?: emptyList()
                    // Фильтруем текущего пользователя из списка
                    val currentUserId = sessionManager.getUserId()
                    val otherUsers = users.filter { it.id != currentUserId }
                    usersAdapter.updateUsers(otherUsers)
                } else {
                    binding.progressBar.visibility = android.view.View.GONE
                    Toast.makeText(this@CreateChatActivity, "Ошибка загрузки пользователя", Toast.LENGTH_SHORT).show()
                }
            } catch (e: Exception) {
                binding.progressBar.visibility = android.view.View.GONE
                Toast.makeText(this@CreateChatActivity, "Ошибка: ${e.message}", Toast.LENGTH_LONG).show()
            }
        }
    }

    private fun createChat() {
        if (selectedUsers.isEmpty()) {
            Toast.makeText(this, "Выбери из списка пользователей", Toast.LENGTH_SHORT).show()
            return
        }

        val chatName = if (binding.switchGroupChat.isChecked) {
            binding.etChatName.text.toString().takeIf { it.isNotBlank() } ?: "Групповой чат"
        } else {
            null
        }

        binding.progressBar.visibility = android.view.View.VISIBLE

        lifecycleScope.launch {
            val request = CreateChatRequest(
                chatName = chatName,
                isGroupChat = binding.switchGroupChat.isChecked,
                participantIds = selectedUsers.toList()
            )

            val result = chatRepository.createChat(request)
            when (result) {
                is com.fluorine.messengerapp.data.repository.Result.Success -> {
                    binding.progressBar.visibility = android.view.View.GONE
                    Toast.makeText(this@CreateChatActivity, "Чат успешно создан!", Toast.LENGTH_SHORT).show()
                    finish()
                }
                is com.fluorine.messengerapp.data.repository.Result.Error -> {
                    binding.progressBar.visibility = android.view.View.GONE
                    Toast.makeText(this@CreateChatActivity, "Ошибка: ${result.message}", Toast.LENGTH_LONG).show()
                }
            }
        }
    }

    private fun updateCreateButtonState() {
        binding.btnCreateChat.isEnabled = selectedUsers.isNotEmpty()
    }
}