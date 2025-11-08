package com.fluorine.messengerapp.ui.main

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.fluorine.messengerapp.R
import com.fluorine.messengerapp.data.model.responses.ChatResponse

class ChatsAdapter(
    private var chats: List<ChatResponse>,
    private val onChatClick: (ChatResponse) -> Unit
) : RecyclerView.Adapter<ChatsAdapter.ChatViewHolder>() {

    inner class ChatViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val tvChatName: TextView = itemView.findViewById(R.id.tvChatName)
        private val tvLastMessage: TextView = itemView.findViewById(R.id.tvLastMessage)
        private val tvParticipants: TextView = itemView.findViewById(R.id.tvParticipants)

        fun bind(chat: ChatResponse) {
            tvChatName.text = chat.name
            tvLastMessage.text = chat.lastMessage?.content ?: "Нет сообщений"

            val participants = chat.participants.joinToString { it.username }
            tvParticipants.text = "Участники: $participants"

            itemView.setOnClickListener {
                onChatClick(chat)
            }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ChatViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_chat, parent, false)
        return ChatViewHolder(view)
    }

    override fun onBindViewHolder(holder: ChatViewHolder, position: Int) {
        holder.bind(chats[position])
    }

    override fun getItemCount(): Int = chats.size

    fun updateChats(newChats: List<ChatResponse>) {
        this.chats = newChats
        notifyDataSetChanged()
    }
}