package com.fluorine.messengerapp.ui.main

import android.content.Intent
import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.widget.Toast
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.fluorine.messengerapp.R
import com.fluorine.messengerapp.data.local.SessionManager
import com.fluorine.messengerapp.data.network.RetrofitClient
import com.fluorine.messengerapp.data.repository.ChatRepository
import com.fluorine.messengerapp.databinding.ActivityMainBinding
import com.fluorine.messengerapp.ui.auth.LoginActivity
import com.fluorine.messengerapp.ui.chat.CreateChatActivity
import com.fluorine.messengerapp.ui.messages.ChatMessagesActivity
import kotlinx.coroutines.launch

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private lateinit var sessionManager: SessionManager
    private lateinit var chatRepository: ChatRepository
    private lateinit var chatsAdapter: ChatsAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        sessionManager = SessionManager(this)
        chatRepository = ChatRepository(RetrofitClient.apiService, sessionManager)

        setupUI()
        setupRecyclerView()
        loadChats()
    }

    private fun setupUI() {
        binding.tvWelcome.text = getString(R.string.welcome)
        binding.tvUsername.text = getString(R.string.welcome) + ", ${sessionManager.getUsername() ?: getString(R.string.user)}"
        binding.tvChatsTitle.text = getString(R.string.your_chats)
        binding.btnLogout.text = getString(R.string.logout)

        binding.btnLogout.setOnClickListener {
            sessionManager.logout()
            // Возвращаемся на экран авторизации
            val intent = Intent(this@MainActivity, LoginActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            }
            startActivity(intent)
            finish()
        }

        binding.fabCreateChat.setOnClickListener {
            startActivity(Intent(this, CreateChatActivity::class.java))
        }
    }

    private fun setupRecyclerView() {
        chatsAdapter = ChatsAdapter(emptyList()) { chat ->
            val intent = Intent(this, ChatMessagesActivity::class.java).apply {
                putExtra("CHAT_ID", chat.id)
                putExtra("CHAT_NAME", chat.name)
            }
            startActivity(intent)
        }

        binding.rvChats.apply {
            layoutManager = LinearLayoutManager(this@MainActivity)
            adapter = chatsAdapter
        }
    }

    private fun loadChats() {
        binding.progressBar.visibility = android.view.View.VISIBLE

        lifecycleScope.launch {
            val result = chatRepository.getUserChats()
            when (result) {
                is com.fluorine.messengerapp.data.repository.Result.Success -> {
                    binding.progressBar.visibility = android.view.View.GONE
                    val chats = result.data
                    if (chats.isEmpty()) {
                        Toast.makeText(
                            this@MainActivity,
                            getString(R.string.no_chats),
                            Toast.LENGTH_SHORT
                        ).show()
                    } else {
                        chatsAdapter.updateChats(chats)
                    }
                }
                is com.fluorine.messengerapp.data.repository.Result.Error -> {
                    binding.progressBar.visibility = android.view.View.GONE
                    Toast.makeText(
                        this@MainActivity,
                        getString(R.string.error_loading_chats, result.message),
                        Toast.LENGTH_LONG
                    ).show()
                }
            }
        }
    }

    override fun onResume() {
        super.onResume()
        loadChats()
    }
}