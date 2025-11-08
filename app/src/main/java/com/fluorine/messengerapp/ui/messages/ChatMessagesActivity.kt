package com.fluorine.messengerapp.ui.messages

import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.fluorine.messengerapp.data.local.SessionManager
import com.fluorine.messengerapp.data.model.requests.SendMessageRequest
import com.fluorine.messengerapp.data.network.RetrofitClient
import com.fluorine.messengerapp.data.repository.ChatRepository
import com.fluorine.messengerapp.databinding.ActivityChatMessagesBinding
import kotlinx.coroutines.launch

class ChatMessagesActivity : AppCompatActivity() {

    private lateinit var binding: ActivityChatMessagesBinding
    private lateinit var sessionManager: SessionManager
    private lateinit var chatRepository: ChatRepository
    private lateinit var messagesAdapter: MessagesAdapter

    private var chatId: String = ""
    private var chatName: String = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityChatMessagesBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // Получаем данные из интента
        chatId = intent.getStringExtra("CHAT_ID") ?: run {
            Toast.makeText(this, "Chat ID not provided", Toast.LENGTH_SHORT).show()
            finish()
            return
        }
        chatName = intent.getStringExtra("CHAT_NAME") ?: "Chat"

        // Инициализация
        sessionManager = SessionManager(this)
        chatRepository = ChatRepository(RetrofitClient.apiService, sessionManager)

        setupUI()
        loadMessages()
    }

    private fun setupUI() {
        // Простой тулбар
        binding.toolbar.title = chatName
        binding.toolbar.setNavigationOnClickListener { finish() }

        // Кнопка отправки
        binding.btnSend.setOnClickListener {
            val message = binding.etMessage.text.toString().trim()
            if (message.isNotEmpty()) {
                sendMessage(message)
            }
        }

        // Настройка RecyclerView
        val currentUserId = sessionManager.getUserId() ?: ""
        messagesAdapter = MessagesAdapter(emptyList(), currentUserId)
        binding.rvMessages.apply {
            layoutManager = LinearLayoutManager(this@ChatMessagesActivity)
            adapter = messagesAdapter
        }
    }

    private fun loadMessages() {
        lifecycleScope.launch {
            try {
                val result = chatRepository.getChatMessages(chatId)
                if (result is com.fluorine.messengerapp.data.repository.Result.Success) {
                    messagesAdapter.updateMessages(result.data)
                } else {
                    Toast.makeText(this@ChatMessagesActivity, "Failed to load messages", Toast.LENGTH_SHORT).show()
                }
            } catch (e: Exception) {
                Toast.makeText(this@ChatMessagesActivity, "Error: ${e.message}", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun sendMessage(messageText: String) {
        binding.etMessage.setText("")

        lifecycleScope.launch {
            try {
                val request = SendMessageRequest(chatId = chatId, content = messageText)
                val result = chatRepository.sendMessage(request)

                if (result is com.fluorine.messengerapp.data.repository.Result.Success) {
                    loadMessages() // Обновляем сообщения после отправки
                } else {
                    Toast.makeText(this@ChatMessagesActivity, "Failed to send message", Toast.LENGTH_SHORT).show()
                }
            } catch (e: Exception) {
                Toast.makeText(this@ChatMessagesActivity, "Ошибка: ${e.message}", Toast.LENGTH_SHORT).show()
            }
        }
    }
}